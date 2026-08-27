package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.content.FlashcardsContent
import com.example.domain.model.AnalogyFlashcard
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination
import com.example.ui.viewmodel.CodeQuestViewModel

@Composable
fun FlashcardsScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val allCards = remember { FlashcardsContent.flashcards }

    // Categories list
    val categories = remember(allCards) {
        listOf("ALL") + allCards.map { it.category }.distinct()
    }

    // Filter cards by category and practice filter
    val filteredCards = remember(uiState.activeFlashcardCategory, uiState.flashcardOnlyNeedsPractice, uiState.flashcardProgressMap, allCards) {
        allCards.filter { card ->
            val matchesCategory = uiState.activeFlashcardCategory == "ALL" || card.category == uiState.activeFlashcardCategory
            val matchesPractice = if (uiState.flashcardOnlyNeedsPractice) {
                val progress = uiState.flashcardProgressMap[card.id]
                progress?.needsPractice == true || progress?.isMastered != true
            } else true
            matchesCategory && matchesPractice
        }
    }

    val safeIndex = if (filteredCards.isNotEmpty()) {
        uiState.currentFlashcardIndex.coerceIn(0, filteredCards.size - 1)
    } else 0

    val currentCard = if (filteredCards.isNotEmpty()) filteredCards[safeIndex] else null
    val currentProgress = currentCard?.let { uiState.flashcardProgressMap[it.id] }

    val masteredCount = remember(uiState.flashcardProgressMap) {
        uiState.flashcardProgressMap.values.count { it.isMastered }
    }
    val totalCount = allCards.size

    // Flip animation setup
    val rotation by animateFloatAsState(
        targetValue = if (uiState.isFlashcardFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "flashcard_flip"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 24.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.navigateTo(AppNavDestination.HOME) },
                    modifier = Modifier.size(36.dp).testTag("flashcards_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextHighEmphasis
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Concept Flashcards",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextHighEmphasis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AmberAccent.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "KID FRIENDLY",
                                fontSize = 9.sp,
                                fontFamily = CodeFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = AmberAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "Real-world analogies & visual metaphors",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMediumEmphasis
                    )
                }
            }

            // XP Badge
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
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${uiState.userStats.totalXp} XP",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Category Filter Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = uiState.activeFlashcardCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setFlashcardCategory(category) },
                    label = {
                        Text(
                            text = if (category == "ALL") "All Concepts ($totalCount)" else category,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IndigoTertiary,
                        selectedLabelColor = Color(0xFF0F172A),
                        containerColor = SurfaceDarkVariant,
                        labelColor = TextMediumEmphasis
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = if (isSelected) IndigoTertiary else BorderSubtle
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Progress & Needs Practice Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Mastered",
                        tint = AmberAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$masteredCount of $totalCount Mastered",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        color = TextHighEmphasis,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { viewModel.toggleFlashcardOnlyNeedsPractice() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Checkbox(
                        checked = uiState.flashcardOnlyNeedsPractice,
                        onCheckedChange = { viewModel.toggleFlashcardOnlyNeedsPractice() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = CyanSecondary,
                            uncheckedColor = TextSubtleEmphasis
                        ),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Needs Practice",
                        fontSize = 11.sp,
                        color = if (uiState.flashcardOnlyNeedsPractice) CyanSecondary else TextMediumEmphasis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredCards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Celebration,
                        contentDescription = "All done",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Great job! All cards in this filter are mastered!",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextHighEmphasis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.setFlashcardCategory("ALL") },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("View All Cards", color = Color(0xFF003822))
                    }
                }
            }
        } else if (currentCard != null) {
            // Card Counter Pill & Deck Position
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CARD ${safeIndex + 1} OF ${filteredCards.size}",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyanSecondary,
                    letterSpacing = 1.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (currentProgress?.isMastered == true) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldPrimary.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mastered", fontSize = 10.sp, color = EmeraldPrimary, fontFamily = CodeFontFamily, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    IconButton(
                        onClick = { viewModel.toggleFlashcardBookmark(currentCard.id) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (currentProgress?.isBookmarked == true) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (currentProgress?.isBookmarked == true) AmberAccent else TextSubtleEmphasis,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3D FLIPPABLE FLASHCARD CONTAINER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { viewModel.flipFlashcard() }
                    .testTag("interactive_flashcard")
            ) {
                if (rotation <= 90f) {
                    // FRONT OF CARD
                    FlashcardFrontView(
                        card = currentCard,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // BACK OF CARD (Mirror back to normal reading orientation)
                    FlashcardBackView(
                        card = currentCard,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ACTION CONTROLS & RATING BUTTONS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Prev Card Button
                FilledIconButton(
                    onClick = { viewModel.prevFlashcard(filteredCards.size) },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceDarkVariant),
                    modifier = Modifier.size(48.dp).testTag("flashcard_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous Card",
                        tint = TextHighEmphasis
                    )
                }

                // Still Learning / Need Practice Button
                OutlinedButton(
                    onClick = { viewModel.rateFlashcard(currentCard.id, isMastered = false, deckSize = filteredCards.size) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("flashcard_need_practice_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceDark,
                        contentColor = CoralDanger
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = SolidColor(CoralDanger.copy(alpha = 0.5f))),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Practice 🔄", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Flip Toggle
                FilledTonalButton(
                    onClick = { viewModel.flipFlashcard() },
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("flashcard_flip_btn"),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = IndigoTertiary.copy(alpha = 0.2f),
                        contentColor = IndigoTertiary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (uiState.isFlashcardFlipped) "Front 🏷️" else "Flip 📖", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Got It / Mastered Button
                Button(
                    onClick = { viewModel.rateFlashcard(currentCard.id, isMastered = true, xpReward = currentCard.xpReward, deckSize = filteredCards.size) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("flashcard_mastered_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color(0xFF003822)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mastered ⭐", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Next Card Button
                FilledIconButton(
                    onClick = { viewModel.nextFlashcard(filteredCards.size) },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceDarkVariant),
                    modifier = Modifier.size(48.dp).testTag("flashcard_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next Card",
                        tint = TextHighEmphasis
                    )
                }
            }
        }
    }
}

@Composable
fun FlashcardFrontView(
    card: AnalogyFlashcard,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(
                listOf(IndigoTertiary.copy(alpha = 0.6f), CyanSecondary.copy(alpha = 0.3f))
            )
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Front Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SurfaceDarkVariant
                ) {
                    Text(
                        text = card.category.uppercase(),
                        fontFamily = CodeFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoTertiary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldPrimary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "+${card.xpReward} XP",
                        fontFamily = CodeFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            // Visual Asset Illustration or Metaphor Art
            val drawableResId = getDrawableIdForName(card.imageDrawableResName)
            if (drawableResId != null) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                ) {
                    Image(
                        painter = painterResource(id = drawableResId),
                        contentDescription = card.analogyTitle,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(IndigoTertiary.copy(alpha = 0.3f), Color.Transparent))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getIconForName(card.iconName),
                        contentDescription = card.conceptName,
                        tint = CyanSecondary,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            // Concept Title & Analogy Title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = card.conceptName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextHighEmphasis,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberAccent.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "METAPHOR: ${card.analogyTitle}",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = card.quickHook,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMediumEmphasis,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            // Flip Prompt Helper
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceDarkVariant,
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = CyanSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TAP CARD TO REVEAL STORY & CODE",
                        fontFamily = CodeFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanSecondary,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun FlashcardBackView(
    card: AnalogyFlashcard,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(
                listOf(EmeraldPrimary.copy(alpha = 0.6f), CyanSecondary.copy(alpha = 0.3f))
            )
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = card.analogyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextHighEmphasis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = EmeraldPrimary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "ANALOGY",
                        fontFamily = CodeFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Real-world Story Box
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkVariant),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🧸 The Story & Metaphor",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AmberAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = card.analogyStory,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextHighEmphasis,
                        lineHeight = 20.sp
                    )
                }
            }

            // Code Translation Box
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkVariant),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "💻 In Real Code:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = CyanSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = card.codeExplanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMediumEmphasis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Code snippet block
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(CodeCanvas)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = card.codeSnippet,
                            fontFamily = CodeFontFamily,
                            fontSize = 11.sp,
                            color = TextHighEmphasis,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Fun Pro Tip / Superhero Fact
            Card(
                colors = CardDefaults.cardColors(containerColor = IndigoTertiary.copy(alpha = 0.1f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(IndigoTertiary.copy(alpha = 0.3f))),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AmberAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pro Tip: ${card.funFact}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextHighEmphasis,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// Helper to map generated drawable names to R.drawable IDs
private fun getDrawableIdForName(name: String?): Int? {
    return when (name) {
        "img_analogy_variables_1787773742635" -> R.drawable.img_analogy_variables_1787773742635
        "img_analogy_loops_1787773757893" -> R.drawable.img_analogy_loops_1787773757893
        "img_analogy_functions_1787773774810" -> R.drawable.img_analogy_functions_1787773774810
        "img_analogy_conditionals_1787773793246" -> R.drawable.img_analogy_conditionals_1787773793246
        else -> null
    }
}

// Helper for fallback icons
private fun getIconForName(iconName: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (iconName) {
        "inventory_2" -> Icons.Default.Inventory2
        "alt_route" -> Icons.Default.AltRoute
        "repeat" -> Icons.Default.Repeat
        "auto_fix_high" -> Icons.Default.AutoFixHigh
        "view_stream" -> Icons.Default.ViewStream
        "badge" -> Icons.Default.Badge
        "category" -> Icons.Default.Category
        "pest_control" -> Icons.Default.PestControl
        "toggle_on" -> Icons.Default.ToggleOn
        "output" -> Icons.Default.Output
        "all_inclusive" -> Icons.Default.AllInclusive
        "notifications_active" -> Icons.Default.NotificationsActive
        else -> Icons.Default.Lightbulb
    }
}
