package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.content.CurriculumContent
import com.example.domain.model.Course
import com.example.domain.model.Lesson
import com.example.domain.model.Module
import com.example.ui.components.CodeEditorView
import com.example.ui.components.ConsoleOutputView
import com.example.ui.theme.*
import com.example.ui.viewmodel.CodeQuestViewModel

@Composable
fun LearnScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val courses = remember { CurriculumContent.courses }
    val selectedCourseId = uiState.selectedCourseId ?: courses.first().id
    val currentCourse = courses.find { it.id == selectedCourseId } ?: courses.first()

    if (uiState.selectedLesson != null) {
        LessonDetailView(
            lesson = uiState.selectedLesson!!,
            viewModel = viewModel,
            modifier = modifier
        )
    } else {
        CurriculumExplorerView(
            courses = courses,
            selectedCourse = currentCourse,
            onSelectCourse = { viewModel.selectCourse(it.id) },
            lessonProgressMap = uiState.lessonProgressMap,
            onOpenLesson = { viewModel.openLesson(it) },
            onOpenFlashcards = { viewModel.openFlashcards() },
            modifier = modifier
        )
    }
}

@Composable
private fun CurriculumExplorerView(
    courses: List<Course>,
    selectedCourse: Course,
    onSelectCourse: (Course) -> Unit,
    lessonProgressMap: Map<String, com.example.data.db.LessonProgressEntity>,
    onOpenLesson: (Lesson) -> Unit,
    onOpenFlashcards: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "CURRICULUM TREE",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = CyanSecondary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Structured Learning Paths",
                style = MaterialTheme.typography.headlineSmall,
                color = TextHighEmphasis
            )
        }

        // Kid Friendly Analogies & Flashcards Callout
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenFlashcards() }
                    .testTag("learn_flashcards_banner"),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(IndigoTertiary, CyanSecondary)
                    )
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(IndigoTertiary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Flashcards",
                            tint = AmberAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Analogy Flashcards Deck",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextHighEmphasis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(shape = RoundedCornerShape(4.dp), color = AmberAccent.copy(alpha = 0.2f)) {
                                Text("KID-FRIENDLY", fontSize = 8.sp, color = AmberAccent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                            }
                        }
                        Text(
                            text = "12 visual concept cards with toy boxes, roller coasters & magic recipes",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMediumEmphasis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open",
                        tint = CyanSecondary
                    )
                }
            }
        }

        // Course Selector Row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(courses) { course ->
                    val isSelected = course.id == selectedCourse.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCourse(course) },
                        label = {
                            Text(
                                text = course.title,
                                fontFamily = CodeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = EmeraldPrimary,
                            containerColor = SurfaceDark,
                            labelColor = TextMediumEmphasis
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = BorderSubtle,
                            selectedBorderColor = EmeraldPrimary
                        )
                    )
                }
            }
        }

        // Selected Course Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = selectedCourse.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextHighEmphasis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedCourse.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMediumEmphasis
                    )
                }
            }
        }

        // Modules & Lessons List
        items(selectedCourse.modules) { module ->
            ModuleItemView(
                module = module,
                lessonProgressMap = lessonProgressMap,
                onOpenLesson = onOpenLesson
            )
        }
    }
}

@Composable
private fun ModuleItemView(
    module: Module,
    lessonProgressMap: Map<String, com.example.data.db.LessonProgressEntity>,
    onOpenLesson: (Lesson) -> Unit
) {
    var isExpanded by remember { mutableStateOf(true) }
    val completedCount = module.lessons.count { lessonProgressMap[it.id]?.completed == true }
    val isAllCompleted = completedCount == module.lessons.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(if (isAllCompleted) EmeraldPrimary else BorderSubtle)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextHighEmphasis
                        )
                        if (isAllCompleted) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Completed",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = "${module.lessons.size} lessons • $completedCount completed",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        color = TextMediumEmphasis
                    )
                }

                IconButton(onClick = { isExpanded = !isExpanded }) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle",
                        tint = TextMediumEmphasis
                    )
                }
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = BorderSubtle)
                Spacer(modifier = Modifier.height(6.dp))

                module.lessons.forEach { lesson ->
                    val isDone = lessonProgressMap[lesson.id]?.completed == true
                    val isBookmarked = lessonProgressMap[lesson.id]?.isBookmarked == true

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenLesson(lesson) }
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isDone) EmeraldPrimary else TextMediumEmphasis,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextHighEmphasis,
                                fontWeight = if (isDone) FontWeight.Normal else FontWeight.Medium
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${lesson.estimatedMinutes} min",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 11.sp,
                                    color = TextMediumEmphasis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "• ${lesson.topicTag}",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 11.sp,
                                    color = CyanSecondary
                                )
                            }
                        }

                        if (isBookmarked) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "Bookmarked",
                                tint = AmberAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Open",
                            tint = TextMediumEmphasis,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: Lesson,
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val isBookmarked = uiState.lessonProgressMap[lesson.id]?.isBookmarked == true
    val isCompleted = uiState.lessonProgressMap[lesson.id]?.completed == true

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Navigation Top Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.closeLesson() },
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextHighEmphasis)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.toggleLessonBookmark(lesson.id) },
                        modifier = Modifier.testTag("bookmark_lesson_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) AmberAccent else TextMediumEmphasis
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.openNoteEditor(
                                targetType = "LESSON",
                                targetId = lesson.id,
                                targetTitle = lesson.title
                            )
                        },
                        modifier = Modifier.testTag("add_lesson_note_button")
                    ) {
                        Icon(imageVector = Icons.Default.NoteAdd, contentDescription = "Note", tint = CyanSecondary)
                    }
                }
            }
        }

        // Lesson Title & Objective
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = CyanSecondary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${lesson.estimatedMinutes} MIN READ",
                            fontFamily = CodeFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• ${lesson.topicTag}",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        color = TextMediumEmphasis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextHighEmphasis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDarkVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Objective: ${lesson.objective}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextHighEmphasis
                        )
                    }
                }
            }
        }

        // Concepts Body
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CORE CONCEPTS",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = lesson.conceptsMarkdown,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextHighEmphasis
                    )
                }
            }
        }

        // Code Example
        item {
            Text(
                text = "SYNTAX EXAMPLE",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = TextMediumEmphasis
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeEditorView(
                code = lesson.codeExample,
                onCodeChange = {},
                readOnly = true,
                fontSize = uiState.userSettings.editorFontSize
            )
        }

        // Quick Check Quiz (if available)
        if (lesson.quickCheck != null) {
            val qc = lesson.quickCheck
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(IndigoTertiary.copy(alpha = 0.5f))),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Quiz, contentDescription = null, tint = IndigoTertiary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "QUICK CHECK",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IndigoTertiary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = qc.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextHighEmphasis
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        qc.options.forEachIndexed { index, option ->
                            val isSelected = uiState.quickCheckSelectedOption == index
                            val isCorrect = qc.correctIndex == index
                            val showFeedback = uiState.quickCheckIsAnswered

                            val optionBg = when {
                                showFeedback && isCorrect -> EmeraldPrimary.copy(alpha = 0.2f)
                                showFeedback && isSelected && !isCorrect -> CoralDanger.copy(alpha = 0.2f)
                                isSelected -> SurfaceDarkVariant
                                else -> CodeCanvas
                            }

                            val optionBorder = when {
                                showFeedback && isCorrect -> EmeraldPrimary
                                showFeedback && isSelected && !isCorrect -> CoralDanger
                                else -> BorderSubtle
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(optionBg)
                                    .border(1.dp, optionBorder, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.answerQuickCheck(index) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${('A' + index)}. ",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showFeedback && isCorrect) EmeraldPrimary else TextMediumEmphasis
                                )
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextHighEmphasis
                                )
                            }
                        }

                        if (uiState.quickCheckIsAnswered) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = qc.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMediumEmphasis
                            )
                        }
                    }
                }
            }
        }

        // Interactive Practice Section
        item {
            Text(
                text = "PRACTICE EXERCISE",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = lesson.practicePrompt,
                style = MaterialTheme.typography.bodyMedium,
                color = TextHighEmphasis
            )
            Spacer(modifier = Modifier.height(10.dp))

            CodeEditorView(
                code = uiState.currentPracticeCode,
                onCodeChange = { viewModel.updateCodeText(it) },
                fontSize = uiState.userSettings.editorFontSize
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { viewModel.updateCodeText(lesson.practiceStarterCode) }
                ) {
                    Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }

                Button(
                    onClick = { viewModel.runLessonPracticeCode() },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.testTag("run_lesson_code_button")
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF003822), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run & Complete", color = Color(0xFF003822), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            ConsoleOutputView(
                result = uiState.executionResult,
                isExecuting = uiState.isExecutingCode
            )
        }
    }
}
