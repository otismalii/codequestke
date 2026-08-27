package com.example.ui.screens

import androidx.compose.foundation.background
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
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.*
import com.example.ui.viewmodel.CodeQuestViewModel

@Composable
fun NotesScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTagFilter by remember { mutableStateOf("ALL") }

    val allTags = remember(uiState.notes) {
        val set = mutableSetOf("ALL")
        uiState.notes.forEach { note ->
            note.tags.split(",").forEach { tag ->
                if (tag.isNotBlank()) set.add(tag.trim())
            }
        }
        set.toList()
    }

    val filteredNotes = remember(uiState.notes, selectedTagFilter) {
        val list = if (selectedTagFilter == "ALL") {
            uiState.notes
        } else {
            uiState.notes.filter { note ->
                note.tags.split(",").map { it.trim() }.contains(selectedTagFilter)
            }
        }
        // Pinned notes first
        list.sortedByDescending { it.isPinned }
    }

    Box(modifier = modifier.fillMaxSize().background(CanvasDark)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "NOTEBOOK",
                            fontFamily = CodeFontFamily,
                            fontSize = 11.sp,
                            color = CyanSecondary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Developer Notes",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextHighEmphasis
                        )
                    }

                    Button(
                        onClick = { viewModel.openNoteEditor() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.testTag("add_new_note_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color(0xFF003822), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Note", color = Color(0xFF003822), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tag Filters
            if (allTags.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(allTags) { tag ->
                            val isSelected = selectedTagFilter == tag
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedTagFilter = tag },
                                label = { Text(tag, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanSecondary.copy(alpha = 0.2f),
                                    selectedLabelColor = CyanSecondary,
                                    containerColor = SurfaceDark,
                                    labelColor = TextMediumEmphasis
                                )
                            )
                        }
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Default.NoteAlt,
                        title = "No notes yet",
                        message = "Capture key takeaways, syntax patterns, or tricky bugs as you practice.",
                        actionLabel = "Create First Note",
                        onAction = { viewModel.openNoteEditor() }
                    )
                }
            } else {
                items(filteredNotes) { note ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.openNoteEditor(note) },
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = SolidColor(if (note.isPinned) AmberAccent else BorderSubtle)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (note.isPinned) {
                                        Icon(
                                            imageVector = Icons.Default.PushPin,
                                            contentDescription = "Pinned",
                                            tint = AmberAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextHighEmphasis
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteNote(note.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = TextMediumEmphasis,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            if (note.targetTitle.isNotEmpty()) {
                                Text(
                                    text = "Attached to: ${note.targetTitle}",
                                    fontFamily = CodeFontFamily,
                                    fontSize = 11.sp,
                                    color = CyanSecondary,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMediumEmphasis,
                                maxLines = 4
                            )

                            if (note.tags.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    note.tags.split(",").filter { it.isNotBlank() }.forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = SurfaceDarkVariant
                                        ) {
                                            Text(
                                                text = tag.trim(),
                                                fontFamily = CodeFontFamily,
                                                fontSize = 10.sp,
                                                color = TextMediumEmphasis,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
