package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.content.ChallengesContent
import com.example.content.CurriculumContent
import com.example.content.ProjectsContent
import com.example.content.QuestsContent
import com.example.data.db.*
import com.example.data.repository.CodeQuestRepository
import com.example.domain.engine.CodeExecutionEngine
import com.example.domain.engine.MasteryEngine
import com.example.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppNavDestination {
    HOME,
    LEARN,
    FLASHCARDS,
    PRACTICE,
    PROJECTS,
    PROGRESS,
    NOTES,
    SETTINGS,
    SEARCH
}

data class CodeQuestUiState(
    val currentDestination: AppNavDestination = AppNavDestination.HOME,
    
    // Active Detail Overlays / Screens
    val selectedCourseId: String? = null,
    val selectedLesson: Lesson? = null,
    val selectedChallenge: Challenge? = null,
    val selectedProject: Project? = null,
    val activeNoteForEdit: NoteEntity? = null,
    val isNoteEditorOpen: Boolean = false,
    val noteEditorTargetType: String = "GENERAL",
    val noteEditorTargetId: String = "",
    val noteEditorTargetTitle: String = "",
    
    // Kid-Friendly Analogy Flashcards State
    val activeFlashcardCategory: String = "ALL",
    val currentFlashcardIndex: Int = 0,
    val isFlashcardFlipped: Boolean = false,
    val flashcardOnlyNeedsPractice: Boolean = false,
    val selectedFlashcardId: String? = null,
    
    // Interactive Code Practice State
    val currentPracticeCode: String = "",
    val executionResult: CodeExecutionResult? = null,
    val isExecutingCode: Boolean = false,
    val revealedHintCount: Int = 0,
    val isSolutionRevealed: Boolean = false,
    val quickCheckSelectedOption: Int? = null,
    val quickCheckIsAnswered: Boolean = false,
    
    // Search
    val searchQuery: String = "",
    val searchFilter: String = "ALL", // "ALL", "LESSONS", "CHALLENGES", "PROJECTS", "NOTES", "FLASHCARDS"
    
    // Persistent Database State
    val lessonProgressMap: Map<String, LessonProgressEntity> = emptyMap(),
    val challengeAttemptsMap: Map<String, ChallengeAttemptEntity> = emptyMap(),
    val projectProgressMap: Map<String, ProjectProgressEntity> = emptyMap(),
    val flashcardProgressMap: Map<String, FlashcardProgressEntity> = emptyMap(),
    val notes: List<NoteEntity> = emptyList(),
    val userStats: UserStatsEntity = UserStatsEntity(),
    val userSettings: UserSettingsEntity = UserSettingsEntity(),
    
    // Status Feedback (Toasts/Snackbars)
    val statusMessage: String? = null,
    val isExportDialogOpen: Boolean = false,
    val isImportDialogOpen: Boolean = false,
    val exportedJsonData: String? = null
)

class CodeQuestViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        CodeQuestDatabase::class.java,
        "codequest_nexus.db"
    ).fallbackToDestructiveMigration().build()

    private val repository = CodeQuestRepository(db.dao())
    private val executionEngine = CodeExecutionEngine(application)

    private val _uiState = MutableStateFlow(CodeQuestUiState())
    val uiState: StateFlow<CodeQuestUiState> = _uiState.asStateFlow()

    init {
        // Collect Lesson Progress
        viewModelScope.launch {
            repository.allLessonProgress.collect { list ->
                _uiState.update { it.copy(lessonProgressMap = list.associateBy { lp -> lp.lessonId }) }
            }
        }

        // Collect Challenge Attempts
        viewModelScope.launch {
            repository.allChallengeAttempts.collect { list ->
                _uiState.update { it.copy(challengeAttemptsMap = list.associateBy { ca -> ca.challengeId }) }
            }
        }

        // Collect Project Progress
        viewModelScope.launch {
            repository.allProjectProgress.collect { list ->
                _uiState.update { it.copy(projectProgressMap = list.associateBy { pp -> pp.projectId }) }
            }
        }

        // Collect Notes
        viewModelScope.launch {
            repository.allNotes.collect { list ->
                _uiState.update { it.copy(notes = list) }
            }
        }

        // Collect User Stats
        viewModelScope.launch {
            repository.userStats.collect { stats ->
                if (stats != null) {
                    _uiState.update { it.copy(userStats = stats) }
                }
            }
        }

        // Collect Settings
        viewModelScope.launch {
            repository.userSettings.collect { settings ->
                if (settings != null) {
                    _uiState.update { it.copy(userSettings = settings) }
                }
            }
        }

        // Collect Flashcard Progress
        viewModelScope.launch {
            repository.allFlashcardProgress.collect { list ->
                _uiState.update { it.copy(flashcardProgressMap = list.associateBy { fp -> fp.flashcardId }) }
            }
        }
    }

    fun navigateTo(dest: AppNavDestination) {
        _uiState.update {
            it.copy(
                currentDestination = dest,
                selectedLesson = null,
                selectedChallenge = null,
                selectedProject = null
            )
        }
    }

    fun selectCourse(courseId: String?) {
        _uiState.update { it.copy(selectedCourseId = courseId) }
    }

    // Continue Quest handler
    fun continueQuest() {
        val stats = _uiState.value.userStats
        val lastLesson = CurriculumContent.courses.flatMap { it.modules }.flatMap { it.lessons }.find { it.id == stats.lastLessonId }
        val lastChallenge = ChallengesContent.challenges.find { it.id == stats.lastChallengeId }

        if (lastLesson != null && _uiState.value.lessonProgressMap[lastLesson.id]?.completed != true) {
            openLesson(lastLesson)
        } else if (lastChallenge != null && _uiState.value.challengeAttemptsMap[lastChallenge.id]?.status != "SOLVED") {
            openChallenge(lastChallenge)
        } else {
            // Find first uncompleted lesson
            val firstUnfinishedLesson = CurriculumContent.courses.flatMap { it.modules }.flatMap { it.lessons }
                .firstOrNull { _uiState.value.lessonProgressMap[it.id]?.completed != true }
            if (firstUnfinishedLesson != null) {
                openLesson(firstUnfinishedLesson)
            } else {
                val firstUnfinishedCh = ChallengesContent.challenges
                    .firstOrNull { _uiState.value.challengeAttemptsMap[it.id]?.status != "SOLVED" }
                if (firstUnfinishedCh != null) {
                    openChallenge(firstUnfinishedCh)
                } else {
                    navigateTo(AppNavDestination.LEARN)
                }
            }
        }
    }

    // Lesson Operations
    fun openLesson(lesson: Lesson) {
        val savedProgress = _uiState.value.lessonProgressMap[lesson.id]
        val starterCode = if (!savedProgress?.userPracticeCode.isNullOrEmpty()) {
            savedProgress!!.userPracticeCode
        } else {
            lesson.practiceStarterCode
        }

        _uiState.update {
            it.copy(
                selectedLesson = lesson,
                selectedChallenge = null,
                selectedProject = null,
                currentPracticeCode = starterCode,
                executionResult = null,
                quickCheckSelectedOption = null,
                quickCheckIsAnswered = false
            )
        }
    }

    fun closeLesson() {
        _uiState.update { it.copy(selectedLesson = null) }
    }

    fun answerQuickCheck(optionIndex: Int) {
        _uiState.update {
            it.copy(
                quickCheckSelectedOption = optionIndex,
                quickCheckIsAnswered = true
            )
        }
    }

    fun runLessonPracticeCode() {
        val lesson = _uiState.value.selectedLesson ?: return
        val code = _uiState.value.currentPracticeCode

        _uiState.update { it.copy(isExecutingCode = true, executionResult = null) }

        viewModelScope.launch {
            val testCases = listOf(
                TestCase("Practice Output Check", "", lesson.practiceExpectedOutput)
            )
            val result = executionEngine.executeCodeWithTests(code, testCases)
            _uiState.update { it.copy(isExecutingCode = false, executionResult = result) }

            if (result.isSuccess) {
                repository.markLessonCompleted(lesson.id, code)
                showStatusMessage("Lesson completed! +50 XP")
            }
        }
    }

    fun toggleLessonBookmark(lessonId: String) {
        viewModelScope.launch {
            repository.toggleLessonBookmark(lessonId)
            val isNowBookmarked = !(_uiState.value.lessonProgressMap[lessonId]?.isBookmarked ?: false)
            showStatusMessage(if (isNowBookmarked) "Lesson bookmarked" else "Bookmark removed")
        }
    }

    // Challenge Operations
    fun openChallenge(challenge: Challenge) {
        val savedAttempt = _uiState.value.challengeAttemptsMap[challenge.id]
        val code = if (!savedAttempt?.codeSubmitted.isNullOrEmpty()) {
            savedAttempt!!.codeSubmitted
        } else {
            challenge.starterCode
        }

        _uiState.update {
            it.copy(
                selectedChallenge = challenge,
                selectedLesson = null,
                selectedProject = null,
                currentPracticeCode = code,
                executionResult = null,
                revealedHintCount = 0,
                isSolutionRevealed = false
            )
        }
    }

    fun closeChallenge() {
        _uiState.update { it.copy(selectedChallenge = null) }
    }

    fun updateCodeText(newCode: String) {
        _uiState.update { it.copy(currentPracticeCode = newCode) }
    }

    fun resetChallengeCode() {
        val ch = _uiState.value.selectedChallenge
        if (ch != null) {
            _uiState.update {
                it.copy(
                    currentPracticeCode = ch.starterCode,
                    executionResult = null
                )
            }
        }
    }

    fun revealNextHint() {
        val ch = _uiState.value.selectedChallenge ?: return
        val currentCount = _uiState.value.revealedHintCount
        if (currentCount < ch.hints.size) {
            _uiState.update { it.copy(revealedHintCount = currentCount + 1) }
        }
    }

    fun revealSolution() {
        val ch = _uiState.value.selectedChallenge ?: return
        _uiState.update {
            it.copy(
                isSolutionRevealed = true,
                currentPracticeCode = ch.solutionCode
            )
        }
    }

    fun runChallenge() {
        val ch = _uiState.value.selectedChallenge ?: return
        val code = _uiState.value.currentPracticeCode

        _uiState.update { it.copy(isExecutingCode = true, executionResult = null) }

        viewModelScope.launch {
            val result = executionEngine.executeCodeWithTests(code, ch.testCases)
            _uiState.update { it.copy(isExecutingCode = false, executionResult = result) }

            val passedCount = result.testResults.count { it.passed }
            repository.recordChallengeAttempt(
                challengeId = ch.id,
                codeSubmitted = code,
                isSolved = result.isSuccess,
                passedTests = passedCount,
                totalTests = ch.testCases.size,
                xpReward = ch.xpReward
            )

            if (result.isSuccess) {
                showStatusMessage("Challenge Passed! +${ch.xpReward} XP awarded!")
            } else {
                showStatusMessage("Some tests failed. Check the console and hint tab.")
            }
        }
    }

    fun submitMultipleChoiceChallenge(selectedIndex: Int) {
        val ch = _uiState.value.selectedChallenge ?: return
        val isCorrect = ch.correctOptionIndex == selectedIndex

        viewModelScope.launch {
            repository.recordChallengeAttempt(
                challengeId = ch.id,
                codeSubmitted = "Selected Option: $selectedIndex",
                isSolved = isCorrect,
                passedTests = if (isCorrect) 1 else 0,
                totalTests = 1,
                xpReward = ch.xpReward
            )

            val result = CodeExecutionResult(
                isSuccess = isCorrect,
                outputLogs = listOf(
                    if (isCorrect) "Correct answer verified!" else "Incorrect selection. Review the hints!"
                ),
                testResults = listOf(
                    TestResult(
                        testName = "Option Verification",
                        passed = isCorrect,
                        expected = ch.multipleChoiceOptions?.getOrNull(ch.correctOptionIndex ?: 0) ?: "",
                        actual = ch.multipleChoiceOptions?.getOrNull(selectedIndex) ?: ""
                    )
                )
            )
            _uiState.update { it.copy(executionResult = result) }

            if (isCorrect) {
                showStatusMessage("Correct! +${ch.xpReward} XP")
            }
        }
    }

    // Project Operations
    fun openProject(project: Project) {
        val saved = _uiState.value.projectProgressMap[project.id]
        val code = if (!saved?.codeSubmitted.isNullOrEmpty()) {
            saved!!.codeSubmitted
        } else {
            project.starterStructure
        }

        _uiState.update {
            it.copy(
                selectedProject = project,
                selectedLesson = null,
                selectedChallenge = null,
                currentPracticeCode = code,
                executionResult = null
            )
        }
    }

    fun closeProject() {
        _uiState.update { it.copy(selectedProject = null) }
    }

    fun verifyProjectCode() {
        val proj = _uiState.value.selectedProject ?: return
        val code = _uiState.value.currentPracticeCode

        _uiState.update { it.copy(isExecutingCode = true, executionResult = null) }

        viewModelScope.launch {
            val testCases = proj.milestones.map {
                TestCase(
                    name = it.title,
                    inputCode = it.validationSnippet,
                    expectedOutput = "true"
                )
            }

            val result = executionEngine.executeCodeWithTests(code, testCases)
            _uiState.update { it.copy(isExecutingCode = false, executionResult = result) }

            val completedMilestoneIds = proj.milestones.filterIndexed { index, _ ->
                result.testResults.getOrNull(index)?.passed == true
            }.map { it.id }

            val allPassed = result.isSuccess
            repository.saveProjectProgress(
                projectId = proj.id,
                codeSubmitted = code,
                milestoneIds = completedMilestoneIds,
                isCompleted = allPassed,
                xpReward = proj.xpReward
            )

            if (allPassed) {
                showStatusMessage("Project Completed! +${proj.xpReward} XP")
            }
        }
    }

    // Notes
    fun openNoteEditor(
        note: NoteEntity? = null,
        targetType: String = "GENERAL",
        targetId: String = "",
        targetTitle: String = ""
    ) {
        _uiState.update {
            it.copy(
                activeNoteForEdit = note,
                isNoteEditorOpen = true,
                noteEditorTargetType = note?.targetType ?: targetType,
                noteEditorTargetId = note?.targetId ?: targetId,
                noteEditorTargetTitle = note?.targetTitle ?: targetTitle
            )
        }
    }

    fun closeNoteEditor() {
        _uiState.update { it.copy(isNoteEditorOpen = false, activeNoteForEdit = null) }
    }

    fun saveNote(
        title: String,
        content: String,
        tags: String,
        isPinned: Boolean
    ) {
        val active = _uiState.value.activeNoteForEdit
        val targetType = _uiState.value.noteEditorTargetType
        val targetId = _uiState.value.noteEditorTargetId
        val targetTitle = _uiState.value.noteEditorTargetTitle

        viewModelScope.launch {
            repository.saveNote(
                id = active?.id ?: 0L,
                title = title.ifBlank { "Untitled Note" },
                content = content,
                targetType = targetType,
                targetId = targetId,
                targetTitle = targetTitle,
                tags = tags,
                isPinned = isPinned
            )
            closeNoteEditor()
            showStatusMessage("Note saved locally")
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            repository.deleteNoteById(id)
            showStatusMessage("Note deleted")
        }
    }

    // Search
    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSearchFilter(filter: String) {
        _uiState.update { it.copy(searchFilter = filter) }
    }

    // Settings & Backup
    fun updateEditorFontSize(size: Int) {
        viewModelScope.launch {
            repository.updateSettings(editorFontSize = size)
        }
    }

    fun updateEditorTheme(themeName: String) {
        viewModelScope.launch {
            repository.updateSettings(editorTheme = themeName)
        }
    }

    fun toggleDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(isDarkTheme = isDark)
        }
    }

    fun exportData() {
        viewModelScope.launch {
            val json = repository.exportDataAsJson()
            _uiState.update { it.copy(isExportDialogOpen = true, exportedJsonData = json) }
        }
    }

    fun closeExportDialog() {
        _uiState.update { it.copy(isExportDialogOpen = false, exportedJsonData = null) }
    }

    fun openImportDialog() {
        _uiState.update { it.copy(isImportDialogOpen = true) }
    }

    fun closeImportDialog() {
        _uiState.update { it.copy(isImportDialogOpen = false) }
    }

    fun importData(jsonString: String) {
        viewModelScope.launch {
            val success = repository.importDataFromJson(jsonString)
            closeImportDialog()
            if (success) {
                showStatusMessage("Data imported successfully!")
            } else {
                showStatusMessage("Failed to import JSON: Invalid schema.")
            }
        }
    }

    // Flashcards & Kid-Friendly Analogies Actions
    fun openFlashcards(category: String = "ALL", initialCardId: String? = null) {
        _uiState.update {
            it.copy(
                currentDestination = AppNavDestination.FLASHCARDS,
                activeFlashcardCategory = category,
                isFlashcardFlipped = false,
                selectedFlashcardId = initialCardId
            )
        }
    }

    fun flipFlashcard() {
        _uiState.update { it.copy(isFlashcardFlipped = !it.isFlashcardFlipped) }
    }

    fun nextFlashcard(deckSize: Int) {
        if (deckSize <= 0) return
        _uiState.update {
            it.copy(
                currentFlashcardIndex = (it.currentFlashcardIndex + 1) % deckSize,
                isFlashcardFlipped = false
            )
        }
    }

    fun prevFlashcard(deckSize: Int) {
        if (deckSize <= 0) return
        _uiState.update {
            val newIdx = if (it.currentFlashcardIndex - 1 < 0) deckSize - 1 else it.currentFlashcardIndex - 1
            it.copy(
                currentFlashcardIndex = newIdx,
                isFlashcardFlipped = false
            )
        }
    }

    fun selectFlashcardByIndex(index: Int) {
        _uiState.update {
            it.copy(
                currentFlashcardIndex = index,
                isFlashcardFlipped = false
            )
        }
    }

    fun setFlashcardCategory(category: String) {
        _uiState.update {
            it.copy(
                activeFlashcardCategory = category,
                currentFlashcardIndex = 0,
                isFlashcardFlipped = false
            )
        }
    }

    fun toggleFlashcardOnlyNeedsPractice() {
        _uiState.update {
            it.copy(
                flashcardOnlyNeedsPractice = !it.flashcardOnlyNeedsPractice,
                currentFlashcardIndex = 0,
                isFlashcardFlipped = false
            )
        }
    }

    fun rateFlashcard(cardId: String, isMastered: Boolean, xpReward: Int = 20, deckSize: Int = 0) {
        viewModelScope.launch {
            repository.rateFlashcard(cardId, isMastered, xpReward)
            val msg = if (isMastered) "Mastered! +$xpReward XP ⭐" else "Added to revision deck 🔄"
            showStatusMessage(msg)
            if (deckSize > 1) {
                nextFlashcard(deckSize)
            }
        }
    }

    fun toggleFlashcardBookmark(cardId: String) {
        viewModelScope.launch {
            repository.toggleFlashcardBookmark(cardId)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            showStatusMessage("All progress reset.")
        }
    }

    private fun showStatusMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
