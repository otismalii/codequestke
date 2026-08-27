package com.example.domain.model

enum class Difficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    EXPERT("Expert")
}

enum class ChallengeType(val displayName: String) {
    PREDICT("Predict Output"),
    FIX("Fix the Bug"),
    COMPLETE("Complete Missing Code"),
    BUILD("Build Solution"),
    DEBUG("Debug Logic"),
    MULTIPLE_CHOICE("Concept Quiz"),
    OUTPUT("Evaluate Output")
}

enum class AttemptStatus {
    UNATTEMPTED,
    ATTEMPTED,
    SOLVED
}

enum class ProjectStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED
}

enum class MasteryLevel(val label: String, val minScore: Int, val maxScore: Int) {
    LEARNING("Learning", 0, 39),
    DEVELOPING("Developing", 40, 69),
    STRONG("Strong", 70, 89),
    MASTERED("Mastered", 90, 100);

    companion object {
        fun fromScore(score: Int): MasteryLevel {
            return when {
                score >= 90 -> MASTERED
                score >= 70 -> STRONG
                score >= 40 -> DEVELOPING
                else -> LEARNING
            }
        }
    }
}

data class QuickCheck(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AnalogyFlashcard(
    val id: String,
    val conceptName: String,
    val category: String,
    val analogyTitle: String,
    val quickHook: String,
    val analogyStory: String,
    val codeExplanation: String,
    val codeSnippet: String,
    val funFact: String,
    val iconName: String,
    val imageDrawableResName: String? = null,
    val difficulty: Difficulty = Difficulty.BEGINNER,
    val xpReward: Int = 20
)

data class Lesson(
    val id: String,
    val moduleId: String,
    val courseId: String,
    val title: String,
    val objective: String,
    val estimatedMinutes: Int,
    val conceptsMarkdown: String,
    val codeExample: String,
    val quickCheck: QuickCheck?,
    val practicePrompt: String,
    val practiceStarterCode: String,
    val practiceExpectedOutput: String,
    val topicTag: String,
    val order: Int
)

data class Module(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val iconName: String,
    val lessons: List<Lesson>,
    val order: Int
)

data class Course(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val modules: List<Module>,
    val order: Int
)

data class TestCase(
    val name: String,
    val inputCode: String,
    val expectedOutput: String,
    val hidden: Boolean = false
)

data class Challenge(
    val id: String,
    val title: String,
    val topicTag: String,
    val type: ChallengeType,
    val difficulty: Difficulty,
    val description: String,
    val starterCode: String,
    val expectedOutcome: String,
    val hints: List<String>,
    val solutionCode: String,
    val testCases: List<TestCase>,
    val multipleChoiceOptions: List<String>? = null,
    val correctOptionIndex: Int? = null,
    val xpReward: Int = 50
)

data class Milestone(
    val id: String,
    val title: String,
    val description: String,
    val hint: String,
    val validationSnippet: String
)

data class Project(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: Difficulty,
    val estimatedHours: String,
    val objective: String,
    val requirements: List<String>,
    val starterStructure: String,
    val milestones: List<Milestone>,
    val completionCriteria: String,
    val hints: List<String>,
    val solutionStructure: String,
    val topicTag: String,
    val xpReward: Int = 200
)

data class QuestTask(
    val id: String,
    val description: String,
    val targetType: String, // "LESSON", "CHALLENGE", "PROJECT"
    val targetId: String
)

data class Quest(
    val id: String,
    val questNumber: Int,
    val title: String,
    val topicTag: String,
    val objective: String,
    val tasks: List<QuestTask>,
    val xpReward: Int,
    val requiredLevel: Int = 1
)

data class TopicMastery(
    val topicTag: String,
    val displayName: String,
    val score: Int, // 0-100
    val level: MasteryLevel,
    val lessonsCompleted: Int,
    val totalLessons: Int,
    val challengesSolved: Int,
    val totalChallenges: Int,
    val needsRevision: Boolean
)

data class RevisionItem(
    val id: String,
    val title: String,
    val reason: String, // e.g. "Low accuracy in challenges", "Bookmarked by you", "Not practiced recently"
    val topicTag: String,
    val targetType: String, // "LESSON", "CHALLENGE"
    val targetId: String
)

data class CodeExecutionResult(
    val isSuccess: Boolean,
    val outputLogs: List<String>,
    val error: String? = null,
    val testResults: List<TestResult> = emptyList(),
    val executionTimeMs: Long = 0
)

data class TestResult(
    val testName: String,
    val passed: Boolean,
    val expected: String,
    val actual: String,
    val message: String? = null
)
