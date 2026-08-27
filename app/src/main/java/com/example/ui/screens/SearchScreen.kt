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
import com.example.content.CurriculumContent
import com.example.content.FlashcardsContent
import com.example.content.ProjectsContent
import com.example.domain.model.AnalogyFlashcard
import com.example.domain.model.Challenge
import com.example.domain.model.Lesson
import com.example.domain.model.Project
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination
import com.example.ui.viewmodel.CodeQuestViewModel

data class SearchResultItem(
    val id: String,
    val type: String, // "LESSON", "CHALLENGE", "PROJECT", "NOTE"
    val title: String,
    val subtitle: String,
    val snippet: String,
    val tag: String,
    val rawTarget: Any
)

@Composable
fun SearchScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf(uiState.searchQuery) }
    var filterType by remember { mutableStateOf(uiState.searchFilter) }

    val allLessons = remember { CurriculumContent.courses.flatMap { it.modules }.flatMap { it.lessons } }
    val allChallenges = remember { ChallengesContent.challenges }
    val allProjects = remember { ProjectsContent.projects }

    val searchResults = remember(query, filterType, uiState.notes) {
        if (query.isBlank()) {
            emptyList()
        } else {
            val q = query.trim().lowercase()
            val list = mutableListOf<SearchResultItem>()

            // 1. Lessons
            if (filterType == "ALL" || filterType == "LESSONS") {
                allLessons.filter {
                    it.title.lowercase().contains(q) ||
                            it.conceptsMarkdown.lowercase().contains(q) ||
                            it.topicTag.lowercase().contains(q) ||
                            it.objective.lowercase().contains(q)
                }.forEach { l ->
                    list.add(
                        SearchResultItem(
                            id = l.id,
                            type = "LESSON",
                            title = l.title,
                            subtitle = "${l.estimatedMinutes} min read",
                            snippet = l.objective,
                            tag = l.topicTag,
                            rawTarget = l
                        )
                    )
                }
            }

            // 2. Challenges
            if (filterType == "ALL" || filterType == "CHALLENGES") {
                allChallenges.filter {
                    it.title.lowercase().contains(q) ||
                            it.description.lowercase().contains(q) ||
                            it.topicTag.lowercase().contains(q)
                }.forEach { c ->
                    list.add(
                        SearchResultItem(
                            id = c.id,
                            type = "CHALLENGE",
                            title = c.title,
                            subtitle = "${c.type.displayName} • ${c.difficulty.label}",
                            snippet = c.description,
                            tag = c.topicTag,
                            rawTarget = c
                        )
                    )
                }
            }

            // 3. Projects
            if (filterType == "ALL" || filterType == "PROJECTS") {
                allProjects.filter {
                    it.title.lowercase().contains(q) ||
                            it.description.lowercase().contains(q) ||
                            it.topicTag.lowercase().contains(q)
                }.forEach { p ->
                    list.add(
                        SearchResultItem(
                            id = p.id,
                            type = "PROJECT",
                            title = p.title,
                            subtitle = p.estimatedHours,
                            snippet = p.description,
                            tag = p.topicTag,
                            rawTarget = p
                        )
                    )
                }
            }

            // 4. Notes
            if (filterType == "ALL" || filterType == "NOTES") {
                uiState.notes.filter {
                    it.title.lowercase().contains(q) ||
                            it.content.lowercase().contains(q) ||
                            it.tags.lowercase().contains(q)
                }.forEach { n ->
                    list.add(
                        SearchResultItem(
                            id = n.id.toString(),
                            type = "NOTE",
                            title = n.title,
                            subtitle = if (n.targetTitle.isNotEmpty()) "Attached to ${n.targetTitle}" else "General Note",
                            snippet = n.content,
                            tag = n.tags.ifEmpty { "Personal" },
                            rawTarget = n
                        )
                    )
                }
            }

            // 5. Flashcards & Analogies
            if (filterType == "ALL" || filterType == "FLASHCARDS") {
                FlashcardsContent.flashcards.filter {
                    it.conceptName.lowercase().contains(q) ||
                            it.analogyTitle.lowercase().contains(q) ||
                            it.analogyStory.lowercase().contains(q) ||
                            it.quickHook.lowercase().contains(q) ||
                            it.category.lowercase().contains(q)
                }.forEach { fc ->
                    list.add(
                        SearchResultItem(
                            id = fc.id,
                            type = "FLASHCARD",
                            title = "${fc.conceptName} — ${fc.analogyTitle}",
                            subtitle = "Analogy • +${fc.xpReward} XP",
                            snippet = fc.quickHook,
                            tag = fc.category,
                            rawTarget = fc
                        )
                    )
                }
            }

            list
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(AppNavDestination.HOME) },
                    modifier = Modifier.testTag("search_back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextHighEmphasis)
                }
                Spacer(modifier = Modifier.width(4.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        viewModel.setSearchQuery(it)
                    },
                    placeholder = { Text("Search lessons, challenges, syntax, notes...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input_field"),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextMediumEmphasis)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = ""; viewModel.setSearchQuery("") }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = TextMediumEmphasis)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextHighEmphasis,
                        unfocusedTextColor = TextHighEmphasis
                    )
                )
            }
        }

        // Filter Type Chips
        item {
            val filterOptions = listOf("ALL", "LESSONS", "CHALLENGES", "PROJECTS", "FLASHCARDS", "NOTES")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filterOptions) { opt ->
                    val isSelected = filterType == opt
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            filterType = opt
                            viewModel.setSearchFilter(opt)
                        },
                        label = { Text(opt, fontFamily = CodeFontFamily, fontSize = 10.sp) },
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

        if (query.isBlank()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.Search,
                    title = "Offline Global Search",
                    message = "Type keywords like 'arrow functions', 'reduce', 'variables', or 'toy box'."
                )
            }
        } else if (searchResults.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.SearchOff,
                    title = "No results found",
                    message = "Try searching for a different keyword or removing filters."
                )
            }
        } else {
            items(searchResults) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            when (item.rawTarget) {
                                is Lesson -> viewModel.openLesson(item.rawTarget)
                                is Challenge -> viewModel.openChallenge(item.rawTarget)
                                is Project -> viewModel.openProject(item.rawTarget)
                                is AnalogyFlashcard -> viewModel.openFlashcards(initialCardId = item.rawTarget.id)
                                is com.example.data.db.NoteEntity -> viewModel.openNoteEditor(item.rawTarget)
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = when (item.type) {
                                    "LESSON" -> CyanSecondary.copy(alpha = 0.15f)
                                    "CHALLENGE" -> EmeraldPrimary.copy(alpha = 0.15f)
                                    "PROJECT" -> IndigoTertiary.copy(alpha = 0.15f)
                                    else -> AmberAccent.copy(alpha = 0.15f)
                                }
                            ) {
                                Text(
                                    text = item.type,
                                    fontFamily = CodeFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (item.type) {
                                        "LESSON" -> CyanSecondary
                                        "CHALLENGE" -> EmeraldPrimary
                                        "PROJECT" -> IndigoTertiary
                                        else -> AmberAccent
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            Text(
                                text = item.subtitle,
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                color = TextMediumEmphasis
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextHighEmphasis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = item.snippet,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMediumEmphasis,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}
