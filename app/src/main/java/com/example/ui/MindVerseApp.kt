package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.engine.Localization
import com.example.core.model.Difficulty
import com.example.core.model.GameCatalog
import com.example.games.engine.GameHostScreen
import com.example.games.engine.GameRouter
import com.example.ui.screens.*

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    HOME(Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    GAMES(Icons.Filled.GridView, Icons.Outlined.GridView, "tab_games"),
    DAILY(Icons.Filled.CalendarToday, Icons.Outlined.CalendarToday, "tab_daily"),
    PROGRESS(Icons.Filled.Insights, Icons.Outlined.Insights, "tab_progress"),
    SETTINGS(Icons.Filled.Settings, Icons.Outlined.Settings, "tab_settings"),
}

@Composable
fun MindVerseApp(viewModel: MindVerseViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()
    val strings = Localization.strings(state.settings.language)
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var activeGameLaunch by remember { mutableStateOf<Pair<Int, Difficulty>?>(null) }

    LaunchedEffect(statusMsg) {
        statusMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    // Active Game Session overlay
    val launch = activeGameLaunch
    if (launch != null) {
        val (gameId, initDiff) = launch
        val game = remember(gameId) { GameCatalog.getById(gameId) }
        val history by viewModel.observeGameHistory(gameId).collectAsStateWithLifecycle(initialValue = emptyList())
        GameHostScreen(
            game = game,
            initialDifficulty = initDiff,
            language = state.settings.language,
            audio = viewModel.audio,
            best = state.bests[gameId],
            recentHistory = history,
            isFavorite = gameId in state.favorites,
            onToggleFavorite = { viewModel.toggleFavorite(gameId) },
            onRecordResult = { viewModel.recordSession(it) },
            onExit = { activeGameLaunch = null },
            onNextGame = {
                val nextId = if (gameId >= GameCatalog.allGames.size) 1 else gameId + 1
                val nextDiff = Difficulty.fromLevel(state.bests[nextId]?.currentDifficultyLevel ?: 1)
                activeGameLaunch = nextId to nextDiff
            },
        ) { runtime, seed ->
            GameRouter(runtime, seed)
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val label = when (tab) {
                                MainTab.HOME -> strings.navHome
                                MainTab.GAMES -> strings.navGames
                                MainTab.DAILY -> strings.navDaily
                                MainTab.PROGRESS -> strings.navProgress
                                MainTab.SETTINGS -> strings.navSettings
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    viewModel.audio.playTap()
                                    activeTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val label = when (tab) {
                                MainTab.HOME -> strings.navHome
                                MainTab.GAMES -> strings.navGames
                                MainTab.DAILY -> strings.navDaily
                                MainTab.PROGRESS -> strings.navProgress
                                MainTab.SETTINGS -> strings.navSettings
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    viewModel.audio.playTap()
                                    activeTab = tab
                                },
                                icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (activeTab) {
                        MainTab.HOME -> HomeScreen(
                            state = state,
                            onLaunchGame = { id, diff -> activeGameLaunch = id to diff },
                            onOpenDaily = { activeTab = MainTab.DAILY },
                            onOpenAllGames = { activeTab = MainTab.GAMES },
                            onOpenProgress = { activeTab = MainTab.PROGRESS },
                        )
                        MainTab.GAMES -> AllGamesScreen(
                            state = state,
                            onLaunchGame = { id, diff -> activeGameLaunch = id to diff },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                        )
                        MainTab.DAILY -> DailyTrainingScreen(
                            state = state,
                            onLaunchGame = { id, diff -> activeGameLaunch = id to diff },
                        )
                        MainTab.PROGRESS -> ProgressScreen(
                            state = state,
                            onStartFirstGame = {
                                val first = state.workoutItems.firstOrNull()?.gameId ?: 1
                                activeGameLaunch = first to Difficulty.EASY
                            },
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            state = state,
                            onUpdateProfile = { name, av -> viewModel.updateProfile(name, av) },
                            onThemeChange = { viewModel.setThemeMode(it) },
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onSoundChange = { viewModel.setSoundEnabled(it) },
                            onMusicChange = { viewModel.setMusicEnabled(it) },
                            onHapticsChange = { viewModel.setHapticsEnabled(it) },
                            onExportJson = { viewModel.exportBackupJson() },
                            onImportJson = { j, ok, err -> viewModel.importBackupJson(j, ok, err) },
                            onMessage = { viewModel.postMessage(it) },
                            onResetAll = { viewModel.resetAllData() },
                        )
                    }
                }
            }
        }
    }
}
