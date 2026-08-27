package com.example.domain.engine

import com.example.content.ChallengesContent
import com.example.content.CurriculumContent
import com.example.data.db.ChallengeAttemptEntity
import com.example.data.db.LessonProgressEntity
import com.example.domain.model.MasteryLevel
import com.example.domain.model.RevisionItem
import com.example.domain.model.TopicMastery

object MasteryEngine {

    val allTopicTags = listOf(
        "Variables",
        "Conditionals",
        "Loops",
        "Functions",
        "Arrays",
        "Array Methods",
        "Objects",
        "Async JS",
        "Types",
        "Algorithms",
        "Recursion"
    )

    fun calculateTopicMasteries(
        lessonsProgress: List<LessonProgressEntity>,
        challengeAttempts: List<ChallengeAttemptEntity>
    ): List<TopicMastery> {
        val completedLessonIds = lessonsProgress.filter { it.completed }.map { it.lessonId }.toSet()
        val solvedChallengeMap = challengeAttempts.associateBy { it.challengeId }

        val allLessons = CurriculumContent.courses.flatMap { it.modules }.flatMap { it.lessons }
        val allChallenges = ChallengesContent.challenges

        return allTopicTags.map { topic ->
            val topicLessons = allLessons.filter { it.topicTag.equals(topic, ignoreCase = true) }
            val topicChallenges = allChallenges.filter { it.topicTag.equals(topic, ignoreCase = true) }

            val completedLessonsCount = topicLessons.count { completedLessonIds.contains(it.id) }
            val totalLessons = topicLessons.size.coerceAtLeast(1)

            val solvedChallengesCount = topicChallenges.count {
                solvedChallengeMap[it.id]?.status == "SOLVED"
            }
            val totalChallenges = topicChallenges.size.coerceAtLeast(1)

            val lessonRatio = (completedLessonsCount.toFloat() / totalLessons).coerceIn(0f, 1f)
            val challengeRatio = (solvedChallengesCount.toFloat() / totalChallenges).coerceIn(0f, 1f)

            // Calculate accuracy bonus
            var attemptScoreBonus = 0f
            var attemptsEvaluated = 0
            topicChallenges.forEach { ch ->
                val attempt = solvedChallengeMap[ch.id]
                if (attempt != null && attempt.status == "SOLVED") {
                    attemptsEvaluated++
                    attemptScoreBonus += when {
                        attempt.attemptsCount <= 1 -> 1.0f
                        attempt.attemptsCount <= 3 -> 0.8f
                        else -> 0.5f
                    }
                }
            }
            val efficiencyRatio = if (attemptsEvaluated > 0) (attemptScoreBonus / attemptsEvaluated) else 0.5f

            val rawScore = (lessonRatio * 40f) + (challengeRatio * 50f) + (efficiencyRatio * 10f)
            val score = rawScore.toInt().coerceIn(0, 100)

            val level = MasteryLevel.fromScore(score)
            val needsRevision = score in 1..69 || (completedLessonsCount > 0 && solvedChallengesCount < topicChallenges.size)

            TopicMastery(
                topicTag = topic,
                displayName = topic,
                score = score,
                level = level,
                lessonsCompleted = completedLessonsCount,
                totalLessons = topicLessons.size,
                challengesSolved = solvedChallengesCount,
                totalChallenges = topicChallenges.size,
                needsRevision = needsRevision
            )
        }
    }

    fun generateRevisionQueue(
        lessonsProgress: List<LessonProgressEntity>,
        challengeAttempts: List<ChallengeAttemptEntity>
    ): List<RevisionItem> {
        val items = mutableListOf<RevisionItem>()
        val allLessons = CurriculumContent.courses.flatMap { it.modules }.flatMap { it.lessons }
        val allChallenges = ChallengesContent.challenges

        // 1. Bookmarked Lessons
        val bookmarkedLessons = lessonsProgress.filter { it.isBookmarked }
        bookmarkedLessons.forEach { bp ->
            val lesson = allLessons.find { it.id == bp.lessonId }
            if (lesson != null) {
                items.add(
                    RevisionItem(
                        id = "rev-bm-${lesson.id}",
                        title = lesson.title,
                        reason = "Saved to bookmarks for review",
                        topicTag = lesson.topicTag,
                        targetType = "LESSON",
                        targetId = lesson.id
                    )
                )
            }
        }

        // 2. Failed / Unsolved challenge attempts
        val failedAttempts = challengeAttempts.filter { it.status == "ATTEMPTED" }
        failedAttempts.forEach { fa ->
            val ch = allChallenges.find { it.id == fa.challengeId }
            if (ch != null) {
                items.add(
                    RevisionItem(
                        id = "rev-fail-${ch.id}",
                        title = ch.title,
                        reason = "Previously attempted (${fa.attemptsCount} tries) - retry now",
                        topicTag = ch.topicTag,
                        targetType = "CHALLENGE",
                        targetId = ch.id
                    )
                )
            }
        }

        // 3. Topics with developing mastery
        val topicMasteries = calculateTopicMasteries(lessonsProgress, challengeAttempts)
        val weakTopics = topicMasteries.filter { it.needsRevision && it.score in 10..65 }
        weakTopics.take(3).forEach { wm ->
            val uncompletedChallenge = allChallenges.find {
                it.topicTag.equals(wm.topicTag, ignoreCase = true) &&
                        challengeAttempts.none { att -> att.challengeId == it.id && att.status == "SOLVED" }
            }
            if (uncompletedChallenge != null && items.none { it.targetId == uncompletedChallenge.id }) {
                items.add(
                    RevisionItem(
                        id = "rev-topic-${uncompletedChallenge.id}",
                        title = uncompletedChallenge.title,
                        reason = "Strengthen topic: ${wm.displayName} (${wm.score}% mastery)",
                        topicTag = wm.topicTag,
                        targetType = "CHALLENGE",
                        targetId = uncompletedChallenge.id
                    )
                )
            }
        }

        // Fallback default recommendations if empty
        if (items.isEmpty()) {
            items.add(
                RevisionItem(
                    id = "rev-def-1",
                    title = "Strict Equality vs Loose Equality",
                    reason = "Fundamental concept review",
                    topicTag = "Conditionals",
                    targetType = "LESSON",
                    targetId = "pf-2-1"
                )
            )
            items.add(
                RevisionItem(
                    id = "rev-def-2",
                    title = "Array Methods Mastery",
                    reason = "Essential functional programming",
                    topicTag = "Array Methods",
                    targetType = "LESSON",
                    targetId = "js-1-1"
                )
            )
        }

        return items
    }
}
