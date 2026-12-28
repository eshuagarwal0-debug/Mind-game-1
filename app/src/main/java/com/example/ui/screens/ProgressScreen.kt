package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.engine.DailyWorkoutGenerator
import com.example.core.engine.GamificationEngine
import com.example.core.engine.Localization
import com.example.ui.MindVerseUiState
import com.example.ui.theme.EmeraldSuccess

@Composable
fun ProgressScreen(
    state: MindVerseUiState,
    onStartFirstGame: () -> Unit,
) {
    val lang = state.settings.language
    val strings = Localization.strings(lang)
    var period by remember { mutableStateOf("DAILY") } // DAILY, WEEKLY, MONTHLY
    val emptyPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_empty_progress) else null

    val chartPoints = remember(period, state.allScores, state.dailyTrend) {
        when (period) {
            "WEEKLY" -> (3 downTo 0).map { w ->
                val keys = (w * 7 until (w + 1) * 7).map { DailyWorkoutGenerator.dateKeyDaysAgo(it) }.toSet()
                val cnt = state.allScores.count { it.dateKey in keys }
                "W-${w + 1}" to cnt
            }
            "MONTHLY" -> (2 downTo 0).map { m ->
                val keys = (m * 30 until (m + 1) * 30).map { DailyWorkoutGenerator.dateKeyDaysAgo(it) }.toSet()
                val cnt = state.allScores.count { it.dateKey in keys }
                "M-${m + 1}" to cnt
            }
            else -> state.dailyTrend.map { it.dayLabel.take(2) to it.gamesPlayed }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("progress_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(strings.navProgress, style = MaterialTheme.typography.headlineLarge)
        }

        if (state.allScores.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_empty_progress,
                            contentDescription = "Empty progress illustration",
                            placeholder = emptyPreview,
                            error = emptyPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(18.dp)),
                        )
                        Text(strings.emptyProgressTitle, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                        Text(
                            strings.emptyProgressSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Button(onClick = onStartFirstGame, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                            Text(strings.startTraining)
                        }
                    }
                }
            }
        } else {
            // Summary Metrics
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryChip(Modifier.weight(1f), strings.gamesPlayed, state.allScores.size.toString(), MaterialTheme.colorScheme.primary)
                    SummaryChip(Modifier.weight(1f), strings.avgAccuracy, "${(state.overallAccuracy * 100).toInt()}%", EmeraldSuccess)
                    SummaryChip(Modifier.weight(1f), strings.activeDays, "${state.activeDaysCount}d", MaterialTheme.colorScheme.secondary)
                }
            }

            // Locally calculated Activity Trend Chart
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(strings.dailyActivity, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("DAILY" to strings.dailyTabLabel, "WEEKLY" to strings.weeklyTabLabel, "MONTHLY" to strings.monthlyTabLabel).forEach { (key, label) ->
                                    FilterChip(
                                        selected = period == key,
                                        onClick = { period = key },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }
                        }
                        val maxVal = (chartPoints.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                        val barColor = MaterialTheme.colorScheme.primary
                        val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                            val slotW = size.width / chartPoints.size.coerceAtLeast(1)
                            val barW = slotW * 0.52f
                            chartPoints.forEachIndexed { idx, (_, value) ->
                                val x = idx * slotW + (slotW - barW) / 2f
                                drawRoundRect(color = trackColor, topLeft = Offset(x, 0f), size = Size(barW, size.height), cornerRadius = CornerRadius(10f, 10f))
                                val h = (value.toFloat() / maxVal) * size.height
                                if (h > 0f) {
                                    drawRoundRect(color = barColor, topLeft = Offset(x, size.height - h), size = Size(barW, h), cornerRadius = CornerRadius(10f, 10f))
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            chartPoints.forEach { (lbl, cnt) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(cnt.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 10 Category Performance Indicators
        item {
            Text(strings.categoryPerformance, style = MaterialTheme.typography.titleLarge)
        }
        items(state.categoryStats) { stat ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(stat.category.accent))
                            Text(stat.category.title(lang), style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            text = if (stat.gamesPlayed == 0) "—" else "${(stat.avgAccuracy * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = stat.category.accent,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { stat.avgAccuracy },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                        color = stat.category.accent,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${strings.gamesPlayed}: ${stat.gamesPlayed}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${strings.personalBest}: ${stat.bestScore}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${stat.uniqueGamesPlayed}/10", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Achievements
        item {
            Text("${strings.achievements} (${state.unlockedAchievements.size}/${GamificationEngine.allAchievements.size})", style = MaterialTheme.typography.titleLarge)
        }
        items(GamificationEngine.allAchievements) { def ->
            val unlocked = def.id in state.unlockedAchievements
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (unlocked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (unlocked) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(def.title(lang), style = MaterialTheme.typography.titleSmall)
                        Text(def.description(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("+${def.xpBonus} XP", style = MaterialTheme.typography.labelSmall, color = if (unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Honest non-clinical disclaimer
        item {
            Text(
                text = strings.analyticsDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun SummaryChip(modifier: Modifier, label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
