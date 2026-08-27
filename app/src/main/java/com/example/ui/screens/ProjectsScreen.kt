package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.content.ProjectsContent
import com.example.domain.model.Project
import com.example.ui.components.CodeEditorView
import com.example.ui.components.ConsoleOutputView
import com.example.ui.theme.*
import com.example.ui.viewmodel.CodeQuestViewModel

@Composable
fun ProjectsScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val allProjects = remember { ProjectsContent.projects }

    if (uiState.selectedProject != null) {
        ProjectWorkspaceView(
            project = uiState.selectedProject!!,
            viewModel = viewModel,
            modifier = modifier
        )
    } else {
        ProjectListView(
            projects = allProjects,
            projectProgressMap = uiState.projectProgressMap,
            onOpenProject = { viewModel.openProject(it) },
            modifier = modifier
        )
    }
}

@Composable
private fun ProjectListView(
    projects: List<Project>,
    projectProgressMap: Map<String, com.example.data.db.ProjectProgressEntity>,
    onOpenProject: (Project) -> Unit,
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
                text = "MINI-PROJECTS",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = IndigoTertiary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Software Engineering Labs",
                style = MaterialTheme.typography.headlineSmall,
                color = TextHighEmphasis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Build functional engines, state managers, and algorithmic modules.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMediumEmphasis
            )
        }

        items(projects) { project ->
            val progress = projectProgressMap[project.id]
            val isCompleted = progress?.status == "COMPLETED"
            val milestoneCount = project.milestones.size
            val completedMilestones = progress?.completedMilestoneIds?.split(",")?.filter { it.isNotBlank() }?.size ?: 0

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenProject(project) },
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = SolidColor(if (isCompleted) EmeraldPrimary else BorderSubtle)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = IndigoTertiary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "${project.estimatedHours.uppercase()} • ${project.difficulty.label.uppercase()}",
                                fontFamily = CodeFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = IndigoTertiary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmberAccent.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "+${project.xpReward} XP",
                                fontFamily = CodeFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextHighEmphasis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = project.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMediumEmphasis
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Milestones: $completedMilestones/$milestoneCount",
                            fontFamily = CodeFontFamily,
                            fontSize = 11.sp,
                            color = TextMediumEmphasis
                        )

                        if (isCompleted) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Completed",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Open Lab",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 12.sp,
                                    color = CyanSecondary
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = CyanSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectWorkspaceView(
    project: Project,
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val savedProgress = uiState.projectProgressMap[project.id]
    val completedMilestoneSet = remember(savedProgress) {
        savedProgress?.completedMilestoneIds?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Navigation Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.closeProject() },
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextHighEmphasis)
                }

                IconButton(
                    onClick = {
                        viewModel.openNoteEditor(
                            targetType = "PROJECT",
                            targetId = project.id,
                            targetTitle = project.title
                        )
                    }
                ) {
                    Icon(imageVector = Icons.Default.NoteAdd, contentDescription = "Note", tint = CyanSecondary)
                }
            }
        }

        // Title and requirements
        item {
            Column {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextHighEmphasis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${project.topicTag} • ${project.estimatedHours} • ${project.difficulty.label}",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    color = IndigoTertiary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "REQUIREMENTS SPECIFICATION",
                            fontFamily = CodeFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        project.requirements.forEach { req ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("• ", color = CyanSecondary)
                                Text(
                                    text = req,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextHighEmphasis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Milestones
        item {
            Text(
                text = "MILESTONES & VALIDATION CRITERIA",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = TextMediumEmphasis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                project.milestones.forEach { m ->
                    val isDone = completedMilestoneSet.contains(m.id)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDarkVariant),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isDone) EmeraldPrimary else TextMediumEmphasis,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = m.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextHighEmphasis
                                )
                                Text(
                                    text = m.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMediumEmphasis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Project Code Editor
        item {
            Text(
                text = "PROJECT IMPLEMENTATION",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))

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
                    onClick = { viewModel.updateCodeText(project.starterStructure) }
                ) {
                    Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset Starter")
                }

                Button(
                    onClick = { viewModel.verifyProjectCode() },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.testTag("verify_project_button")
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF003822), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verify Project", color = Color(0xFF003822), fontWeight = FontWeight.Bold)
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
