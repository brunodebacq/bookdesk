package com.bookdesk.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.ui.BookDeskViewModel
import com.bookdesk.app.ui.dashboard.DashboardScreen
import com.bookdesk.app.ui.dashboard.DashboardUiState
import com.bookdesk.app.ui.detail.BookDetailScreen
import com.bookdesk.app.ui.detail.BookDetailUiState
import com.bookdesk.app.ui.library.AddBookSheetMode
import com.bookdesk.app.ui.library.LibraryScreen
import com.bookdesk.app.ui.queue.QueueUiState
import com.bookdesk.app.ui.queue.ReviewQueueScreen
import com.bookdesk.app.ui.scanner.IsbnCameraScannerOverlay
import com.bookdesk.app.ui.settings.SettingsAndPlatformScreen
import com.bookdesk.app.ui.stats.StatisticsScreen

enum class TopLevelTab(
    val route: String,
    val labelNl: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Filled.Home, Icons.Outlined.Home),
    LIBRARY("library", "Bibliotheek", Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks),
    QUEUE("queue", "Wachtrij", Icons.Filled.RateReview, Icons.Outlined.RateReview),
    STATS("stats", "Statistieken", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    SETTINGS("settings", "Beheer", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun BookDeskAppShell(
    viewModel: BookDeskViewModel
) {
    val navController = rememberNavController()
    val appState by viewModel.appState.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val useDynamicColor by viewModel.useDynamicColor.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showIsbnScanner by remember { mutableStateOf(false) }
    var pendingLibraryAddMode by remember { mutableStateOf<AddBookSheetMode?>(null) }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = TopLevelTab.entries.any { it.route == currentRoute }
    val queueBadgeTotal = appState.reviewQueueBooks.size + appState.betaFeedbackBooks.size

    fun navigateToTab(tab: TopLevelTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    TopLevelTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab) },
                            icon = {
                                if (tab == TopLevelTab.QUEUE && queueBadgeTotal > 0) {
                                    BadgedBox(
                                        badge = { Badge { Text("$queueBadgeTotal") } }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelNl
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelNl
                                    )
                                }
                            },
                            label = { Text(tab.labelNl) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelTab.DASHBOARD.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TopLevelTab.DASHBOARD.route) {
                DashboardScreen(
                    state = DashboardUiState(
                        primaryBook = appState.primaryBook,
                        secondaryReadingBooks = appState.secondaryReadingBooks,
                        libraryPrimaryCandidates = appState.primaryCandidatesFromLibrary,
                        reviewQueueCount = appState.reviewQueueBooks.size,
                        betaFeedbackQueueCount = appState.betaFeedbackBooks.size,
                        latestInstagramSnapshot = appState.instagramSnapshots.lastOrNull(),
                        instagram30dGrowth = appState.instagram30dGrowth
                    ),
                    onOpenBookDetail = { bookId -> navController.navigate("book/$bookId") },
                    onUpdateProgress = viewModel::updateReadingProgress,
                    onSaveQuickNote = viewModel::saveQuickNote,
                    onMoveToQueue = viewModel::moveToReviewOrFeedbackQueue,
                    onPromoteSecondaryToPrimary = viewModel::promoteToPrimary,
                    onOpenLibrary = { navigateToTab(TopLevelTab.LIBRARY) },
                    onOpenReviewQueue = { navigateToTab(TopLevelTab.QUEUE) },
                    onOpenInstagramStats = { navigateToTab(TopLevelTab.STATS) },
                    onAddViaIsbnScanner = { showIsbnScanner = true },
                    onAddViaDatabaseSearch = {
                        pendingLibraryAddMode = AddBookSheetMode.DATABASE_SEARCH
                        navigateToTab(TopLevelTab.LIBRARY)
                    },
                    onAddManually = {
                        pendingLibraryAddMode = AddBookSheetMode.MANUAL
                        navigateToTab(TopLevelTab.LIBRARY)
                    }
                )
            }

            composable(TopLevelTab.LIBRARY.route) {
                LibraryScreen(
                    books = appState.books,
                    searchResults = searchResults,
                    initialAddMode = pendingLibraryAddMode,
                    onClearInitialAddMode = { pendingLibraryAddMode = null },
                    onOpenBookDetail = { bookId -> navController.navigate("book/$bookId") },
                    onSearchOpenDatabase = viewModel::searchOpenBookDatabase,
                    onAddBook = viewModel::updateBook,
                    onOpenIsbnScanner = { showIsbnScanner = true },
                    onMoveWishlistToReceived = { book ->
                        viewModel.changeBookStatus(book, WorkflowStatus.RECEIVED_TBR)
                    },
                    onPromoteToPrimary = viewModel::promoteToPrimary,
                    onSyncMicrosoftTodo = viewModel::syncMicrosoftTodo
                )
            }

            composable(TopLevelTab.QUEUE.route) {
                ReviewQueueScreen(
                    state = QueueUiState(
                        reviewQueueBooks = appState.reviewQueueBooks,
                        betaFeedbackBooks = appState.betaFeedbackBooks,
                        activePlatforms = appState.activePlatforms,
                        statusesByBookId = appState.reviewStatuses.groupBy { it.bookId },
                        recentInstagramPosts = appState.recentInstagramPosts
                    ),
                    onOpenBookDetail = { bookId -> navController.navigate("book/$bookId") },
                    onTogglePlatform = viewModel::togglePlatform,
                    onLinkInstagramPost = viewModel::linkInstagramPost,
                    onMarkBookPublished = { book ->
                        viewModel.changeBookStatus(book, WorkflowStatus.PUBLISHED)
                    },
                    onMarkBetaFeedbackSent = { betaBook ->
                        viewModel.changeBookStatus(betaBook, WorkflowStatus.COMPLETED_INTERNAL)
                    }
                )
            }

            composable(TopLevelTab.STATS.route) {
                StatisticsScreen(
                    books = appState.books,
                    reviewStatuses = appState.reviewStatuses,
                    instagramSnapshots = appState.instagramSnapshots,
                    onRefreshInstagram = viewModel::refreshInstagram
                )
            }

            composable(TopLevelTab.SETTINGS.route) {
                SettingsAndPlatformScreen(
                    platforms = appState.platforms,
                    bookCount = appState.books.size,
                    useDynamicColor = useDynamicColor,
                    onToggleDynamicColor = viewModel::setDynamicColor,
                    onSavePlatform = viewModel::savePlatform,
                    onArchiveOrDeletePlatform = viewModel::archiveOrDeletePlatform,
                    onRestorePlatform = viewModel::restorePlatform,
                    onSyncMicrosoftTodo = viewModel::syncMicrosoftTodo,
                    onSyncInstagram = viewModel::refreshInstagram,
                    onRequestExportJson = viewModel::exportBackupJson,
                    onRequestExportCsv = viewModel::exportBooksCsv,
                    onImportJson = viewModel::importBackupJson,
                    onClearSampleData = viewModel::clearSampleAndAllBooks,
                    onRestoreSampleData = viewModel::restoreSampleData,
                    onNotify = viewModel::showMessage
                )
            }

            composable(
                route = "book/{bookId}",
                arguments = listOf(navArgument("bookId") { type = NavType.StringType })
            ) { entry ->
                val bookId = entry.arguments?.getString("bookId").orEmpty()
                val targetBook = appState.books.firstOrNull { it.id == bookId }
                if (targetBook != null) {
                    BookDetailScreen(
                        state = BookDetailUiState(
                            book = targetBook,
                            activePlatforms = appState.activePlatforms,
                            platformStatuses = appState.reviewStatuses.filter { it.bookId == targetBook.id },
                            betaFeedbackItems = appState.allFeedback.filter { it.bookId == targetBook.id },
                            recentInstagramPosts = appState.recentInstagramPosts
                        ),
                        onNavigateBack = { navController.popBackStack() },
                        onUpdateBook = viewModel::updateBook,
                        onPromoteToPrimary = { viewModel.promoteToPrimary(targetBook) },
                        onUpdateProgress = { newPage ->
                            viewModel.updateReadingProgress(targetBook, newPage)
                        },
                        onChangeWorkflowStatus = { nextStatus ->
                            viewModel.changeBookStatus(targetBook, nextStatus)
                        },
                        onTogglePlatform = { platform, existing ->
                            viewModel.togglePlatform(targetBook, platform, existing)
                        },
                        onLinkInstagramPost = { post ->
                            viewModel.linkInstagramPost(targetBook, post)
                        },
                        onAddBetaFeedback = { cat, loc, comment ->
                            viewModel.addBetaFeedback(targetBook.id, cat, loc, comment)
                        },
                        onToggleFeedbackResolved = viewModel::toggleFeedbackResolved
                    )
                }
            }
        }
    }

    if (showIsbnScanner) {
        IsbnCameraScannerOverlay(
            onIsbnDetected = { isbn ->
                showIsbnScanner = false
                viewModel.onIsbnScanned(isbn)
            },
            onDismiss = { showIsbnScanner = false }
        )
    }
}
