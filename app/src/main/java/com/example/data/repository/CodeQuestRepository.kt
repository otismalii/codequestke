package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class CodeQuestRepository(private val dao: CodeQuestDao) {

    val allLessonProgress: Flow<List<LessonProgressEntity>> = dao.getAllLessonProgress()
    val allChallengeAttempts: Flow<List<ChallengeAttemptEntity>> = dao.getAllChallengeAttempts()
    val allProjectProgress: Flow<List<ProjectProgressEntity>> = dao.getAllProjectProgress()
    val allNotes: Flow<List<NoteEntity>> = dao.getAllNotes()
    val allFlashcardProgress: Flow<List<FlashcardProgressEntity>> = dao.getAllFlashcardProgress()
    val userStats: Flow<UserStatsEntity?> = dao.getUserStatsFlow()
    val userSettings: Flow<UserSettingsEntity?> = dao.getUserSettingsFlow()

    fun getNotesForTarget(targetType: String, targetId: String): Flow<List<NoteEntity>> {
        return dao.getNotesForTarget(targetType, targetId)
    }

    suspend fun rateFlashcard(flashcardId: String, isMastered: Boolean, xpReward: Int = 20) {
        val existing = dao.getFlashcardProgress(flashcardId)
        val wasAlreadyMastered = existing?.isMastered == true
        val timesReviewed = (existing?.timesReviewed ?: 0) + 1
        
        dao.insertFlashcardProgress(
            FlashcardProgressEntity(
                flashcardId = flashcardId,
                isMastered = isMastered,
                needsPractice = !isMastered,
                timesReviewed = timesReviewed,
                isBookmarked = existing?.isBookmarked ?: false,
                lastReviewedAt = System.currentTimeMillis()
            )
        )
        
        if (isMastered && !wasAlreadyMastered) {
            updateStatsOnActivity(xpGained = xpReward)
        } else {
            updateStatsOnActivity(xpGained = 5)
        }
    }

    suspend fun toggleFlashcardBookmark(flashcardId: String) {
        val existing = dao.getFlashcardProgress(flashcardId)
        val newBookmarked = !(existing?.isBookmarked ?: false)
        if (existing != null) {
            dao.insertFlashcardProgress(existing.copy(isBookmarked = newBookmarked))
        } else {
            dao.insertFlashcardProgress(
                FlashcardProgressEntity(
                    flashcardId = flashcardId,
                    isBookmarked = true
                )
            )
        }
    }

    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity? {
        return dao.getLessonProgress(lessonId)
    }

    suspend fun markLessonCompleted(lessonId: String, userPracticeCode: String = "") {
        val existing = dao.getLessonProgress(lessonId)
        val isFirstTime = existing?.completed != true
        
        dao.insertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = true,
                completedAt = System.currentTimeMillis(),
                isBookmarked = existing?.isBookmarked ?: false,
                userPracticeCode = userPracticeCode
            )
        )

        // Award XP and update streak & last active
        updateStatsOnActivity(
            xpGained = if (isFirstTime) 50 else 5,
            lastLessonId = lessonId,
            incrementLessonCount = isFirstTime
        )
    }

    suspend fun toggleLessonBookmark(lessonId: String) {
        val existing = dao.getLessonProgress(lessonId)
        val newBookmarkState = !(existing?.isBookmarked ?: false)
        if (existing != null) {
            dao.updateLessonBookmark(lessonId, newBookmarkState)
        } else {
            dao.insertLessonProgress(
                LessonProgressEntity(
                    lessonId = lessonId,
                    completed = false,
                    isBookmarked = true
                )
            )
        }
    }

    suspend fun recordChallengeAttempt(
        challengeId: String,
        codeSubmitted: String,
        isSolved: Boolean,
        passedTests: Int,
        totalTests: Int,
        xpReward: Int
    ) {
        val existing = dao.getChallengeAttempt(challengeId)
        val currentAttempts = (existing?.attemptsCount ?: 0) + 1
        val wasAlreadySolved = existing?.status == "SOLVED"
        val status = if (isSolved) "SOLVED" else "ATTEMPTED"

        dao.insertChallengeAttempt(
            ChallengeAttemptEntity(
                challengeId = challengeId,
                status = status,
                codeSubmitted = codeSubmitted,
                attemptsCount = currentAttempts,
                passedTestsCount = passedTests,
                totalTestsCount = totalTests,
                isBookmarked = existing?.isBookmarked ?: false,
                completedAt = if (isSolved) System.currentTimeMillis() else (existing?.completedAt ?: 0L),
                lastAttemptAt = System.currentTimeMillis()
            )
        )

        val xpGained = when {
            isSolved && !wasAlreadySolved -> xpReward
            isSolved -> 10
            else -> 5
        }

        updateStatsOnActivity(
            xpGained = xpGained,
            lastChallengeId = challengeId,
            incrementChallengeCount = isSolved && !wasAlreadySolved
        )
    }

    suspend fun saveProjectProgress(
        projectId: String,
        codeSubmitted: String,
        milestoneIds: List<String>,
        isCompleted: Boolean,
        xpReward: Int
    ) {
        val existing = dao.getProjectProgress(projectId)
        val wasCompleted = existing?.status == "COMPLETED"
        val status = if (isCompleted) "COMPLETED" else "IN_PROGRESS"

        dao.insertProjectProgress(
            ProjectProgressEntity(
                projectId = projectId,
                status = status,
                codeSubmitted = codeSubmitted,
                completedMilestoneIds = milestoneIds.joinToString(","),
                completedAt = if (isCompleted) System.currentTimeMillis() else 0L,
                updatedAt = System.currentTimeMillis()
            )
        )

        if (isCompleted && !wasCompleted) {
            updateStatsOnActivity(
                xpGained = xpReward,
                lastProjectId = projectId,
                incrementProjectCount = true
            )
        }
    }

    suspend fun saveNote(
        id: Long = 0,
        title: String,
        content: String,
        targetType: String = "GENERAL",
        targetId: String = "",
        targetTitle: String = "",
        tags: String = "",
        isPinned: Boolean = false
    ): Long {
        return dao.insertNote(
            NoteEntity(
                id = id,
                title = title,
                content = content,
                targetType = targetType,
                targetId = targetId,
                targetTitle = targetTitle,
                tags = tags,
                isPinned = isPinned,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteNoteById(id: Long) {
        dao.deleteNoteById(id)
    }

    suspend fun searchNotes(query: String): List<NoteEntity> {
        return dao.searchNotes(query)
    }

    suspend fun updateSettings(
        editorFontSize: Int? = null,
        editorTheme: String? = null,
        isDarkTheme: Boolean? = null
    ) {
        val current = dao.getUserSettings() ?: UserSettingsEntity()
        val updated = current.copy(
            editorFontSize = editorFontSize ?: current.editorFontSize,
            editorTheme = editorTheme ?: current.editorTheme,
            isDarkTheme = isDarkTheme ?: current.isDarkTheme
        )
        dao.insertUserSettings(updated)
    }

    private suspend fun updateStatsOnActivity(
        xpGained: Int,
        lastLessonId: String? = null,
        lastChallengeId: String? = null,
        lastProjectId: String? = null,
        incrementLessonCount: Boolean = false,
        incrementChallengeCount: Boolean = false,
        incrementProjectCount: Boolean = false
    ) {
        val current = dao.getUserStats() ?: UserStatsEntity()
        
        // Calculate streak
        val now = System.currentTimeMillis()
        val calNow = Calendar.getInstance().apply { timeInMillis = now }
        val calLast = Calendar.getInstance().apply { timeInMillis = current.lastActiveDate }
        
        val isSameDay = calNow.get(Calendar.YEAR) == calLast.get(Calendar.YEAR) &&
                calNow.get(Calendar.DAY_OF_YEAR) == calLast.get(Calendar.DAY_OF_YEAR)
        
        val isConsecutiveDay = (calNow.get(Calendar.DAY_OF_YEAR) - calLast.get(Calendar.DAY_OF_YEAR) == 1 &&
                calNow.get(Calendar.YEAR) == calLast.get(Calendar.YEAR)) ||
                (calNow.get(Calendar.YEAR) - calLast.get(Calendar.YEAR) == 1 && calLast.get(Calendar.DAY_OF_YEAR) >= 365 && calNow.get(Calendar.DAY_OF_YEAR) == 1)

        val newStreak = when {
            isSameDay -> current.currentStreak.coerceAtLeast(1)
            isConsecutiveDay -> current.currentStreak + 1
            else -> 1
        }

        val updated = current.copy(
            totalXp = current.totalXp + xpGained,
            currentStreak = newStreak,
            lastActiveDate = now,
            lastLessonId = lastLessonId ?: current.lastLessonId,
            lastChallengeId = lastChallengeId ?: current.lastChallengeId,
            lastProjectId = lastProjectId ?: current.lastProjectId,
            completedLessonsCount = current.completedLessonsCount + (if (incrementLessonCount) 1 else 0),
            solvedChallengesCount = current.solvedChallengesCount + (if (incrementChallengeCount) 1 else 0),
            completedProjectsCount = current.completedProjectsCount + (if (incrementProjectCount) 1 else 0)
        )
        dao.insertUserStats(updated)
    }

    suspend fun exportDataAsJson(): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("timestamp", System.currentTimeMillis())

        val stats = dao.getUserStats()
        if (stats != null) {
            val statsObj = JSONObject().apply {
                put("totalXp", stats.totalXp)
                put("currentStreak", stats.currentStreak)
                put("completedLessonsCount", stats.completedLessonsCount)
                put("solvedChallengesCount", stats.solvedChallengesCount)
                put("completedProjectsCount", stats.completedProjectsCount)
            }
            root.put("stats", statsObj)
        }

        val lessons = dao.getAllLessonProgress().first()
        val lessonsArr = JSONArray()
        lessons.forEach { l ->
            lessonsArr.put(JSONObject().apply {
                put("lessonId", l.lessonId)
                put("completed", l.completed)
                put("isBookmarked", l.isBookmarked)
            })
        }
        root.put("lessons", lessonsArr)

        val challenges = dao.getAllChallengeAttempts().first()
        val challengesArr = JSONArray()
        challenges.forEach { c ->
            challengesArr.put(JSONObject().apply {
                put("challengeId", c.challengeId)
                put("status", c.status)
                put("attemptsCount", c.attemptsCount)
            })
        }
        root.put("challenges", challengesArr)

        val notes = dao.getAllNotes().first()
        val notesArr = JSONArray()
        notes.forEach { n ->
            notesArr.put(JSONObject().apply {
                put("title", n.title)
                put("content", n.content)
                put("targetType", n.targetType)
                put("targetId", n.targetId)
                put("tags", n.tags)
            })
        }
        root.put("notes", notesArr)

        return root.toString(2)
    }

    suspend fun importDataFromJson(jsonStr: String): Boolean {
        return try {
            val root = JSONObject(jsonStr)
            
            // Restore stats
            if (root.has("stats")) {
                val s = root.getJSONObject("stats")
                val stats = (dao.getUserStats() ?: UserStatsEntity()).copy(
                    totalXp = s.optInt("totalXp", 0),
                    currentStreak = s.optInt("currentStreak", 1),
                    completedLessonsCount = s.optInt("completedLessonsCount", 0),
                    solvedChallengesCount = s.optInt("solvedChallengesCount", 0),
                    completedProjectsCount = s.optInt("completedProjectsCount", 0)
                )
                dao.insertUserStats(stats)
            }

            // Restore lessons
            if (root.has("lessons")) {
                val arr = root.getJSONArray("lessons")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val lp = LessonProgressEntity(
                        lessonId = obj.getString("lessonId"),
                        completed = obj.optBoolean("completed", false),
                        isBookmarked = obj.optBoolean("isBookmarked", false)
                    )
                    dao.insertLessonProgress(lp)
                }
            }

            // Restore challenges
            if (root.has("challenges")) {
                val arr = root.getJSONArray("challenges")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val ca = ChallengeAttemptEntity(
                        challengeId = obj.getString("challengeId"),
                        status = obj.optString("status", "UNATTEMPTED"),
                        attemptsCount = obj.optInt("attemptsCount", 0)
                    )
                    dao.insertChallengeAttempt(ca)
                }
            }

            // Restore notes
            if (root.has("notes")) {
                val arr = root.getJSONArray("notes")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val note = NoteEntity(
                        title = obj.optString("title", "Imported Note"),
                        content = obj.optString("content", ""),
                        targetType = obj.optString("targetType", "GENERAL"),
                        targetId = obj.optString("targetId", ""),
                        tags = obj.optString("tags", "")
                    )
                    dao.insertNote(note)
                }
            }

            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun resetAllProgress() {
        dao.clearAllLessonProgress()
        dao.clearAllChallengeAttempts()
        dao.clearAllProjectProgress()
        dao.clearAllNotes()
        dao.insertUserStats(UserStatsEntity(id = 1, totalXp = 0, currentStreak = 1))
    }
}
