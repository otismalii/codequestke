package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.ExportDialog
import com.example.ui.components.ImportDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination
import com.example.ui.viewmodel.CodeQuestViewModel

@Composable
fun SettingsScreen(
    viewModel: CodeQuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var isResetConfirmOpen by remember { mutableStateOf(false) }

    if (isResetConfirmOpen) {
        ConfirmationDialog(
            title = "Reset All Progress?",
            message = "This will erase your completed lessons, solved challenges, notes, and streak stats. This action cannot be undone unless you have an exported JSON backup.",
            confirmText = "Reset Everything",
            isDestructive = true,
            onConfirm = {
                viewModel.resetAllProgress()
                isResetConfirmOpen = false
            },
            onDismiss = { isResetConfirmOpen = false }
        )
    }

    if (uiState.isExportDialogOpen && uiState.exportedJsonData != null) {
        ExportDialog(
            jsonData = uiState.exportedJsonData!!,
            onDismiss = { viewModel.closeExportDialog() }
        )
    }

    if (uiState.isImportDialogOpen) {
        ImportDialog(
            onImport = { viewModel.importData(it) },
            onDismiss = { viewModel.closeImportDialog() }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(AppNavDestination.HOME) },
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextHighEmphasis)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "SETTINGS & SYSTEM",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        color = CyanSecondary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Preferences & Data",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextHighEmphasis
                    )
                }
            }
        }

        // 1. Editor Configuration
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "EDITOR PREFERENCES",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Code Editor Font Size",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextHighEmphasis
                            )
                            Text(
                                text = "Current: ${uiState.userSettings.editorFontSize} sp",
                                fontSize = 12.sp,
                                color = TextMediumEmphasis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (uiState.userSettings.editorFontSize > 11) {
                                        viewModel.updateEditorFontSize(uiState.userSettings.editorFontSize - 1)
                                    }
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = TextHighEmphasis)
                            }
                            Text(
                                text = "${uiState.userSettings.editorFontSize}",
                                fontFamily = CodeFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            IconButton(
                                onClick = {
                                    if (uiState.userSettings.editorFontSize < 22) {
                                        viewModel.updateEditorFontSize(uiState.userSettings.editorFontSize + 1)
                                    }
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = TextHighEmphasis)
                            }
                        }
                    }
                }
            }
        }

        // 2. Data Persistence & Backup
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "LOCAL DATA & OFFLINE BACKUP",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "CodeQuest stores 100% of your progress, completed tests, and notes on-device in Room SQLite. You can export or restore your progress anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMediumEmphasis
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.exportData() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_data_button"),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary)
                        ) {
                            Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export JSON", color = EmeraldPrimary)
                        }

                        OutlinedButton(
                            onClick = { viewModel.openImportDialog() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_data_button"),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyanSecondary)
                        ) {
                            Icon(imageVector = Icons.Default.FileUpload, contentDescription = null, tint = CyanSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import JSON", color = CyanSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { isResetConfirmOpen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_progress_button"),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CoralDanger)
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset All Progress", color = CoralDanger)
                    }
                }
            }
        }

        // 3. System Architecture & Specs
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SYSTEM ARCHITECTURE",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoTertiary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val specs = listOf(
                        "Runtime" to "Isolated In-Memory JavaScript Sandbox",
                        "Database" to "Room SQLite with reactive Kotlin Flows",
                        "Offline Capability" to "100% Offline (Zero external network dependencies)",
                        "Architecture" to "LDX Nexus Clean Architecture (Kotlin / Compose M3)",
                        "Telemetry" to "Zero trackers / Complete privacy"
                    )

                    specs.forEach { (label, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                color = TextMediumEmphasis
                            )
                            Text(
                                text = value,
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                color = TextHighEmphasis
                            )
                        }
                    }
                }
            }
        }
    }
}
