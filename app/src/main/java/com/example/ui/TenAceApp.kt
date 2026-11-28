package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.Subject
import com.example.ui.components.BoardSettingsDialog
import com.example.ui.components.BookmarksDialog
import com.example.ui.screens.HubScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.PyqAnalyzerScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.viewmodel.PracticeViewModel
import com.example.ui.viewmodel.PyqAnalyzerViewModel
import com.example.ui.viewmodel.TutorViewModel

private enum class TenAceDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HUB("hub", R.string.nav_hub, Icons.Rounded.Home, Icons.Outlined.Home),
    TUTOR("tutor", R.string.nav_tutor, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    PATTERNS("patterns", R.string.nav_patterns, Icons.Rounded.Insights, Icons.Outlined.Insights),
    PRACTICE("practice", R.string.nav_practice, Icons.Rounded.Quiz, Icons.Outlined.Quiz)
}

@Composable
fun TenAceApp(
    tutorViewModel: TutorViewModel = viewModel(),
    pyqViewModel: PyqAnalyzerViewModel = viewModel(),
    practiceViewModel: PracticeViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val profile by tutorViewModel.profile.collectAsStateWithLifecycle()
    val sessions by tutorViewModel.sessions.collectAsStateWithLifecycle()
    val bookmarks by tutorViewModel.bookmarkedDoubts.collectAsStateWithLifecycle()
    val solvedCount by tutorViewModel.solvedDoubtsCount.collectAsStateWithLifecycle()
    val practiceAttempts by tutorViewModel.practiceAttempts.collectAsStateWithLifecycle()
    val currentMessages by tutorViewModel.currentMessages.collectAsStateWithLifecycle()
    val selectedSubject by tutorViewModel.selectedSubject.collectAsStateWithLifecycle()
    val selectedMode by tutorViewModel.selectedTutorMode.collectAsStateWithLifecycle()
    val draftInput by tutorViewModel.draftInput.collectAsStateWithLifecycle()
    val attachedBitmap by tutorViewModel.attachedBitmap.collectAsStateWithLifecycle()
    val tutorResponseState by tutorViewModel.responseState.collectAsStateWithLifecycle()

    val pyqSubject by pyqViewModel.selectedSubject.collectAsStateWithLifecycle()
    val pyqChapter by pyqViewModel.selectedChapter.collectAsStateWithLifecycle()
    val pyqAnalysisState by pyqViewModel.analysisState.collectAsStateWithLifecycle()

    val practiceSubject by practiceViewModel.selectedSubject.collectAsStateWithLifecycle()
    val practiceChapter by practiceViewModel.selectedChapterName.collectAsStateWithLifecycle()
    val practiceFormat by practiceViewModel.selectedFormat.collectAsStateWithLifecycle()
    val practiceUiState by practiceViewModel.uiState.collectAsStateWithLifecycle()

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showBookmarksDialog by remember { mutableStateOf(false) }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun launchTutorWithQuestion(prompt: String, subject: Subject) {
        tutorViewModel.startNewSession(subject)
        if (prompt.isNotBlank()) {
            tutorViewModel.prefillAndSend(prompt, subject)
        }
        navigateToTab(TenAceDestination.TUTOR.route)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TenAceDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        TenAceDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = TenAceDestination.HUB.route,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(TenAceDestination.HUB.route) {
                            HubScreen(
                                profile = profile,
                                solvedDoubtsCount = solvedCount,
                                bookmarkedCount = bookmarks.size,
                                practiceAttempts = practiceAttempts,
                                recentSessions = sessions,
                                onOpenSettings = { showSettingsDialog = true },
                                onOpenBookmarks = { showBookmarksDialog = true },
                                onAskQuickDoubt = { prompt, subject ->
                                    launchTutorWithQuestion(prompt, subject)
                                },
                                onResumeSession = { session ->
                                    tutorViewModel.openSession(session)
                                    navigateToTab(TenAceDestination.TUTOR.route)
                                },
                                onDeleteSession = { sessionId ->
                                    tutorViewModel.deleteSession(sessionId)
                                },
                                onOpenPatternChapter = { chapter ->
                                    pyqViewModel.selectSubject(chapter.subject)
                                    pyqViewModel.selectChapter(chapter)
                                    navigateToTab(TenAceDestination.PATTERNS.route)
                                },
                                onStartPractice = {
                                    navigateToTab(TenAceDestination.PRACTICE.route)
                                }
                            )
                        }

                        composable(TenAceDestination.TUTOR.route) {
                            TutorScreen(
                                board = profile.board,
                                selectedSubject = selectedSubject,
                                selectedMode = selectedMode,
                                draftInput = draftInput,
                                attachedBitmap = attachedBitmap,
                                messages = currentMessages,
                                sessions = sessions,
                                responseState = tutorResponseState,
                                onSelectSubject = tutorViewModel::selectSubject,
                                onSelectMode = tutorViewModel::selectTutorMode,
                                onDraftChange = tutorViewModel::updateDraftInput,
                                onAttachImageUri = tutorViewModel::attachImageFromUri,
                                onClearAttachedImage = tutorViewModel::clearAttachedImage,
                                onSendDoubt = tutorViewModel::sendDoubt,
                                onNewSession = { tutorViewModel.startNewSession() },
                                onOpenSession = tutorViewModel::openSession,
                                onToggleBookmark = tutorViewModel::toggleBookmark,
                                onOpenBookmarks = { showBookmarksDialog = true },
                                onClearError = tutorViewModel::clearError,
                                onRetryLast = tutorViewModel::retryLastFailed
                            )
                        }

                        composable(TenAceDestination.PATTERNS.route) {
                            PyqAnalyzerScreen(
                                board = profile.board,
                                selectedSubject = pyqSubject,
                                selectedChapter = pyqChapter,
                                analysisState = pyqAnalysisState,
                                onSelectSubject = pyqViewModel::selectSubject,
                                onSelectChapter = pyqViewModel::selectChapter,
                                onAnalyzePattern = { refresh ->
                                    pyqViewModel.analyzeSelectedChapter(profile.board, refresh)
                                },
                                onAskTutorSample = { sample, subject ->
                                    launchTutorWithQuestion(sample, subject)
                                },
                                onPracticeChapter = { subject, chapterName ->
                                    practiceViewModel.startPractice(
                                        board = profile.board,
                                        subject = subject,
                                        chapterName = chapterName
                                    )
                                    navigateToTab(TenAceDestination.PRACTICE.route)
                                }
                            )
                        }

                        composable(TenAceDestination.PRACTICE.route) {
                            PracticeScreen(
                                board = profile.board,
                                selectedSubject = practiceSubject,
                                selectedChapterName = practiceChapter,
                                selectedFormat = practiceFormat,
                                chapterOptions = practiceViewModel.availableChapterOptions(practiceSubject),
                                recentAttempts = practiceAttempts,
                                uiState = practiceUiState,
                                onSelectSubject = practiceViewModel::selectSubject,
                                onSelectChapter = practiceViewModel::selectChapterName,
                                onSelectFormat = practiceViewModel::selectFormat,
                                onStartPractice = {
                                    practiceViewModel.startPractice(board = profile.board)
                                },
                                onSelectOption = practiceViewModel::selectOption,
                                onNextQuestion = practiceViewModel::nextQuestion,
                                onPreviousQuestion = practiceViewModel::previousQuestion,
                                onResetToSetup = practiceViewModel::resetToSetup,
                                onAskTutorAboutQuestion = { prompt, subject ->
                                    launchTutorWithQuestion(prompt, subject)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettingsDialog) {
        BoardSettingsDialog(
            currentName = profile.studentName,
            currentBoard = profile.board,
            onDismiss = { showSettingsDialog = false },
            onSave = { name, board ->
                tutorViewModel.updateProfile(name, board)
                showSettingsDialog = false
            }
        )
    }

    if (showBookmarksDialog) {
        BookmarksDialog(
            bookmarks = bookmarks,
            onDismiss = { showBookmarksDialog = false },
            onToggleBookmark = tutorViewModel::toggleBookmark,
            onAskFollowUp = { item ->
                val subj = Subject.entries.firstOrNull { it.label == item.subject } ?: Subject.MATH
                showBookmarksDialog = false
                launchTutorWithQuestion(
                    "Follow-up on this saved explanation:\n${item.text.take(280)}...\nPlease give me a similar Class 10 PYQ to practice.",
                    subj
                )
            }
        )
    }
}
