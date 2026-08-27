package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.NoteEditorDialog
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination
import com.example.ui.viewmodel.CodeQuestViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CodeQuestViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()

            CodeQuestTheme(darkTheme = uiState.userSettings.isDarkTheme) {
                CodeQuestApp(viewModel = viewModel)
            }
        }
    }
}

data class BottomNavItem(
    val destination: AppNavDestination,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun CodeQuestApp(viewModel: CodeQuestViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Show status snackbar message if triggered
    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearStatusMessage()
        }
    }

    // Global Note Editor Dialog
    if (uiState.isNoteEditorOpen) {
        NoteEditorDialog(
            note = uiState.activeNoteForEdit,
            targetType = uiState.noteEditorTargetType,
            targetId = uiState.noteEditorTargetId,
            targetTitle = uiState.noteEditorTargetTitle,
            onDismiss = { viewModel.closeNoteEditor() },
            onSave = { title, content, tags, isPinned ->
                viewModel.saveNote(title, content, tags, isPinned)
            }
        )
    }

    val navItems = listOf(
        BottomNavItem(AppNavDestination.HOME, "Home", Icons.Default.Home, "nav_home"),
        BottomNavItem(AppNavDestination.LEARN, "Learn", Icons.Default.MenuBook, "nav_learn"),
        BottomNavItem(AppNavDestination.PRACTICE, "Practice", Icons.Default.Code, "nav_practice"),
        BottomNavItem(AppNavDestination.PROJECTS, "Projects", Icons.Default.Engineering, "nav_projects"),
        BottomNavItem(AppNavDestination.PROGRESS, "Progress", Icons.Default.Insights, "nav_progress"),
        BottomNavItem(AppNavDestination.NOTES, "Notes", Icons.Default.EditNote, "nav_notes")
    )

    // Hide bottom bar when deep inside a lesson, challenge, or project view for maximized code editor space
    val isDeepWorkspaceOpen = uiState.selectedLesson != null ||
            uiState.selectedChallenge != null ||
            uiState.selectedProject != null

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CanvasDark,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                snackbar = { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceDarkVariant,
                        contentColor = TextHighEmphasis,
                        actionColor = EmeraldPrimary,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                    )
                }
            )
        },
        bottomBar = {
            if (!isDeepWorkspaceOpen && uiState.currentDestination != AppNavDestination.SEARCH && uiState.currentDestination != AppNavDestination.SETTINGS) {
                NavigationBar(
                    containerColor = SurfaceDark,
                    tonalElevation = 8.dp,
                    modifier = Modifier.testTag("bottom_navigation_bar")
                ) {
                    navItems.forEach { item ->
                        val isSelected = uiState.currentDestination == item.destination
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.navigateTo(item.destination) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontFamily = CodeFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                unselectedIconColor = TextMediumEmphasis,
                                unselectedTextColor = TextMediumEmphasis,
                                indicatorColor = EmeraldPrimary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentDestination) {
                AppNavDestination.HOME -> HomeScreen(viewModel = viewModel)
                AppNavDestination.LEARN -> LearnScreen(viewModel = viewModel)
                AppNavDestination.FLASHCARDS -> FlashcardsScreen(viewModel = viewModel)
                AppNavDestination.PRACTICE -> PracticeScreen(viewModel = viewModel)
                AppNavDestination.PROJECTS -> ProjectsScreen(viewModel = viewModel)
                AppNavDestination.PROGRESS -> ProgressScreen(viewModel = viewModel)
                AppNavDestination.NOTES -> NotesScreen(viewModel = viewModel)
                AppNavDestination.SEARCH -> SearchScreen(viewModel = viewModel)
                AppNavDestination.SETTINGS -> SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
