package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.content.ChallengesContent
import com.example.content.CurriculumContent
import com.example.content.FlashcardsContent
import com.example.content.ProjectsContent
import com.example.content.QuestsContent
import com.example.domain.engine.MasteryEngine
import com.example.domain.model.MasteryLevel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination
import com.example.ui.viewmodel.CodeQuestViewModel

@Composable
fun HomeScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val allLessons = remember { CurriculumContent.courses.flatMap { it.modules }.flatMap { it.lessons } }
    val allChallenges = remember { ChallengesContent.challenges }
    val allProjects = remember { ProjectsContent.projects }

    val completedLessonsCount = uiState.lessonProgressMap.values.count { it.completed }
    val solvedChallengesCount = uiState.challengeAttemptsMap.values.count { it.status == "SOLVED" }
    val completedProjectsCount = uiState.projectProgressMap.values.count { it.status == "COMPLETED" }

    val totalCurriculumCount = (allLessons.size + allChallenges.size).coerceAtLeast(1)
    val totalDoneCount = completedLessonsCount + solvedChallengesCount
    val pathProgressPercent = ((totalDoneCount.toFloat() / totalCurriculumCount) * 100).toInt()

    val topicMasteries = remember(uiState.lessonProgressMap, uiState.challengeAttemptsMap) {
        MasteryEngine.calculateTopicMasteries(
            uiState.lessonProgressMap.values.toList(),
            uiState.challengeAttemptsMap.values.toList()
        )
    }
    val overallMasteryScore = if (topicMasteries.isNotEmpty()) topicMasteries.map { it.score }.average().toInt() else 0
    val overallMasteryLevel = MasteryLevel.fromScore(overallMasteryScore)

    val revisionQueue = remember(uiState.lessonProgressMap, uiState.challengeAttemptsMap) {
        MasteryEngine.generateRevisionQueue(
            uiState.lessonProgressMap.values.toList(),
            uiState.challengeAttemptsMap.values.toList()
        )
    }

    val completedTaskIds = remember(uiState.lessonProgressMap, uiState.challengeAttemptsMap, uiState.projectProgressMap) {
        val set = mutableSetOf<String>()
        uiState.lessonProgressMap.filter { it.value.completed }.forEach { set.add(it.key) }
        uiState.challengeAttemptsMap.filter { it.value.status == "SOLVED" }.forEach { set.add(it.key) }
        uiState.projectProgressMap.filter { it.value.status == "COMPLETED" }.forEach { set.add(it.key) }
        set
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Title & Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceDarkVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terminal,
                            contentDescription = "CodeQuest",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CodeQuest",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextHighEmphasis
                        )
                        Text(
                            text = "LDX NEXUS SYSTEM • 100% OFFLINE",
                            fontFamily = CodeFontFamily,
                            fontSize = 9.sp,
                            color = CyanSecondary,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Streak Pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AmberAccent.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = AmberAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${uiState.userStats.currentStreak}d",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // XP Pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldPrimary.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "XP",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${uiState.userStats.totalXp} XP",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = { viewModel.navigateTo(AppNavDestination.SEARCH) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = TextHighEmphasis)
                    }

                    IconButton(
                        onClick = { viewModel.navigateTo(AppNavDestination.SETTINGS) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = TextMediumEmphasis)
                    }
                }
            }
        }

        // 0. HERO MASCOT BANNER
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { viewModel.openFlashcards() }
                    .testTag("hero_banner_card"),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.horizontalGradient(listOf(IndigoTertiary, CyanSecondary))
                )
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_kid_hero_banner_1787773713516),
                            contentDescription = "CodeQuest Academy",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, SurfaceDark.copy(alpha = 0.9f))
                                    )
                                )
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = AmberAccent
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("ANALOGY DECK", fontSize = 9.sp, fontFamily = CodeFontFamily, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }
                        }
                    }
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Learn with Real-World Analogies",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextHighEmphasis
                                )
                                Text(
                                    text = "Fun stories, toy boxes & magic recipes for coding concepts!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMediumEmphasis
                                )
                            }
                            Button(
                                onClick = { viewModel.openFlashcards() },
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoTertiary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Explore 🃏", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 1. PROMINENT GLOBAL ACTION: CONTINUE QUEST
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { viewModel.continueQuest() }
                    .testTag("continue_quest_banner"),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.horizontalGradient(listOf(EmeraldPrimary, CyanSecondary))
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CONTINUE QUEST",
                                fontFamily = CodeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                letterSpacing = 1.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = EmeraldPrimary
                        ) {
                            Text(
                                text = "RESUME",
                                fontFamily = CodeFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF003822),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Next Target: Programming Foundations",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextHighEmphasis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Continue where you left off. Solve exercises and unlock your next milestone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMediumEmphasis
                    )
                }
            }
        }

        // 1.5 KID-FRIENDLY ANALOGY FLASHCARDS DISCOVERY ROW
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CONCEPT ANALOGIES & FLASHCARDS",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    color = TextMediumEmphasis
                )
                TextButton(
                    onClick = { viewModel.openFlashcards() },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "View All (12)",
                        fontSize = 11.sp,
                        color = CyanSecondary,
                        fontFamily = CodeFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val featuredCards = FlashcardsContent.flashcards.take(5)
                items(featuredCards) { card ->
                    val isMastered = uiState.flashcardProgressMap[card.id]?.isMastered == true
                    Card(
                        modifier = Modifier
                            .width(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.openFlashcards(initialCardId = card.id) }
                            .testTag("flashcard_item_${card.id}"),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(if (isMastered) EmeraldPrimary else BorderSubtle))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = IndigoTertiary.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = card.category.uppercase(),
                                        fontSize = 8.sp,
                                        fontFamily = CodeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = IndigoTertiary,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                                if (isMastered) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = card.conceptName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextHighEmphasis
                            )
                            Text(
                                text = card.analogyTitle,
                                fontSize = 10.sp,
                                color = AmberAccent,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = card.quickHook,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMediumEmphasis,
                                fontSize = 10.sp,
                                maxLines = 2,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // 2. CURRENT PATH PROGRESS
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CURRENT PATH",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                color = TextMediumEmphasis
                            )
                            Text(
                                text = "Full-Stack Core & CS Foundations",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextHighEmphasis
                            )
                        }
                        Text(
                            text = "$pathProgressPercent%",
                            fontFamily = CodeFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { (pathProgressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CyanSecondary,
                        trackColor = SurfaceDarkVariant
                    )
                }
            }
        }

        // 3. TODAY'S MISSION
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "TODAY'S MISSION",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberAccent
                            )
                        }
                        Text(
                            text = "15 min",
                            fontFamily = CodeFontFamily,
                            fontSize = 11.sp,
                            color = TextMediumEmphasis
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Mission #18: Master Functional Array Methods",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextHighEmphasis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(4.dp), color = SurfaceDarkVariant) {
                            Text(
                                text = "3 lessons",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                color = TextMediumEmphasis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(4.dp), color = SurfaceDarkVariant) {
                            Text(
                                text = "2 practice challenges",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                color = TextMediumEmphasis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(4.dp), color = SurfaceDarkVariant) {
                            Text(
                                text = "+120 XP",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. STATS ROW
        item {
            Text(
                text = "LEARNER METRICS",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = TextMediumEmphasis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip(
                    label = "Lessons",
                    value = "$completedLessonsCount",
                    icon = Icons.Default.MenuBook,
                    accentColor = CyanSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = "Solved",
                    value = "$solvedChallengesCount",
                    icon = Icons.Default.Code,
                    accentColor = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip(
                    label = "Projects",
                    value = "$completedProjectsCount",
                    icon = Icons.Default.Engineering,
                    accentColor = IndigoTertiary,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = "Mastery",
                    value = "$overallMasteryScore%",
                    icon = Icons.Default.Grade,
                    accentColor = AmberAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5. ACTIVE QUESTS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE QUESTS",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    color = TextMediumEmphasis
                )
            }
        }

        val displayedQuests = QuestsContent.quests.take(3)
        items(displayedQuests) { quest ->
            QuestCardView(
                quest = quest,
                completedTaskIds = completedTaskIds,
                onOpenTask = { targetType, targetId ->
                    when (targetType) {
                        "LESSON" -> {
                            val l = allLessons.find { it.id == targetId }
                            if (l != null) viewModel.openLesson(l)
                        }
                        "CHALLENGE" -> {
                            val c = allChallenges.find { it.id == targetId }
                            if (c != null) viewModel.openChallenge(c)
                        }
                        "PROJECT" -> {
                            val p = allProjects.find { it.id == targetId }
                            if (p != null) viewModel.openProject(p)
                        }
                    }
                }
            )
        }

        // 6. QUICK REVISION RECOMMENDATIONS
        if (revisionQueue.isNotEmpty()) {
            item {
                Text(
                    text = "OFFLINE REVISION QUEUE",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    color = TextMediumEmphasis
                )
            }

            items(revisionQueue.take(2)) { rev ->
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
                                text = rev.targetType,
                                fontFamily = CodeFontFamily,
                                fontSize = 10.sp,
                                color = CyanSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
