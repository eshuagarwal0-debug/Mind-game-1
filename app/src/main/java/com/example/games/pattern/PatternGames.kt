package com.example.games.pattern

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
import com.example.games.engine.GameFinishPayload
import com.example.games.engine.GamePromptCard
import com.example.games.engine.GameRuntime
import com.example.games.engine.OptionButtonGrid
import kotlin.random.Random

@Composable
fun PatternGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        51 -> ShapeSequenceGame(runtime, seed)
        52 -> ColorSequenceGame(runtime, seed)
        53 -> MatrixPatternsGame(runtime, seed)
        54 -> ShapeMissingGame(runtime, seed)
        55 -> PatternCompletionGame(runtime, seed)
        56 -> RuleFinderGame(runtime, seed)
        57 -> SymbolSequenceGame(runtime, seed)
        58 -> RotationPatternGame(runtime, seed)
        59 -> VisualAnalogyGame(runtime, seed)
        60 -> PatternMasterGame(runtime, seed)
        else -> ShapeSequenceGame(runtime, seed)
    }
}

// 51. SHAPE SEQUENCE
@Composable
private fun ShapeSequenceGame(runtime: GameRuntime, seed: Int) {
    val patterns = listOf(
        Triple(listOf("●", "▲", "●", "▲", "●"), "▲", listOf("●", "▲", "■", "◆")),
        Triple(listOf("■", "■", "●", "■", "■"), "●", listOf("■", "●", "▲", "◆")),
        Triple(listOf("▲", "◆", "●", "▲", "◆"), "●", listOf("▲", "◆", "●", "■")),
        Triple(listOf("●", "▲", "▲", "●", "▲"), "▲", listOf("●", "▲", "■", "★")),
        Triple(listOf("★", "◆", "◆", "★", "◆"), "◆", listOf("★", "◆", "●", "▲")),
    )
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val p = patterns[(round + seed) % patterns.size]
    val opts = remember(round, seed) { p.third.shuffled(Random(seed + round * 7)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Next Shape in Series?", "श्रृंखला का अगला आकार?"), accent = runtime.game.category.accent) {
            Text(p.first.joinToString("  ") + "  ?", fontSize = 30.sp, color = runtime.game.category.accent)
        }
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == p.second) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 52. COLOR SEQUENCE
@Composable
private fun ColorSequenceGame(runtime: GameRuntime, seed: Int) {
    val palette = listOf("Cyan" to Color(0xFF38BDF8), "Violet" to Color(0xFFA78BFA), "Emerald" to Color(0xFF10B981), "Amber" to Color(0xFFF59E0B))
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (seq, ans) = remember(round, seed) {
        val rng = Random(seed * 29 + round * 17)
        val a = rng.nextInt(4); val b = (0..3).filter { it != a }.random(rng)
        val c = (0..3).filter { it != a && it != b }.random(rng)
        if (round % 2 == 1) listOf(a, b, a, b, a) to b else listOf(a, b, c, a, b) to c
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Next Color in Cycle?", "अगला रंग कौन सा होगा?"), accent = runtime.game.category.accent) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
                seq.forEach { Box(Modifier.size(34.dp).clip(CircleShape).background(palette[it].second)) }
                Box(Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
                    Text("?", fontWeight = FontWeight.Bold)
                }
            }
        }
        OptionButtonGrid(palette.map { it.first }) { idx ->
            if (idx == ans) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 53. MATRIX PATTERNS — 3x3 Raven-style visual matrix
@Composable
private fun MatrixPatternsGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val syms = listOf("●", "▲", "◆")
    val shift = (seed + round) % 3
    val grid = listOf(
        listOf(syms[(0 + shift) % 3], syms[(1 + shift) % 3], syms[(2 + shift) % 3]),
        listOf(syms[(1 + shift) % 3], syms[(2 + shift) % 3], syms[(0 + shift) % 3]),
        listOf(syms[(2 + shift) % 3], syms[(0 + shift) % 3], "?"),
    )
    val ans = syms[(1 + shift) % 3]
    val opts = remember(round, seed) { (syms + "■").shuffled(Random(seed + round * 13)) }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        GamePromptCard(title = runtime.t("Complete the 3×3 Matrix", "3×3 मैट्रिक्स पूरा करें"), accent = runtime.game.category.accent) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                grid.forEach { r ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        r.forEach { cell ->
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.weight(1f).height(50.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text(cell, fontSize = 24.sp, color = runtime.game.category.accent) }
                            }
                        }
                    }
                }
            }
        }
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == ans) { runtime.playCorrect(); correct++; score += 105 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 54. SHAPE MISSING — Count edges/dots progression
@Composable
private fun ShapeMissingGame(runtime: GameRuntime, seed: Int) {
    val items = listOf(
        Triple("•   ••   •••   ?", "••••", listOf("••••", "••", "•", "•••••")),
        Triple("1★   2★   ?   4★", "3★", listOf("3★", "5★", "2★", "1★")),
        Triple("◆   ?   ◆◆◆   ◆◆◆◆", "◆◆", listOf("◆◆", "◆", "◆◆◆", "◆◆◆◆◆")),
        Triple("2▲   4▲   ?   8▲", "6▲", listOf("6▲", "5▲", "7▲", "10▲")),
        Triple("⬡   ⬡⬡   ⬡⬡⬡   ?", "⬡⬡⬡⬡", listOf("⬡⬡⬡⬡", "⬡⬡", "⬡", "⬡⬡⬡")),
    )
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val item = items[(round + seed) % items.size]
    val opts = remember(round, seed) { item.third.shuffled(Random(seed + round * 19)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Fill the Missing Pattern", "लुप्त पैटर्न भरें"), subtitle = item.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == item.second) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 55. PATTERN COMPLETION — Complete left-right symmetry grid
@Composable
private fun PatternCompletionGame(runtime: GameRuntime, seed: Int) {
    val size = 4
    val leftHalf = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 73 + runtime.difficulty.level)
        List(size * 2) { rng.nextFloat() < 0.55f }.let { l -> if (l.none { it }) l.mapIndexed { i, _ -> i % 2 == 0 } else l }
    }
    var rightUser by remember(seed) { mutableStateOf(List(size * 2) { false }) }
    val targetRight = remember(leftHalf) {
        val out = MutableList(size * 2) { false }
        for (r in 0 until size) {
            out[r * 2 + 0] = leftHalf[r * 2 + 1]
            out[r * 2 + 1] = leftHalf[r * 2 + 0]
        }
        out
    }

    LaunchedEffect(rightUser) {
        val matched = rightUser.indices.count { rightUser[it] == targetRight[it] }
        runtime.updateHud(matched * 25, "$matched/${targetRight.size}", matched.toFloat() / targetRight.size)
        if (rightUser == targetRight) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload(250 + runtime.difficulty.level * 40, size, size))
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Mirror the Left Half on the Right", "बाईं आकृति का दाईं ओर दर्पण बनाएं"), accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until size) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until 2) {
                        val on = leftHalf[r * 2 + c]
                        Surface(shape = RoundedCornerShape(10.dp), color = if (on) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.weight(1f).aspectRatio(1f)) {}
                    }
                    Box(Modifier.width(4.dp).height(68.dp).background(runtime.game.category.accent.copy(alpha = 0.5f)))
                    for (c in 0 until 2) {
                        val rIdx = r * 2 + c
                        val on = rightUser[rIdx]
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (on) runtime.game.category.accent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable {
                                runtime.playTap()
                                rightUser = rightUser.toMutableList().also { it[rIdx] = !it[rIdx] }
                            },
                        ) {}
                    }
                }
            }
        }
    }
}

// 56. RULE FINDER — Black-box input → output rule
@Composable
private fun RuleFinderGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (examples, query, ans, opts) = remember(round, seed) {
        val rng = Random(seed * 47 + round * 19)
        val m = rng.nextInt(2, 4)
        val b = rng.nextInt(1, 5)
        val ex = "2 → ${2 * m + b}    |    4 → ${4 * m + b}    |    5 → ${5 * m + b}"
        val q = 7
        val a = q * m + b
        val o = listOf(a, a + m, a - 1, a + b).distinct().take(4).shuffled(rng)
        arrayOf(ex, q, a, if (o.size == 4) o else listOf(a, a + 1, a + 2, a + 3).shuffled(rng))
    }
    @Suppress("UNCHECKED_CAST")
    val oList = opts as List<Int>
    val aVal = ans as Int
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Find the Hidden Rule", "छिपा नियम पहचानें"), subtitle = examples as String, accent = runtime.game.category.accent) {
            Text("$query  →  ?", style = MaterialTheme.typography.displayMedium, color = runtime.game.category.accent)
        }
        OptionButtonGrid(oList.map { it.toString() }) { idx ->
            if (oList[idx] == aVal) { runtime.playCorrect(); correct++; score += 110 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 57. SYMBOL SEQUENCE — Alphabetic / glyph skip rule
@Composable
private fun SymbolSequenceGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (series, ans, opts) = remember(round, seed) {
        val rng = Random(seed * 59 + round * 17)
        val step = rng.nextInt(1, 4)
        val start = rng.nextInt(0, 6)
        val letters = ('A'..'Z').toList()
        val s = (0..3).map { letters[start + it * step] }
        val a = letters[start + 4 * step]
        val o = listOf(a, letters[start + 4 * step + 1], letters[start + 3 * step + 1], letters[start + 4 * step + 2]).distinct().take(4).shuffled(rng)
        Triple(s.joinToString("   ") + "   ?", a.toString(), o.map { it.toString() })
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Predict Next Symbol", "अगला प्रतीक चुनें"), subtitle = series, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == ans) { runtime.playCorrect(); correct++; score += 95 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 58. ROTATION PATTERN — Arrow turning step angle
@Composable
private fun RotationPatternGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val dirs = listOf(0f to "↑", 90f to "→", 180f to "↓", 270f to "←")
    val step = if (round % 2 == 1) 1 else 3 // CW vs CCW
    val start = (seed + round) % 4
    val seq = (0..2).map { (start + it * step) % 4 }
    val ansIdx = (start + 3 * step) % 4
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Next Arrow Rotation?", "तीर की अगली दिशा?"), accent = runtime.game.category.accent) {
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(top = 8.dp)) {
                seq.forEach { Text("↑", fontSize = 36.sp, color = runtime.game.category.accent, modifier = Modifier.rotate(dirs[it].first)) }
                Text("?", fontSize = 32.sp)
            }
        }
        OptionButtonGrid(dirs.map { it.second }) { idx ->
            if (idx == ansIdx) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 59. VISUAL ANALOGY — A : B :: C : ?
@Composable
private fun VisualAnalogyGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf(
        Triple("●  :  ●●   ::   ▲  :  ?", "▲▲", listOf("▲▲", "▲", "●●", "▲▲▲")),
        Triple("↑  :  ↓   ::   ←  :  ?", "→", listOf("→", "↑", "↓", "←")),
        Triple("2  :  4   ::   5  :  ?", "10", listOf("10", "7", "25", "8")),
        Triple("Square  :  4   ::   Triangle  :  ?", "3", listOf("3", "5", "6", "4")),
        Triple("Day  :  Light   ::   Night  :  ?", "Dark", listOf("Dark", "Moon", "Star", "Sun")),
    )
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val item = bank[(round + seed) % bank.size]
    val opts = remember(round, seed) { item.third.shuffled(Random(seed + round * 11)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Complete the Analogy", "सादृश्य पूरा करें"), subtitle = item.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == item.second) { runtime.playCorrect(); correct++; score += 100 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 60. PATTERN MASTER — Rotating mix of shapes, rotation & rules
@Composable
private fun PatternMasterGame(runtime: GameRuntime, seed: Int) {
    when (seed % 3) {
        0 -> MatrixPatternsGame(runtime, seed + 17)
        1 -> RuleFinderGame(runtime, seed + 23)
        else -> VisualAnalogyGame(runtime, seed + 31)
    }
}
