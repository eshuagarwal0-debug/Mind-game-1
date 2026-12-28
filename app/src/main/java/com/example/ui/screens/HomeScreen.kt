package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.engine.DailyWorkoutGenerator
import com.example.core.engine.Localization
import com.example.core.model.Difficulty
import com.example.core.model.GameCatalog
import com.example.core.model.GameDefinition
import com.example.ui.MindVerseUiState
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess

@Composable
fun HomeScreen(
    state: MindVerseUiState,
    onLaunchGame: (Int, Difficulty) -> Unit,
    onOpenDaily: () -> Unit,
    onOpenAllGames: () -> Unit,
    onOpenProgress: () -> Unit,
) {
    val lang = state.settings.language
    val strings = Localization.strings(lang)
    val isNewUser = state.allScores.isEmpty()
    val avatar = GameCatalog.avatars.getOrElse(state.profile.avatarId) { GameCatalog.avatars.first() }
    val workoutDone = state.workoutItems.count { it.completed }
    val workoutTotal = state.workoutItems.size.coerceAtLeast(1)
    val dailyChallenge = GameCatalog.getById(state.dailyChallengeGameId)
    val weeklyGoal = DailyWorkoutGenerator.weeklyChallengeGoal()

    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_home_hero) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header + Offline Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(avatar.symbol, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Column {
                        Text(
                            text = if (isNewUser) strings.welcomeNew else "${strings.welcomeBack},",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = state.profile.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EmeraldSuccess.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Filled.OfflineBolt, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(13.dp))
                        Text(strings.offlineBadge, style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                }
            }
        }

        // Hero Banner Card with generated artwork
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clickable {
                        if (isNewUser) {
                            val first = state.workoutItems.firstOrNull()
                            onLaunchGame(first?.gameId ?: 1, Difficulty.EASY)
                        } else {
                            onOpenDaily()
                        }
                    }
                    .testTag("home_hero_card"),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_home_hero,
                        contentDescription = "MindVerse neural hero artwork",
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(DeepNavy.copy(alpha = 0.94f), DeepNavy.copy(alpha = 0.55f), Color.Transparent)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isNewUser) "100 UNIQUE GAMES" else strings.todaysWorkout.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = if (isNewUser) "Train smarter,\n100% offline." else "$workoutDone / $workoutTotal ${strings.completed}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF4F6FA),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!isNewUser) {
                                LinearProgressIndicator(
                                    progress = { workoutDone.toFloat() / workoutTotal },
                                    modifier = Modifier
                                        .fillMaxWidth(0.62f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = Color.White.copy(alpha = 0.2f),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                ) {
                                    Text(
                                        text = if (isNewUser) strings.startTraining else strings.playNow,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepNavy,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Real XP, Level & Streak Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    modifier = Modifier.weight(1f),
                    label = "${strings.level} ${state.level}",
                    value = "${state.profile.totalXp} XP",
                    accent = MaterialTheme.colorScheme.primary,
                    progress = state.levelProgress,
                )
                MetricTile(
                    modifier = Modifier.weight(1f),
                    label = strings.dayStreak,
                    value = "${state.profile.currentStreak}d",
                    accent = AmberStreak,
                    sub = "${strings.bestStreak}: ${state.profile.longestStreak}d",
                )
                MetricTile(
                    modifier = Modifier.weight(1f),
                    label = strings.gamesPlayed,
                    value = "${state.allScores.size}",
                    accent = MaterialTheme.colorScheme.secondary,
                    sub = if (state.allScores.isEmpty()) "New" else "${(state.overallAccuracy * 100).toInt()}%",
                )
            }
        }

        // Daily & Weekly Challenge Pair
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, dailyChallenge.category.accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val diff = Difficulty.fromLevel(state.bests[dailyChallenge.id]?.currentDifficultyLevel ?: 1)
                            onLaunchGame(dailyChallenge.id, diff)
                        }
                        .testTag("daily_challenge_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = dailyChallenge.category.accent, modifier = Modifier.size(16.dp))
                            Text(strings.dailyChallenge, style = MaterialTheme.typography.labelSmall, color = dailyChallenge.category.accent)
                        }
                        Text(
                            text = dailyChallenge.title(lang),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = dailyChallenge.category.title(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenProgress() },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.TrackChanges, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Text(strings.weeklyChallenge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(
                            text = "${state.weeklyPlays.coerceAtMost(weeklyGoal)} / $weeklyGoal",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        LinearProgressIndicator(
                            progress = { (state.weeklyPlays.toFloat() / weeklyGoal).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    }
                }
            }
        }

        // Continue Playing (real recent games only)
        if (state.recentlyPlayedIds.isNotEmpty()) {
            item {
                SectionHeader(strings.continuePlaying, actionLabel = strings.allCategories, onAction = onOpenAllGames)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.recentlyPlayedIds.take(6)) { id ->
                        val game = GameCatalog.getById(id)
                        val best = state.bests[id]
                        CompactGameCard(
                            game = game,
                            lang = lang,
                            meta = best?.let { "Best ${it.bestScore}" } ?: game.shortTag(lang),
                            onClick = { onLaunchGame(game.id, Difficulty.fromLevel(best?.currentDifficultyLevel ?: 1)) },
                        )
                    }
                }
            }
        }

        // Recommended Today's Workout Games
        item {
            SectionHeader(strings.recommendedForYou, actionLabel = strings.allCategories, onAction = onOpenAllGames)
            Spacer(Modifier.height(8.dp))
            val recList = if (state.workoutItems.isNotEmpty()) {
                state.workoutItems.map { GameCatalog.getById(it.gameId) to it.recommendedDifficulty }
            } else {
                listOf(1, 11, 22, 31, 41, 77).map { GameCatalog.getById(it) to Difficulty.EASY }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(recList) { (game, diff) ->
                    CompactGameCard(
                        game = game,
                        lang = lang,
                        meta = diff.label(lang),
                        onClick = { onLaunchGame(game.id, diff) },
                    )
                }
            }
        }

        // Real Performance Summary Snapshot
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenProgress() },
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.performanceSummary, style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isNewUser) {
                        Text(
                            text = strings.emptyProgressSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            SnapshotStat(strings.avgAccuracy, "${(state.overallAccuracy * 100).toInt()}%", EmeraldSuccess)
                            SnapshotStat(strings.avgResponse, if (state.overallAvgPaceMs > 0) "${state.overallAvgPaceMs}ms" else "—", MaterialTheme.colorScheme.primary)
                            SnapshotStat(strings.masteredGames, "${state.bests.size}/100", MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    accent: Color,
    progress: Float? = null,
    sub: String? = null,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = accent, maxLines = 1)
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                    color = accent,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                )
            } else if (sub != null) {
                Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun CompactGameCard(
    game: GameDefinition,
    lang: com.example.core.model.AppLanguage,
    meta: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, game.category.accent.copy(alpha = 0.28f)),
        modifier = Modifier
            .width(156.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(game.category.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(game.id.toString().padStart(2, '0'), style = MaterialTheme.typography.labelMedium, color = game.category.accent)
            }
            Text(
                text = game.title(lang),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = game.category.accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SnapshotStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
