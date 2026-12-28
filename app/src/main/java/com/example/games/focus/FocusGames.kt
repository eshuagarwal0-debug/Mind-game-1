package com.example.games.focus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.Difficulty
import com.example.games.engine.GameFinishPayload
import com.example.games.engine.GamePromptCard
import com.example.games.engine.GameRuntime
import com.example.games.engine.OptionButtonGrid
import com.example.games.engine.StatusPill
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun FocusGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        21 -> TargetFinderGame(runtime, seed)
        22 -> StroopChallengeGame(runtime, seed)
        23 -> SelectiveAttentionGame(runtime, seed)
        24 -> DistractionFilterGame(runtime, seed)
        25 -> VisualSearchGame(runtime, seed)
        26 -> NumberHuntGame(runtime, seed)
        27 -> LetterHuntGame(runtime, seed)
        28 -> ColorFocusGame(runtime, seed)
        29 -> SustainedFocusGame(runtime, seed)
        30 -> AttentionSwitchGame(runtime, seed)
        else -> TargetFinderGame(runtime, seed)
    }
}

// 21. TARGET FINDER — Spot all target symbols in a dense grid
@Composable
private fun TargetFinderGame(runtime: GameRuntime, seed: Int) {
    val size = if (runtime.difficulty.level <= 2) 4 else 5
    val symbols = listOf("◈", "⬡", "△", "●", "◆", "★", "✦")
    val targetSym = remember(seed) { symbols[seed % symbols.size] }
    val grid = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 23 + runtime.difficulty.level)
        val targets = (3 + runtime.difficulty.level).coerceAtMost(7)
        val list = MutableList(size * size) { symbols.filter { it != targetSym }.random(rng) }
        (0 until size * size).shuffled(rng).take(targets).forEach { list[it] = targetSym }
        list
    }
    val targetIndices = remember(grid) { grid.mapIndexedNotNull { i, s -> if (s == targetSym) i else null }.toSet() }
    var found by remember(seed) { mutableStateOf(setOf<Int>()) }
    var mistakes by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(found.size, mistakes) {
        runtime.updateHud((found.size * 35 - mistakes * 10).coerceAtLeast(0), "${found.size}/${targetIndices.size}", found.size.toFloat() / targetIndices.size)
        if (found == targetIndices) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload((found.size * 45 - mistakes * 10).coerceAtLeast(40), (targetIndices.size - mistakes).coerceAtLeast(1), targetIndices.size))
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GamePromptCard(title = runtime.t("Tap every  $targetSym", "सभी  $targetSym  टैप करें"), subtitle = "${found.size} / ${targetIndices.size}", accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until size) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val isFound = idx in found
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isFound) EmeraldSuccess.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (isFound) EmeraldSuccess else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable(enabled = !isFound && !runtime.isPaused) {
                                if (idx in targetIndices) { runtime.playTap(); found = found + idx }
                                else { runtime.playIncorrect(); mistakes++ }
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(grid[idx], fontSize = 22.sp) }
                        }
                    }
                }
            }
        }
    }
}

// 22. STROOP CHALLENGE — Tap ink color, ignore word text
@Composable
private fun StroopChallengeGame(runtime: GameRuntime, seed: Int) {
    val palette = listOf(
        Triple("BLUE", "नीला", Color(0xFF38BDF8)),
        Triple("RED", "लाल", Color(0xFFF43F5E)),
        Triple("GREEN", "हरा", Color(0xFF10B981)),
        Triple("AMBER", "पीला", Color(0xFFF59E0B)),
    )
    val total = 8 + runtime.difficulty.level * 2
    var round by remember(seed) { mutableIntStateOf(1) }
    var wordIdx by remember(seed) { mutableIntStateOf(0) }
    var inkIdx by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    var roundStart by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }
    var totalRt by remember(seed) { mutableLongStateOf(0L) }

    LaunchedEffect(round, seed) {
        val rng = Random(seed * 37 + round * 19)
        wordIdx = rng.nextInt(4)
        inkIdx = (0..3).filter { it != wordIdx || runtime.difficulty.level == 1 }.random(rng)
        roundStart = System.currentTimeMillis()
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Tap the INK Color", "स्याही का रंग चुनें"), accent = runtime.game.category.accent) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = runtime.t(palette[wordIdx].first, palette[wordIdx].second),
                style = MaterialTheme.typography.displayLarge,
                color = palette[inkIdx].third,
            )
        }
        OptionButtonGrid(options = palette.map { runtime.t(it.first, it.second) }) { idx ->
            totalRt += (System.currentTimeMillis() - roundStart)
            if (idx == inkIdx) { runtime.playCorrect(); correct++; score += 60 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total, totalRt / total))
            else round++
        }
    }
}

// 23. SELECTIVE ATTENTION — Flanker arrow test
@Composable
private fun SelectiveAttentionGame(runtime: GameRuntime, seed: Int) {
    val total = 10
    var round by remember(seed) { mutableIntStateOf(1) }
    var centerDir by remember(seed) { mutableIntStateOf(0) } // 0=Left,1=Right,2=Up,3=Down
    var flankDir by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val arrows = listOf("←", "→", "↑", "↓")
    val labels = listOf("Left", "Right", "Up", "Down")

    LaunchedEffect(round, seed) {
        val rng = Random(seed * 47 + round * 13)
        centerDir = rng.nextInt(4)
        flankDir = if (rng.nextFloat() < 0.7f) (0..3).filter { it != centerDir }.random(rng) else centerDir
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Center Arrow Direction?", "बीच वाले तीर की दिशा?"), accent = runtime.game.category.accent) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${arrows[flankDir]}  ${arrows[flankDir]}  ${arrows[centerDir]}  ${arrows[flankDir]}  ${arrows[flankDir]}",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = runtime.game.category.accent,
            )
        }
        OptionButtonGrid(arrows.mapIndexed { i, a -> "$a  ${labels[i]}" }) { idx ->
            if (idx == centerDir) { runtime.playCorrect(); correct++; score += 55 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 24. DISTRACTION FILTER — Count only target-colored shapes
@Composable
private fun DistractionFilterGame(runtime: GameRuntime, seed: Int) {
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val colors = listOf("Cyan" to Color(0xFF38BDF8), "Rose" to Color(0xFFF43F5E), "Amber" to Color(0xFFF59E0B), "Purple" to Color(0xFFA78BFA))

    val (targetColorIdx, gridColors, ans, options) = remember(round, seed, runtime.difficulty) {
        val rng = Random(seed * 71 + round * 29)
        val tIdx = rng.nextInt(colors.size)
        val count = 12 + runtime.difficulty.level * 4
        val items = List(count) { rng.nextInt(colors.size) }
        val actual = items.count { it == tIdx }
        val opts = listOf(actual, actual + 1, (actual - 1).coerceAtLeast(0), actual + 2).distinct().take(4).shuffled(rng)
        object {
            val t = tIdx; val g = items; val a = actual; val o = if (opts.size == 4) opts else listOf(actual, actual + 1, actual + 2, actual + 3).shuffled(rng)
        }.let { arrayOf(it.t, it.g, it.a, it.o) }
    }
    @Suppress("UNCHECKED_CAST")
    val tIdx = targetColorIdx as Int
    @Suppress("UNCHECKED_CAST")
    val items = gridColors as List<Int>
    val actual = ans as Int
    @Suppress("UNCHECKED_CAST")
    val opts = options as List<Int>

    LaunchedEffect(round) { runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GamePromptCard(title = runtime.t("Count ${colors[tIdx].first} Circles", "${colors[tIdx].first} गोले गिनें"), accent = colors[tIdx].second)
        items.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth().widthIn(max = 320.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { ci ->
                    Box(Modifier.size(38.dp).padding(4.dp).clip(CircleShape).background(colors[ci].second))
                }
            }
        }
        OptionButtonGrid(opts.map { it.toString() }) { idx ->
            if (opts[idx] == actual) { runtime.playCorrect(); correct++; score += 100 }
            else runtime.playIncorrect()
            if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
            else round++
        }
    }
}

// 25. VISUAL SEARCH — Find single rotated glyph
@Composable
private fun VisualSearchGame(runtime: GameRuntime, seed: Int) {
    val size = if (runtime.difficulty.level <= 2) 4 else 5
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var oddIdx by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    LaunchedEffect(round, seed) {
        oddIdx = Random(seed * 31 + round * 17).nextInt(size * size)
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GamePromptCard(title = runtime.t("Find the Rotated Glyph", "मुड़ा हुआ प्रतीक ढूँढें"), accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 350.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until size) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable {
                                if (idx == oddIdx) { runtime.playCorrect(); correct++; score += 90 }
                                else runtime.playIncorrect()
                                if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                                else round++
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "⟁",
                                    fontSize = 24.sp,
                                    color = runtime.game.category.accent,
                                    modifier = Modifier.rotate(if (idx == oddIdx) 90f else 0f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 26. NUMBER HUNT — Classic Schulte Table (1..N²)
@Composable
private fun NumberHuntGame(runtime: GameRuntime, seed: Int) {
    val size = when (runtime.difficulty) {
        Difficulty.EASY -> 3
        Difficulty.MEDIUM -> 4
        Difficulty.HARD -> 4
        Difficulty.EXPERT -> 5
    }
    val maxNum = size * size
    val board = remember(seed, runtime.difficulty) { (1..maxNum).shuffled(Random(seed * 113 + runtime.difficulty.level)) }
    var nextNum by remember(seed) { mutableIntStateOf(1) }
    var mistakes by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(nextNum, mistakes) {
        runtime.updateHud(((nextNum - 1) * 20 - mistakes * 8).coerceAtLeast(0), "$nextNum / $maxNum", (nextNum - 1f) / maxNum)
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GamePromptCard(title = runtime.t("Tap Next: $nextNum", "अगला टैप करें: $nextNum"), subtitle = runtime.t("Schulte Grid ${size}×$size", "शुल्टे ग्रिड ${size}×$size"), accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            board.chunked(size).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { n ->
                        val done = n < nextNum
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (done) EmeraldSuccess.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (done) EmeraldSuccess.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable(enabled = !done) {
                                if (n == nextNum) {
                                    runtime.playTap()
                                    if (nextNum == maxNum) {
                                        runtime.playCorrect()
                                        runtime.finish(GameFinishPayload((maxNum * 25 - mistakes * 10).coerceAtLeast(50), (maxNum - mistakes).coerceAtLeast(1), maxNum))
                                    } else nextNum++
                                } else {
                                    runtime.playIncorrect()
                                    mistakes++
                                }
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(n.toString(), style = MaterialTheme.typography.titleLarge, color = if (done) EmeraldSuccess else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 27. LETTER HUNT — Tap every requested letter in matrix
@Composable
private fun LetterHuntGame(runtime: GameRuntime, seed: Int) {
    val size = 5
    val alphabet = "ABCDEFGHKMNPRSTWXYZ"
    val targetChar = remember(seed) { alphabet[seed % alphabet.length] }
    val grid = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 67 + runtime.difficulty.level)
        val targets = 4 + runtime.difficulty.level
        val list = MutableList(size * size) { alphabet.filter { it != targetChar }.random(rng) }
        (0 until size * size).shuffled(rng).take(targets).forEach { list[it] = targetChar }
        list
    }
    val targetSet = remember(grid) { grid.mapIndexedNotNull { i, ch -> if (ch == targetChar) i else null }.toSet() }
    var found by remember(seed) { mutableStateOf(setOf<Int>()) }
    var misses by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(found.size) {
        runtime.updateHud((found.size * 30 - misses * 8).coerceAtLeast(0), "${found.size}/${targetSet.size}", found.size.toFloat() / targetSet.size)
        if (found == targetSet) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload((found.size * 40 - misses * 10).coerceAtLeast(40), (targetSet.size - misses).coerceAtLeast(1), targetSet.size))
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GamePromptCard(title = runtime.t("Find Every Letter '$targetChar'", "सभी अक्षर '$targetChar' ढूँढें"), subtitle = "${found.size} / ${targetSet.size}", accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            grid.chunked(size).forEachIndexed { r, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEachIndexed { c, ch ->
                        val idx = r * size + c
                        val hit = idx in found
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (hit) EmeraldSuccess.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (hit) EmeraldSuccess else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable(enabled = !hit) {
                                if (idx in targetSet) { runtime.playTap(); found = found + idx }
                                else { runtime.playIncorrect(); misses++ }
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(ch.toString(), style = MaterialTheme.typography.titleLarge) }
                        }
                    }
                }
            }
        }
    }
}

// 28. COLOR FOCUS — Spot subtly lighter shade tile
@Composable
private fun ColorFocusGame(runtime: GameRuntime, seed: Int) {
    val size = if (runtime.difficulty.level <= 2) 3 else 4
    val totalRounds = 6
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val baseColors = listOf(Color(0xFF0284C7), Color(0xFF7C3AED), Color(0xFF0D9488), Color(0xFFD97706), Color(0xFFE11D48))
    val rng = remember(round, seed) { Random(seed * 79 + round * 31) }
    val base = remember(round, seed) { baseColors[rng.nextInt(baseColors.size)] }
    val oddIdx = remember(round, seed) { rng.nextInt(size * size) }
    val delta = (0.24f - runtime.difficulty.level * 0.04f - round * 0.01f).coerceAtLeast(0.06f)
    val oddColor = Color(
        red = (base.red + delta).coerceIn(0f, 1f),
        green = (base.green + delta).coerceIn(0f, 1f),
        blue = (base.blue + delta).coerceIn(0f, 1f),
    )
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Tap the Subtle Shade", "थोड़े अलग रंग वाली टाइल चुनें"), accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 350.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0 until size) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (idx == oddIdx) oddColor else base,
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable {
                                if (idx == oddIdx) { runtime.playCorrect(); correct++; score += 80 }
                                else runtime.playIncorrect()
                                if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                                else round++
                            },
                        ) {}
                    }
                }
            }
        }
    }
}

// 29. SUSTAINED FOCUS — Vigilance tap on rare target badge
@Composable
private fun SustainedFocusGame(runtime: GameRuntime, seed: Int) {
    val totalTicks = 12 + runtime.difficulty.level * 2
    var tick by remember(seed) { mutableIntStateOf(0) }
    var isTarget by remember(seed) { mutableStateOf(false) }
    var tappedThisTick by remember(seed) { mutableStateOf(false) }
    var hits by remember(seed) { mutableIntStateOf(0) }
    var misses by remember(seed) { mutableIntStateOf(0) }
    var falseAlarms by remember(seed) { mutableIntStateOf(0) }
    var totalTargets by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(seed) {
        val rng = Random(seed * 91 + runtime.difficulty.level)
        for (i in 1..totalTicks) {
            while (runtime.isPaused) delay(100)
            tick = i
            tappedThisTick = false
            isTarget = rng.nextFloat() < 0.4f
            if (isTarget) totalTargets++
            runtime.updateHud((hits * 50 - falseAlarms * 20).coerceAtLeast(0), "$i/$totalTicks", i.toFloat() / totalTicks)
            delay((1200L - runtime.difficulty.level * 120L).coerceAtLeast(650L))
            if (isTarget && !tappedThisTick) misses++
        }
        val denom = (totalTargets + falseAlarms).coerceAtLeast(1)
        runtime.finish(GameFinishPayload((hits * 60 - falseAlarms * 20).coerceAtLeast(20), hits.coerceAtLeast(1), denom))
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Tap ONLY on ★", "केवल ★ दिखने पर टैप करें"), subtitle = "Hits: $hits · False: $falseAlarms", accent = runtime.game.category.accent)
        Surface(
            shape = CircleShape,
            color = if (isTarget) runtime.game.category.accent.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(2.dp, if (isTarget) runtime.game.category.accent else MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(180.dp).clickable(enabled = !tappedThisTick && tick > 0 && !runtime.isPaused) {
                tappedThisTick = true
                if (isTarget) { runtime.playCorrect(); hits++ }
                else { runtime.playIncorrect(); falseAlarms++ }
            },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(if (isTarget) "★" else "●", fontSize = 64.sp, color = if (isTarget) runtime.game.category.accent else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// 30. ATTENTION SWITCH — Rule flips between Larger Value and More Digits
@Composable
private fun AttentionSwitchGame(runtime: GameRuntime, seed: Int) {
    val total = 10
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val rng = remember(round, seed) { Random(seed * 137 + round * 11) }
    val askValue = remember(round, seed) { rng.nextBoolean() }
    val left = remember(round, seed) { if (askValue) rng.nextInt(10, 99) else rng.nextInt(100, 999) }
    val right = remember(round, seed) {
        val candidate = if (askValue) rng.nextInt(10, 99) else rng.nextInt(10, 99)
        if (candidate == left) candidate + 1 else candidate
    }
    val correctIdx = if (askValue) { if (left > right) 0 else 1 } else { if (left.toString().length > right.toString().length) 0 else 1 }

    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(
            title = if (askValue) runtime.t("RULE: Larger Value", "नियम: बड़ा मान चुनें") else runtime.t("RULE: More Digits", "नियम: अधिक अंकों वाली संख्या"),
            accent = if (askValue) runtime.game.category.accent else RoseError,
        ) {
            StatusPill(if (askValue) "VALUE" else "DIGITS", if (askValue) runtime.game.category.accent else RoseError)
        }
        OptionButtonGrid(listOf(left.toString(), right.toString())) { idx ->
            if (idx == correctIdx) { runtime.playCorrect(); correct++; score += 65 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}
