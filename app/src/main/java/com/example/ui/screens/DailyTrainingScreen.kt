package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.engine.DailyWorkoutGenerator
import com.example.core.engine.Localization
import com.example.core.model.Difficulty
import com.example.core.model.GameCatalog
import com.example.ui.MindVerseUiState
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess

@Composable
fun DailyTrainingScreen(
    state: MindVerseUiState,
    onLaunchGame: (Int, Difficulty) -> Unit,
) {
    val lang = state.settings.language
    val strings = Localization.strings(lang)
    val items = state.workoutItems
    val doneCount = items.count { it.completed }
    val allDone = items.isNotEmpty() && doneCount == items.size
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_daily_workout) else null

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("daily_training_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(strings.todaysWorkout, style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = DailyWorkoutGenerator.todayDateKey(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Orbital artwork banner
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth().height(164.dp),
            ) {
                Box(Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_daily_workout,
                        contentDescription = "Daily workout orbital artwork",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.horizontalGradient(listOf(DeepNavy.copy(alpha = 0.94f), DeepNavy.copy(alpha = 0.5f), Color.Transparent))
                        )
                    )
                    Column(
                        Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${state.profile.currentStreak} ${strings.dayStreak}",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberStreak,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (allDone) strings.workoutComplete else "$doneCount / ${items.size.coerceAtLeast(6)} ${strings.completed}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF4F6FA),
                            )
                            Text(
                                text = "+150 ${strings.bonusXp}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess,
                            )
                            LinearProgressIndicator(
                                progress = { if (items.isEmpty()) 0f else doneCount.toFloat() / items.size },
                                modifier = Modifier.fillMaxWidth(0.65f).height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (allDone) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                                trackColor = Color.White.copy(alpha = 0.2f),
                            )
                        }
                    }
                }
            }
        }

        // Daily session game queue
        itemsIndexed(items) { idx, item ->
            val game = GameCatalog.getById(item.gameId)
            val accent = game.category.accent
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (item.completed) EmeraldSuccess.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchGame(game.id, item.recommendedDifficulty) }
                    .testTag("workout_item_$idx"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (item.completed) EmeraldSuccess.copy(alpha = 0.2f) else accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (item.completed) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = strings.completed, tint = EmeraldSuccess)
                        } else {
                            Text("${idx + 1}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = accent)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(game.title(lang), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${game.category.title(lang)} · ${item.recommendedDifficulty.label(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = accent,
                        )
                    }
                    Icon(
                        imageVector = if (item.completed) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                        contentDescription = strings.playNow,
                        tint = if (item.completed) EmeraldSuccess else accent,
                    )
                }
            }
        }
    }
}
