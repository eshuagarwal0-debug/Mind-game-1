package com.example.games.spatial

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.engine.GameFinishPayload
import com.example.games.engine.GamePromptCard
import com.example.games.engine.GameRuntime
import com.example.games.engine.OptionButtonGrid
import com.example.ui.theme.EmeraldSuccess
import kotlin.random.Random

@Composable
fun SpatialGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        71 -> Rotation3DGame(runtime, seed)
        72 -> MirrorImageGame(runtime, seed)
        73 -> CubeCountingGame(runtime, seed)
        74 -> ShapeRotationGame(runtime, seed)
        75 -> SpatialMatchingGame(runtime, seed)
        76 -> MentalFoldingGame(runtime, seed)
        77 -> MazeEscapeGame(runtime, seed)
        78 -> DirectionSenseGame(runtime, seed)
        79 -> BlockAssemblyGame(runtime, seed)
        80 -> SpatialChallengeGame(runtime, seed)
        else -> MazeEscapeGame(runtime, seed)
    }
}

// 71. 3D ROTATION — Match rotated asymmetric grid shape
@Composable
private fun Rotation3DGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val angles = listOf(0f, 90f, 180f, 270f)
    val base = listOf("↱", "⬓", "⟁", "▟")
    val targetSym = base[(seed + round) % base.size]
    val targetAngle = angles[(seed + round * 3) % 4]
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Rotated ${targetAngle.toInt()}° Clockwise", "${targetAngle.toInt()}° दक्षिणावर्त घुमाएँ"), accent = runtime.game.category.accent) {
            Text(targetSym, fontSize = 54.sp, color = runtime.game.category.accent)
        }
        OptionButtonGrid(angles.map { "${it.toInt()}° Match" }) { idx ->
            if (angles[idx] == targetAngle) { runtime.playCorrect(); correct++; score += 95 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 72. MIRROR IMAGE — Identify horizontal reflection
@Composable
private fun MirrorImageGame(runtime: GameRuntime, seed: Int) {
    val pairs = listOf(
        Triple("← ↑ →", "→ ↑ ←", listOf("→ ↑ ←", "← ↓ →", "↑ ← →", "← ↑ ↓")),
        Triple("▲ ● ■", "■ ● ▲", listOf("■ ● ▲", "▲ ■ ●", "● ▲ ■", "▲ ● ■")),
        Triple("1  2  3", "3  2  1", listOf("3  2  1", "1  3  2", "2  1  3", "2  3  1")),
        Triple("◤  ◥", "◥  ◤", listOf("◥  ◤", "◣  ◢", "◤  ◣", "◥  ◢")),
        Triple("F  L", "ꟻ  ⅃", listOf("ꟻ  ⅃", "F  L", "L  F", "⅃  ꟻ")),
    )
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val p = pairs[(round + seed) % pairs.size]
    val opts = remember(round, seed) { p.third.shuffled(Random(seed + round * 11)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Mirror Reflection of:", "दर्पण प्रतिबिंब चुनें:"), subtitle = p.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == p.second) { runtime.playCorrect(); correct++; score += 95 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 73. CUBE COUNTING — Isometric stacked cube layers drawn on Canvas
@Composable
private fun CubeCountingGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (heights, sum, opts) = remember(round, seed) {
        val rng = Random(seed * 41 + round * 23)
        val h = List(6) { rng.nextInt(1, 3 + (runtime.difficulty.level / 2)) }
        val totalCubes = h.sum()
        val o = listOf(totalCubes, totalCubes + 1, (totalCubes - 1).coerceAtLeast(1), totalCubes + 2).distinct().take(4).shuffled(rng)
        Triple(h, totalCubes, if (o.size == 4) o else listOf(totalCubes, totalCubes + 1, totalCubes + 2, totalCubes + 3).shuffled(rng))
    }
    val accent = runtime.game.category.accent
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        GamePromptCard(title = runtime.t("Count Total Cubes (incl. hidden)", "कुल घनों की संख्या गिनें"), accent = accent) {
            Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                val colW = size.width / 8f
                heights.forEachIndexed { idx, h ->
                    val baseX = (idx + 1) * colW
                    for (layer in 0 until h) {
                        val y = size.height - 22f - layer * 30f
                        drawRect(color = accent.copy(alpha = 0.45f + layer * 0.16f), topLeft = Offset(baseX, y - 24f), size = Size(colW * 0.78f, 24f))
                        drawRect(color = Color.White.copy(alpha = 0.35f), topLeft = Offset(baseX, y - 28f), size = Size(colW * 0.78f, 6f))
                    }
                }
            }
        }
        OptionButtonGrid(opts.map { it.toString() }) { idx ->
            if (opts[idx] == sum) { runtime.playCorrect(); correct++; score += 105 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 74. SHAPE ROTATION
@Composable
private fun ShapeRotationGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val startDeg = ((seed + round) % 4) * 90
    val turnDeg = listOf(90, 180, 270)[(seed + round) % 3]
    val ansDeg = (startDeg + turnDeg) % 360
    val degChoices = listOf(0, 90, 180, 270)
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Turn arrow +${turnDeg}° clockwise", "तीर को +${turnDeg}° घुमाएँ"), accent = runtime.game.category.accent) {
            Text("↑", fontSize = 56.sp, color = runtime.game.category.accent, modifier = Modifier.rotate(startDeg.toFloat()))
        }
        OptionButtonGrid(degChoices.map { d -> "${when (d) { 0 -> "↑"; 90 -> "→"; 180 -> "↓"; else -> "←" }}" }) { idx ->
            if (degChoices[idx] == ansDeg) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 75. SPATIAL MATCHING — Match exact silhouette count/contour
@Composable
private fun SpatialMatchingGame(runtime: GameRuntime, seed: Int) {
    val items = listOf(
        Triple("▟  ▙", "4 corners", listOf("4 corners", "3 corners", "2 corners", "1 corner")),
        Triple("⬢", "6 sides", listOf("6 sides", "5 sides", "4 sides", "8 sides")),
        Triple("△", "3 sides", listOf("3 sides", "4 sides", "5 sides", "6 sides")),
        Triple("◇", "4 equal sides", listOf("4 equal sides", "3 equal sides", "5 equal sides", "0 edges")),
        Triple("○", "Infinite symmetry", listOf("Infinite symmetry", "2 axes", "3 axes", "1 axis")),
    )
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val p = items[(round + seed) % items.size]
    val opts = remember(round, seed) { p.third.shuffled(Random(seed + round * 7)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Match Geometric Property", "ज्यामितीय गुण चुनें"), subtitle = p.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == p.second) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 76. MENTAL FOLDING — Paper fold hole count deduction
@Composable
private fun MentalFoldingGame(runtime: GameRuntime, seed: Int) {
    val questions = listOf(
        Triple("Fold paper in half ONCE, punch 1 hole.\nHow many holes when unfolded?", "2", listOf("1", "2", "3", "4")),
        Triple("Fold in half TWICE (quarters), punch 1 hole.\nHow many holes when unfolded?", "4", listOf("2", "3", "4", "6")),
        Triple("Fold in half TWICE, punch 2 holes away from crease.\nHow many holes total?", "8", listOf("4", "6", "8", "10")),
        Triple("Fold in half THREE times, punch 1 hole.\nHow many holes total?", "8", listOf("4", "6", "8", "12")),
        Triple("Fold in half ONCE, punch 1 hole ON the fold line.\nHow many holes total?", "1", listOf("1", "2", "3", "4")),
    )
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val q = questions[(round + seed) % questions.size]
    val opts = remember(round, seed) { q.third.shuffled(Random(seed + round * 13)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Paper Fold Challenge", "कागज तह पहेली"), subtitle = q.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == q.second) { runtime.playCorrect(); correct++; score += 110 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 77. MAZE ESCAPE — Navigate generated labyrinth from Start (0,0) to Exit (N-1,N-1)
@Composable
private fun MazeEscapeGame(runtime: GameRuntime, seed: Int) {
    val size = 5
    val walls = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 97 + runtime.difficulty.level)
        // Guaranteed solvable path along randomized right/down steps, plus random extra free cells
        val safePath = mutableSetOf(0 to 0)
        var cr = 0; var cc = 0
        while (cr < size - 1 || cc < size - 1) {
            if (cr == size - 1) cc++
            else if (cc == size - 1) cr++
            else if (rng.nextBoolean()) cr++ else cc++
            safePath.add(cr to cc)
        }
        val wallSet = mutableSetOf<Int>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if ((r to c) !in safePath && rng.nextFloat() < 0.36f) {
                    wallSet.add(r * size + c)
                }
            }
        }
        wallSet
    }
    var posR by remember(seed) { mutableIntStateOf(0) }
    var posC by remember(seed) { mutableIntStateOf(0) }
    var steps by remember(seed) { mutableIntStateOf(0) }

    fun move(dr: Int, dc: Int) {
        val nr = (posR + dr).coerceIn(0, size - 1)
        val nc = (posC + dc).coerceIn(0, size - 1)
        if (nr * size + nc !in walls) {
            runtime.playTap()
            posR = nr; posC = nc; steps++
            val progress = (posR + posC).toFloat() / ((size - 1) * 2)
            runtime.updateHud((200 - steps * 8).coerceAtLeast(30), "Steps: $steps", progress)
            if (posR == size - 1 && posC == size - 1) {
                runtime.playCorrect()
                runtime.finish(GameFinishPayload((320 - steps * 10).coerceAtLeast(80), 1, 1))
            }
        } else {
            runtime.playIncorrect()
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GamePromptCard(title = runtime.t("Reach the Exit Crystal ◆", "निकास क्रिस्टल ◆ तक पहुँचें"), subtitle = "Steps: $steps", accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 310.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (r in 0 until size) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val isPlayer = r == posR && c == posC
                        val isExit = r == size - 1 && c == size - 1
                        val isWall = idx in walls
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isPlayer -> runtime.game.category.accent
                                isExit -> EmeraldSuccess.copy(alpha = 0.35f)
                                isWall -> MaterialTheme.colorScheme.outline
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier.weight(1f).aspectRatio(1f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (isPlayer) "◉" else if (isExit) "◆" else "", color = if (isPlayer) Color(0xFF0B1120) else EmeraldSuccess, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        // D-pad controls
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { move(-1, 0) }, modifier = Modifier.width(88.dp).height(48.dp)) { Text("↑") }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { move(0, -1) }, modifier = Modifier.width(88.dp).height(48.dp)) { Text("←") }
                Button(onClick = { move(1, 0) }, modifier = Modifier.width(88.dp).height(48.dp)) { Text("↓") }
                Button(onClick = { move(0, 1) }, modifier = Modifier.width(88.dp).height(48.dp)) { Text("→") }
            }
        }
    }
}

// 78. DIRECTION SENSE — Compass turn tracking
@Composable
private fun DirectionSenseGame(runtime: GameRuntime, seed: Int) {
    val dirs = listOf("North", "East", "South", "West")
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (prompt, ans) = remember(round, seed) {
        val rng = Random(seed * 61 + round * 17)
        val start = rng.nextInt(4)
        val turns = List(2 + runtime.difficulty.level / 2) { if (rng.nextBoolean()) "RIGHT" else "LEFT" }
        var cur = start
        turns.forEach { t -> cur = if (t == "RIGHT") (cur + 1) % 4 else (cur + 3) % 4 }
        "Start facing ${dirs[start]}.\nTurn ${turns.joinToString(", then ")}.\nNow facing?" to dirs[cur]
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Track Your Compass", "अंतिम दिशा बताएं"), subtitle = prompt, accent = runtime.game.category.accent)
        OptionButtonGrid(dirs) { idx ->
            if (dirs[idx] == ans) { runtime.playCorrect(); correct++; score += 100 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 79. BLOCK ASSEMBLY — Pick missing cell count to fill 3x3 frame
@Composable
private fun BlockAssemblyGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (filledMask, missingCount, opts) = remember(round, seed) {
        val rng = Random(seed * 83 + round * 23)
        val miss = rng.nextInt(2, 5)
        val missingIdx = (0..8).shuffled(rng).take(miss).toSet()
        val mask = (0..8).map { it !in missingIdx }
        val o = listOf(miss, miss + 1, (miss - 1).coerceAtLeast(1), miss + 2).distinct().take(4).shuffled(rng)
        Triple(mask, miss, o)
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        GamePromptCard(title = runtime.t("How many blocks fit the gap?", "खाली स्थान भरने में कितने ब्लॉक लगेंगे?"), accent = runtime.game.category.accent) {
            Column(Modifier.width(150.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0 until 3) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0 until 3) {
                            val filled = filledMask[r * 3 + c]
                            Box(Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(6.dp)).background(if (filled) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainerHighest))
                        }
                    }
                }
            }
        }
        OptionButtonGrid(opts.map { "$it blocks" }) { idx ->
            if (opts[idx] == missingCount) { runtime.playCorrect(); correct++; score += 95 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 80. SPATIAL CHALLENGE — Mix of spatial sub-engines
@Composable
private fun SpatialChallengeGame(runtime: GameRuntime, seed: Int) {
    when (seed % 3) {
        0 -> CubeCountingGame(runtime, seed + 13)
        1 -> DirectionSenseGame(runtime, seed + 17)
        else -> MirrorImageGame(runtime, seed + 29)
    }
}
