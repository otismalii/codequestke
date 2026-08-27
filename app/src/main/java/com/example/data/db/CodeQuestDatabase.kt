package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean,
    val completedAt: Long = 0L,
    val isBookmarked: Boolean = false,
    val userPracticeCode: String = ""
)

@Entity(tableName = "challenge_attempts")
data class ChallengeAttemptEntity(
    @PrimaryKey val challengeId: String,
    val status: String, // "SOLVED", "ATTEMPTED", "UNATTEMPTED"
    val codeSubmitted: String = "",
    val attemptsCount: Int = 0,
    val passedTestsCount: Int = 0,
    val totalTestsCount: Int = 0,
    val isBookmarked: Boolean = false,
    val completedAt: Long = 0L,
    val lastAttemptAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "project_progress")
data class ProjectProgressEntity(
    @PrimaryKey val projectId: String,
    val status: String, // "NOT_STARTED", "IN_PROGRESS", "COMPLETED"
    val codeSubmitted: String = "",
    val completedMilestoneIds: String = "", // comma-separated milestone IDs
    val completedAt: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val targetType: String, // "LESSON", "CHALLENGE", "PROJECT", "GENERAL"
    val targetId: String = "",
    val targetTitle: String = "",
    val tags: String = "", // comma-separated
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcard_progress")
data class FlashcardProgressEntity(
    @PrimaryKey val flashcardId: String,
    val isMastered: Boolean = false,
    val needsPractice: Boolean = false,
    val timesReviewed: Int = 0,
    val isBookmarked: Boolean = false,
    val lastReviewedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val totalXp: Int = 0,
    val currentStreak: Int = 1,
    val lastActiveDate: Long = System.currentTimeMillis(),
    val lastLessonId: String = "pf-1-1",
    val lastChallengeId: String = "ch-1",
    val lastProjectId: String = "proj-1",
    val completedLessonsCount: Int = 0,
    val solvedChallengesCount: Int = 0,
    val completedProjectsCount: Int = 0
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val editorFontSize: Int = 14,
    val editorTheme: String = "Monokai Dark",
    val isDarkTheme: Boolean = true,
    val autoRunTests: Boolean = false,
    val soundEffects: Boolean = true
)

@Dao
interface CodeQuestDao {
    // Lessons
    @Query("SELECT * FROM lesson_progress")
    fun getAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonProgress(progress: LessonProgressEntity)

    @Query("UPDATE lesson_progress SET isBookmarked = :bookmarked WHERE lessonId = :lessonId")
    suspend fun updateLessonBookmark(lessonId: String, bookmarked: Boolean)

    // Challenges
    @Query("SELECT * FROM challenge_attempts")
    fun getAllChallengeAttempts(): Flow<List<ChallengeAttemptEntity>>

    @Query("SELECT * FROM challenge_attempts WHERE challengeId = :challengeId")
    suspend fun getChallengeAttempt(challengeId: String): ChallengeAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallengeAttempt(attempt: ChallengeAttemptEntity)

    // Projects
    @Query("SELECT * FROM project_progress")
    fun getAllProjectProgress(): Flow<List<ProjectProgressEntity>>

    @Query("SELECT * FROM project_progress WHERE projectId = :projectId")
    suspend fun getProjectProgress(projectId: String): ProjectProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectProgress(progress: ProjectProgressEntity)

    // Notes
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE targetType = :targetType AND targetId = :targetId ORDER BY updatedAt DESC")
    fun getNotesForTarget(targetType: String, targetId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%'")
    suspend fun searchNotes(query: String): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    // Stats
    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun getUserStatsFlow(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStats(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStatsEntity)

    // Settings
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun getUserSettingsFlow(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getUserSettings(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserSettings(settings: UserSettingsEntity)

    // Flashcards
    @Query("SELECT * FROM flashcard_progress")
    fun getAllFlashcardProgress(): Flow<List<FlashcardProgressEntity>>

    @Query("SELECT * FROM flashcard_progress WHERE flashcardId = :flashcardId")
    suspend fun getFlashcardProgress(flashcardId: String): FlashcardProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcardProgress(progress: FlashcardProgressEntity)

    // Reset All Data
    @Query("DELETE FROM lesson_progress")
    suspend fun clearAllLessonProgress()

    @Query("DELETE FROM challenge_attempts")
    suspend fun clearAllChallengeAttempts()

    @Query("DELETE FROM project_progress")
    suspend fun clearAllProjectProgress()

    @Query("DELETE FROM notes")
    suspend fun clearAllNotes()

    @Query("DELETE FROM user_stats")
    suspend fun clearUserStats()

    @Query("DELETE FROM flashcard_progress")
    suspend fun clearAllFlashcardProgress()
}

@Database(
    entities = [
        LessonProgressEntity::class,
        ChallengeAttemptEntity::class,
        ProjectProgressEntity::class,
        NoteEntity::class,
        FlashcardProgressEntity::class,
        UserStatsEntity::class,
        UserSettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CodeQuestDatabase : RoomDatabase() {
    abstract fun dao(): CodeQuestDao
}
