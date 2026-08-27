package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.content.ChallengesContent
import com.example.content.CurriculumContent
import com.example.domain.engine.MasteryEngine
import com.example.domain.model.MasteryLevel
import com.example.ui.components.MasteryIndicatorView
import com.example.ui.components.StatChip
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination
import com.example.ui.viewmodel.CodeQuestViewModel

@Composable
fun ProgressScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val allLessons = remember { CurriculumContent.courses.flatMap { it.modules }.flatMap { it.lessons } }
    val allChallenges = remember { ChallengesContent.challenges }

    val topicMasteries = remember(uiState.lessonProgressMap, uiState.challengeAttemptsMap) {
        MasteryEngine.calculateTopicMasteries(
            uiState.lessonProgressMap.values.toList(),
            uiState.challengeAttemptsMap.values.toList()
        )
    }

    val overallScore = if (topicMasteries.isNotEmpty()) topicMasteries.map { it.score }.average().toInt() else 0
    val overallLevel = MasteryLevel.fromScore(overallScore)

    val revisionQueue = remember(uiState.lessonProgressMap, uiState.challengeAttemptsMap) {
        MasteryEngine.generateRevisionQueue(
            uiState.lessonProgressMap.values.toList(),
            uiState.challengeAttemptsMap.values.toList()
        )
    }

    val completedLessonsCount = uiState.lessonProgressMap.values.count { it.completed }
    val solvedChallengesCount = uiState.challengeAttemptsMap.values.count { it.status == "SOLVED" }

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
                text = "MASTERY METRICS",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = AmberAccent,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Skill & Revision Intelligence",
                style = MaterialTheme.typography.headlineSmall,
                color = TextHighEmphasis
            )
        }

        // Overall Mastery Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "OVERALL MASTERY INDEX",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                color = TextMediumEmphasis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = overallLevel.label,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = when (overallLevel) {
                                    MasteryLevel.MASTERED -> EmeraldPrimary
                                    MasteryLevel.STRONG -> CyanSecondary
                                    MasteryLevel.DEVELOPING -> AmberAccent
                                    MasteryLevel.LEARNING -> IndigoTertiary
                                }
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = SurfaceDarkVariant
                        ) {
                            Text(
                                text = "$overallScore%",
                                fontFamily = CodeFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextHighEmphasis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LinearProgressIndicator(
                        progress = { (overallScore / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = EmeraldPrimary,
                        trackColor = SurfaceDarkVariant
                    )
                }
            }
        }

        // Stats Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip(
                    label = "Curriculum Completion",
                    value = "$completedLessonsCount/${allLessons.size}",
                    icon = Icons.Default.CheckCircle,
                    accentColor = CyanSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = "Challenge Pass Rate",
                    value = "$solvedChallengesCount/${allChallenges.size}",
                    icon = Icons.Default.Code,
                    accentColor = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Revision Queue
        if (revisionQueue.isNotEmpty()) {
            item {
                Text(
                    text = "REVISION FOCUS (SRS ENGINE)",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    color = TextMediumEmphasis
                )
            }

            items(revisionQueue) { rev ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            if (rev.targetType == "LESSON") {
                                val l = allLessons.find { it.id == rev.targetId }
                                if (l != null) viewModel.openLesson(l)
                            } else {
                                val c = allChallenges.find { it.id == rev.targetId }
                                if (c != null) viewModel.openChallenge(c)
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rev.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextHighEmphasis
                            )
                            Text(
                                text = rev.reason,
                                fontSize = 12.sp,
                                color = AmberAccent
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = SurfaceDarkVariant
                        ) {
                            Text(
                                text = "PRACTICE",
                                fontFamily = CodeFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyanSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Topic Mastery Breakdown
        item {
            Text(
                text = "TOPIC-BY-TOPIC MASTERY",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = TextMediumEmphasis
            )
        }

        items(topicMasteries) { mastery ->
            MasteryIndicatorView(
                mastery = mastery,
                onClick = {
                    viewModel.navigateTo(AppNavDestination.PRACTICE)
                }
            )
        }
    }
}
