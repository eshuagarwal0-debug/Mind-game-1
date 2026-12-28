package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.engine.Localization
import com.example.core.model.Difficulty
import com.example.core.model.GameCatalog
import com.example.core.model.GameCategory
import com.example.ui.MindVerseUiState
import com.example.ui.theme.RoseError

@Composable
fun AllGamesScreen(
    state: MindVerseUiState,
    onLaunchGame: (Int, Difficulty) -> Unit,
    onToggleFavorite: (Int) -> Unit,
) {
    val lang = state.settings.language
    val strings = Localization.strings(lang)

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<GameCategory?>(null) }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, FAV, RECENT

    val filteredGames = remember(query, selectedCategory, filterMode, state.favorites, state.recentlyPlayedIds, lang) {
        val base = when (filterMode) {
            "FAV" -> GameCatalog.allGames.filter { it.id in state.favorites }
            "RECENT" -> state.recentlyPlayedIds.map { GameCatalog.getById(it) }
            else -> GameCatalog.allGames
        }
        base.filter { g ->
            val catOk = selectedCategory == null || g.category == selectedCategory
            val qOk = query.isBlank() ||
                g.titleEn.contains(query, ignoreCase = true) ||
                g.titleHi.contains(query, ignoreCase = true) ||
                g.category.titleEn.contains(query, ignoreCase = true) ||
                g.shortTagEn.contains(query, ignoreCase = true)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("all_games_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.navGames, style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "100 games · 10 categories · 4 difficulties",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchGames) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("search_games_input"),
            )
        }

        // Mode & Category Filters
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterMode == "ALL" && selectedCategory == null,
                        onClick = { filterMode = "ALL"; selectedCategory = null },
                        label = { Text("${strings.allCategories} (100)") },
                    )
                }
                item {
                    FilterChip(
                        selected = filterMode == "FAV",
                        onClick = { filterMode = if (filterMode == "FAV") "ALL" else "FAV"; selectedCategory = null },
                        label = { Text("${strings.favorites} (${state.favorites.size})") },
                    )
                }
                item {
                    FilterChip(
                        selected = filterMode == "RECENT",
                        onClick = { filterMode = if (filterMode == "RECENT") "ALL" else "RECENT"; selectedCategory = null },
                        label = { Text(strings.recentlyPlayed) },
                    )
                }
                items(GameCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            filterMode = "ALL"
                            selectedCategory = if (selectedCategory == cat) null else cat
                        },
                        label = { Text(cat.title(lang)) },
                    )
                }
            }
        }

        if (filteredGames.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(strings.noGamesFound, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(filteredGames, key = { it.id }) { game ->
                val best = state.bests[game.id]
                val isFav = game.id in state.favorites
                val suggested = Difficulty.fromLevel(best?.currentDifficultyLevel ?: 1)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLaunchGame(game.id, suggested) }
                        .testTag("game_card_${game.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(game.category.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = game.id.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleMedium,
                                color = game.category.accent,
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = game.title(lang),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${game.category.title(lang)} · ${game.shortTag(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = game.category.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (best != null) {
                                Text(
                                    text = "${strings.personalBest}: ${best.bestScore} · ${(best.bestAccuracy * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = { onToggleFavorite(game.id) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = strings.favorites,
                                tint = if (isFav) RoseError else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = strings.playNow,
                            tint = game.category.accent,
                        )
                    }
                }
            }
        }
    }
}
