package com.example.games.engine

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.OfflineAudioEngine
import com.example.core.data.db.GameBestEntity
import com.example.core.data.db.GameScoreEntity
import com.example.core.engine.GamificationEngine
import com.example.core.engine.Localization
import com.example.core.model.AppLanguage
import com.example.core.model.Difficulty
import com.example.core.model.GameDefinition
import com.example.core.model.GameSessionResult
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameHostScreen(
    game: GameDefinition,
    initialDifficulty: Difficulty,
    language: AppLanguage,
    audio: OfflineAudioEngine,
    best: GameBestEntity?,
    recentHistory: List<GameScoreEntity>,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onRecordResult: suspend (GameSessionResult) -> GameSessionResult,
    onExit: () -> Unit,
    onNextGame: () -> Unit,
    content: @Composable (runtime: GameRuntime, sessionSeed: Int) -> Unit,
) {
    val strings = Localization.strings(language)
    val scope = rememberCoroutineScope()

    var phase by remember { mutableStateOf(GamePhase.BRIEFING) }
    var difficulty by remember(game.id) { mutableStateOf(initialDifficulty) }
    var sessionSeed by remember { mutableIntStateOf(1) }
    var hudScore by remember { mutableIntStateOf(0) }
    var hudRound by remember { mutableStateOf("") }
    var hudProgress by remember { mutableFloatStateOf(0f) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var lastResult by remember { mutableStateOf<GameSessionResult?>(null) }
    var showInfoDialog by remember { mutableStateOf(false) }

    // Live timer ticks only while actively playing
    LaunchedEffect(phase, sessionSeed) {
        if (phase == GamePhase.PLAYING) {
            var lastTick = System.currentTimeMillis()
            while (phase == GamePhase.PLAYING) {
                delay(200)
                val now = System.currentTimeMillis()
                elapsedMs += (now - lastTick).coerceAtLeast(0L)
                lastTick = now
            }
        }
    }

    BackHandler {
        when (phase) {
            GamePhase.PLAYING -> phase = GamePhase.PAUSED
            GamePhase.PAUSED -> phase = GamePhase.PLAYING
            GamePhase.BRIEFING, GamePhase.RESULTS -> onExit()
        }
    }

    fun startSession(newDifficulty: Difficulty = difficulty) {
        audio.playTap()
        difficulty = newDifficulty
        hudScore = 0
        hudRound = ""
        hudProgress = 0f
        elapsedMs = 0L
        lastResult = null
        sessionSeed++
        phase = GamePhase.PLAYING
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        when (phase) {
                            GamePhase.PLAYING -> phase = GamePhase.PAUSED
                            else -> onExit()
                        }
                    },
                    modifier = Modifier.testTag("game_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.exit,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${game.category.title(language)} · ${difficulty.label(language)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = game.category.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = { showInfoDialog = true },
                    modifier = Modifier.testTag("game_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = strings.instructions,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = {
                        audio.playTap()
                        onToggleFavorite()
                    },
                    modifier = Modifier.testTag("game_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.favorites,
                        tint = if (isFavorite) RoseError else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (phase == GamePhase.PLAYING || phase == GamePhase.PAUSED) {
                    IconButton(
                        onClick = {
                            audio.playTap()
                            phase = if (phase == GamePhase.PLAYING) GamePhase.PAUSED else GamePhase.PLAYING
                        },
                        modifier = Modifier.testTag("game_pause_button")
                    ) {
                        Icon(
                            imageVector = if (phase == GamePhase.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = strings.pause,
                            tint = MaterialTheme.colorScheme.primary,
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
            AnimatedContent(
                targetState = phase == GamePhase.BRIEFING || phase == GamePhase.RESULTS,
                transitionSpec = { fadeIn(spring()) togetherWith fadeOut(spring()) },
                label = "game_phase_transition"
            ) { showOverlayScreen ->
                if (showOverlayScreen) {
                    if (phase == GamePhase.BRIEFING) {
                        BriefingContent(
                            game = game,
                            language = language,
                            selectedDifficulty = difficulty,
                            best = best,
                            recentHistory = recentHistory,
                            onSelectDifficulty = {
                                audio.playTap()
                                difficulty = it
                            },
                            onStart = { startSession(difficulty) },
                        )
                    } else {
                        lastResult?.let { res ->
                            ResultsContent(
                                game = game,
                                result = res,
                                language = language,
                                previousBest = best?.bestScore ?: res.score,
                                onReplay = { startSession(res.difficulty) },
                                onPlaySuggested = { startSession(res.recommendedNextDifficulty) },
                                onNextGame = onNextGame,
                                onDone = onExit,
                            )
                        }
                    }
                } else {
                    // Active play canvas + HUD
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Compact Live HUD
                        HudBar(
                            score = hudScore,
                            roundText = hudRound,
                            elapsedMs = elapsedMs,
                            progress = hudProgress,
                            accent = game.category.accent,
                            scoreLabel = strings.score,
                        )
                        val runtime = remember(sessionSeed, difficulty, phase == GamePhase.PAUSED, language) {
                            GameRuntime(
                                game = game,
                                difficulty = difficulty,
                                language = language,
                                audio = audio,
                                isPaused = phase == GamePhase.PAUSED,
                                elapsedMsProvider = { elapsedMs },
                                onScoreUpdate = { s, r, p ->
                                    hudScore = s
                                    hudRound = r
                                    hudProgress = p
                                },
                                onFinishCallback = { rawResult ->
                                    scope.launch {
                                        val saved = onRecordResult(rawResult)
                                        if (saved.unlockedAchievementIds.isNotEmpty() || saved.isNewBest) {
                                            audio.playAchievement()
                                        } else if (saved.completed) {
                                            audio.playCorrect()
                                        } else {
                                            audio.playGameOver()
                                        }
                                        lastResult = saved
                                        phase = GamePhase.RESULTS
                                    }
                                }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .align(Alignment.CenterHorizontally)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            key(sessionSeed, game.id) {
                                content(runtime, sessionSeed)
                            }
                        }
                    }
                }
            }

            // Pause Overlay
            if (phase == GamePhase.PAUSED) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.88f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 360.dp)
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PauseCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(strings.pause, style = MaterialTheme.typography.headlineMedium)
                            Text(
                                text = game.title(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    audio.playTap()
                                    phase = GamePhase.PLAYING
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("pause_resume_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.resume)
                            }
                            OutlinedButton(
                                onClick = { startSession(difficulty) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pause_restart_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.restart)
                            }
                            TextButton(
                                onClick = onExit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pause_exit_button"),
                            ) {
                                Text(strings.exit, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text(game.title(language)) },
            text = { Text(game.instructions(language)) },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) { Text(strings.done) }
            }
        )
    }
}

@Composable
private fun HudBar(
    score: Int,
    roundText: String,
    elapsedMs: Long,
    progress: Float,
    accent: Color,
    scoreLabel: String,
) {
    val secs = elapsedMs / 1000L
    val timeStr = String.format("%02d:%02d", secs / 60, secs % 60)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = scoreLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = score.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                }
            }

            if (roundText.isNotBlank()) {
                Text(
                    text = roundText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        if (progress > 0f) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )
        }
    }
}

@Composable
private fun BriefingContent(
    game: GameDefinition,
    language: AppLanguage,
    selectedDifficulty: Difficulty,
    best: GameBestEntity?,
    recentHistory: List<GameScoreEntity>,
    onSelectDifficulty: (Difficulty) -> Unit,
    onStart: () -> Unit,
) {
    val strings = Localization.strings(language)
    val accent = game.category.accent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Hero Game Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent)
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.5.dp, accent.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = game.id.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.headlineMedium,
                        color = accent,
                    )
                }
                Text(
                    text = game.title(language),
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = accent.copy(alpha = 0.15f),
                ) {
                    Text(
                        text = "${game.category.title(language)} · ${game.shortTag(language)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
                Text(
                    text = game.instructions(language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Difficulty Selector (4 levels)
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.difficulty,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Difficulty.entries.forEach { diff ->
                    val selected = diff == selectedDifficulty
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (selected) accent else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { onSelectDifficulty(diff) }
                            .testTag("diff_${diff.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = diff.label(language),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${diff.xpMultiplier}x XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Personal Best & Local History Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatMini(strings.personalBest, best?.bestScore?.toString() ?: "—", accent)
                StatMini(strings.accuracy, best?.let { "${(it.bestAccuracy * 100).toInt()}%" } ?: "—", EmeraldSuccess)
                StatMini(strings.gamesPlayed, best?.playCount?.toString() ?: "0", MaterialTheme.colorScheme.secondary)
            }
        }

        if (recentHistory.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = strings.recentlyPlayed,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                recentHistory.take(4).forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${Difficulty.fromLevel(entry.difficultyLevel).label(language)} · ${(entry.accuracy * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${entry.score} pts (+${entry.xpEarned} XP)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(56.dp)
                .testTag("start_game_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(strings.playNow, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ResultsContent(
    game: GameDefinition,
    result: GameSessionResult,
    language: AppLanguage,
    previousBest: Int,
    onReplay: () -> Unit,
    onPlaySuggested: () -> Unit,
    onNextGame: () -> Unit,
    onDone: () -> Unit,
) {
    val strings = Localization.strings(language)
    val accent = game.category.accent
    val diffHint = when {
        result.recommendedNextDifficulty.level > result.difficulty.level -> strings.adaptiveUp
        result.recommendedNextDifficulty.level < result.difficulty.level -> strings.adaptiveDown
        else -> strings.adaptiveStay
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, if (result.isNewBest) EmeraldSuccess.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (result.isNewBest) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSuccess.copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = "★ ${strings.newBest}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSuccess,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        )
                    }
                }
                Text(
                    text = result.score.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = accent,
                )
                Text(
                    text = "${game.title(language)} · ${result.difficulty.label(language)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatMini(strings.accuracy, "${(result.accuracy * 100).toInt()}%", EmeraldSuccess)
                    StatMini(strings.timeAvg, "${result.avgResponseMs}ms", MaterialTheme.colorScheme.primary)
                    StatMini(strings.xpEarned, "+${result.xpEarned}", MaterialTheme.colorScheme.secondary)
                }
                Text(
                    text = "${strings.personalBest}: ${maxOf(previousBest, result.score)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Adaptive difficulty note
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp),
        ) {
            Row(
                modifier = Modifier
                    .clickable { onPlaySuggested() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Filled.AutoGraph, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(diffHint, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = result.recommendedNextDifficulty.label(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Newly unlocked achievements
        if (result.unlockedAchievementIds.isNotEmpty()) {
            result.unlockedAchievementIds.forEach { achId ->
                val def = GamificationEngine.allAchievements.firstOrNull { it.id == achId }
                if (def != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(def.title(language), style = MaterialTheme.typography.titleSmall)
                                Text(def.description(language), style = MaterialTheme.typography.bodySmall)
                            }
                            Text("+${def.xpBonus} XP", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Action buttons
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onNextGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("results_next_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(strings.nextGame)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.SkipNext, contentDescription = null)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onReplay,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("results_replay_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.replay)
                }
                OutlinedButton(
                    onClick = onDone,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("results_done_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(strings.backToGames)
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
