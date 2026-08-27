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
import com.example.content.ChallengesContent
import com.example.domain.model.Challenge
import com.example.domain.model.ChallengeType
import com.example.domain.model.Difficulty
import com.example.ui.components.CodeEditorView
import com.example.ui.components.ConsoleOutputView
import com.example.ui.theme.*
import com.example.ui.viewmodel.CodeQuestViewModel

@Composable
fun PracticeScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val allChallenges = remember { ChallengesContent.challenges }

    if (uiState.selectedChallenge != null) {
        ChallengeWorkspaceView(
            challenge = uiState.selectedChallenge!!,
            viewModel = viewModel,
            modifier = modifier
        )
    } else {
        ChallengeListView(
            challenges = allChallenges,
            challengeAttemptsMap = uiState.challengeAttemptsMap,
            onOpenChallenge = { viewModel.openChallenge(it) },
            modifier = modifier
        )
    }
}

@Composable
private fun ChallengeListView(
    challenges: List<Challenge>,
    challengeAttemptsMap: Map<String, com.example.data.db.ChallengeAttemptEntity>,
    onOpenChallenge: (Challenge) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTypeFilter by remember { mutableStateOf("ALL") }
    var selectedTopicFilter by remember { mutableStateOf("ALL") }

    val filteredChallenges = remember(selectedTypeFilter, selectedTopicFilter, challenges) {
        challenges.filter { ch ->
            val matchType = selectedTypeFilter == "ALL" || ch.type.name == selectedTypeFilter
            val matchTopic = selectedTopicFilter == "ALL" || ch.topicTag.equals(selectedTopicFilter, ignoreCase = true)
            matchType && matchTopic
        }
    }

    val topics = remember { listOf("ALL", "Variables", "Conditionals", "Loops", "Functions", "Arrays", "Array Methods", "Objects", "Async JS", "Types", "Algorithms") }
    val types = remember { listOf("ALL", "BUILD", "FIX", "PREDICT", "COMPLETE", "DEBUG", "MULTIPLE_CHOICE") }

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
                text = "PRACTICE ARENA",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = EmeraldPrimary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Coding Challenges",
                style = MaterialTheme.typography.headlineSmall,
                color = TextHighEmphasis
            )
        }

        // Topic Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(topics) { topic ->
                    val isSelected = selectedTopicFilter == topic
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTopicFilter = topic },
                        label = { Text(topic, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = EmeraldPrimary,
                            containerColor = SurfaceDark,
                            labelColor = TextMediumEmphasis
                        )
                    )
                }
            }
        }

        // Type Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(types) { typeName ->
                    val isSelected = selectedTypeFilter == typeName
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTypeFilter = typeName },
                        label = { Text(typeName, fontFamily = CodeFontFamily, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanSecondary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanSecondary,
                            containerColor = SurfaceDarkVariant,
                            labelColor = TextMediumEmphasis
                        )
                    )
                }
            }
        }

        // Challenges List
        items(filteredChallenges) { challenge ->
            val attempt = challengeAttemptsMap[challenge.id]
            val isSolved = attempt?.status == "SOLVED"
            val isAttempted = attempt?.status == "ATTEMPTED"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenChallenge(challenge) },
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = SolidColor(if (isSolved) EmeraldPrimary else BorderSubtle)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = SurfaceDarkVariant
                            ) {
                                Text(
                                    text = challenge.type.displayName.uppercase(),
                                    fontFamily = CodeFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = when (challenge.difficulty) {
                                    Difficulty.BEGINNER -> EmeraldPrimary.copy(alpha = 0.15f)
                                    Difficulty.INTERMEDIATE -> AmberAccent.copy(alpha = 0.15f)
                                    Difficulty.ADVANCED -> CoralDanger.copy(alpha = 0.15f)
                                    Difficulty.EXPERT -> IndigoTertiary.copy(alpha = 0.15f)
                                }
                            ) {
                                Text(
                                    text = challenge.difficulty.label.uppercase(),
                                    fontFamily = CodeFontFamily,
                                    fontSize = 9.sp,
                                    color = when (challenge.difficulty) {
                                        Difficulty.BEGINNER -> EmeraldPrimary
                                        Difficulty.INTERMEDIATE -> AmberAccent
                                        Difficulty.ADVANCED -> CoralDanger
                                        Difficulty.EXPERT -> IndigoTertiary
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = challenge.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextHighEmphasis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = challenge.topicTag,
                            fontFamily = CodeFontFamily,
                            fontSize = 11.sp,
                            color = TextMediumEmphasis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmberAccent.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "+${challenge.xpReward} XP",
                                fontFamily = CodeFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (isSolved) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Solved",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (isAttempted) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = "Attempted",
                                tint = AmberAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Start",
                                tint = TextMediumEmphasis,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeWorkspaceView(
    challenge: Challenge,
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var activeTab by remember { mutableStateOf(0) } // 0: Editor, 1: Tests, 2: Hints, 3: Solution

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Navigation Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.closeChallenge() },
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextHighEmphasis)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberAccent.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "+${challenge.xpReward} XP",
                            fontFamily = CodeFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            viewModel.openNoteEditor(
                                targetType = "CHALLENGE",
                                targetId = challenge.id,
                                targetTitle = challenge.title
                            )
                        }
                    ) {
                        Icon(imageVector = Icons.Default.NoteAdd, contentDescription = "Note", tint = CyanSecondary)
                    }
                }
            }
        }

        // Title and description
        item {
            Column {
                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextHighEmphasis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${challenge.type.displayName} • ${challenge.topicTag} • ${challenge.difficulty.label}",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        color = CyanSecondary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = challenge.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextHighEmphasis,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Multiple Choice Mode
        if (challenge.type == ChallengeType.MULTIPLE_CHOICE && challenge.multipleChoiceOptions != null) {
            item {
                Text(
                    text = "SELECT THE CORRECT ANSWER",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    color = AmberAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                challenge.multipleChoiceOptions.forEachIndexed { index, option ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.submitMultipleChoiceChallenge(index) },
                        colors = CardDefaults.cardColors(containerColor = SurfaceDarkVariant),
                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${('A' + index)}. ",
                                fontFamily = CodeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyanSecondary
                            )
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextHighEmphasis
                            )
                        }
                    }
                }
            }

            item {
                ConsoleOutputView(
                    result = uiState.executionResult,
                    isExecuting = uiState.isExecutingCode
                )
            }
        } else {
            // Code-Based Challenge Workspace with Tabs
            item {
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = SurfaceDark,
                    contentColor = EmeraldPrimary,
                    divider = { Divider(color = BorderSubtle) }
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("Code", fontFamily = CodeFontFamily, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text("Tests (${challenge.testCases.size})", fontFamily = CodeFontFamily, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        text = { Text("Hints (${challenge.hints.size})", fontFamily = CodeFontFamily, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = activeTab == 3,
                        onClick = { activeTab = 3 },
                        text = { Text("Solution", fontFamily = CodeFontFamily, fontSize = 12.sp) }
                    )
                }
            }

            // Tab Content
            when (activeTab) {
                0 -> { // Code Editor Tab
                    item {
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
                                onClick = { viewModel.resetChallengeCode() }
                            ) {
                                Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset")
                            }

                            Button(
                                onClick = { viewModel.runChallenge() },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.testTag("run_challenge_button")
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF003822), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Run Tests", color = Color(0xFF003822), fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        ConsoleOutputView(
                            result = uiState.executionResult,
                            isExecuting = uiState.isExecutingCode
                        )
                    }
                }
                1 -> { // Test Cases Tab
                    items(challenge.testCases) { testCase ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = testCase.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextHighEmphasis
                                )
                                if (testCase.inputCode.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Input: ${testCase.inputCode}",
                                        fontFamily = CodeFontFamily,
                                        fontSize = 12.sp,
                                        color = CyanSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Expected: ${testCase.expectedOutput}",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 12.sp,
                                    color = EmeraldPrimary
                                )
                            }
                        }
                    }
                }
                2 -> { // Hints Tab
                    item {
                        if (challenge.hints.isEmpty()) {
                            Text(
                                text = "No hints needed for this challenge. Think about edge cases!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMediumEmphasis
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                for (i in 0 until uiState.revealedHintCount) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(AmberAccent.copy(alpha = 0.5f))),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "HINT #${i + 1}",
                                                fontFamily = CodeFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AmberAccent
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = challenge.hints[i],
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextHighEmphasis
                                            )
                                        }
                                    }
                                }

                                if (uiState.revealedHintCount < challenge.hints.size) {
                                    Button(
                                        onClick = { viewModel.revealNextHint() },
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberAccent),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Reveal Hint (${uiState.revealedHintCount + 1}/${challenge.hints.size})",
                                            color = Color(0xFF332000),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> { // Solution Tab
                    item {
                        if (challenge.solutionCode.isEmpty()) {
                            Text(
                                text = "Solution hidden. Complete test cases to unlock.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMediumEmphasis
                            )
                        } else if (!uiState.isSolutionRevealed) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Ready to inspect the reference solution?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextHighEmphasis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.revealSolution() },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                                ) {
                                    Text("Reveal Reference Solution", color = Color.White)
                                }
                            }
                        } else {
                            Column {
                                Text(
                                    text = "REFERENCE SOLUTION",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                CodeEditorView(
                                    code = challenge.solutionCode,
                                    onCodeChange = {},
                                    readOnly = true,
                                    fontSize = uiState.userSettings.editorFontSize
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
