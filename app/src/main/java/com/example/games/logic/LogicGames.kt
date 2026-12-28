package com.example.games.logic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.random.Random

@Composable
fun LogicGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        11 -> SudokuGame(runtime, seed)
        12 -> NonogramGame(runtime, seed)
        13 -> LogicGridGame(runtime, seed)
        14 -> NumberSequenceGame(runtime, seed)
        15 -> OddOneOutGame(runtime, seed)
        16 -> TrueFalseLogicGame(runtime, seed)
        17 -> MissingNumberGame(runtime, seed)
        18 -> RiverCrossingGame(runtime, seed)
        19 -> TowerOfHanoiGame(runtime, seed)
        20 -> DeductionMasterGame(runtime, seed)
        else -> SudokuGame(runtime, seed)
    }
}

// 11. SUDOKU — 4x4 (Easy/Med) and 6x6 (Hard/Expert) valid generated puzzles
@Composable
private fun SudokuGame(runtime: GameRuntime, seed: Int) {
    val size = if (runtime.difficulty.level <= 2) 4 else 6
    val boxH = 2
    val boxW = if (size == 4) 2 else 3
    val (solution, initial) = remember(seed, runtime.difficulty) {
        val base4 = listOf(1, 2, 3, 4, 3, 4, 1, 2, 2, 1, 4, 3, 4, 3, 2, 1)
        val base6 = listOf(
            1, 2, 3, 4, 5, 6,
            4, 5, 6, 1, 2, 3,
            2, 3, 1, 5, 6, 4,
            5, 6, 4, 2, 3, 1,
            3, 1, 2, 6, 4, 5,
            6, 4, 5, 3, 1, 2,
        )
        val rng = Random(seed * 73 + runtime.difficulty.level * 19)
        val perm = (1..size).shuffled(rng)
        val sol = (if (size == 4) base4 else base6).map { perm[it - 1] }
        val blanks = when (runtime.difficulty) {
            Difficulty.EASY -> 5
            Difficulty.MEDIUM -> 8
            Difficulty.HARD -> 14
            Difficulty.EXPERT -> 20
        }
        val blankIdx = (0 until sol.size).shuffled(rng).take(blanks).toSet()
        sol to sol.mapIndexed { idx, v -> if (idx in blankIdx) 0 else v }
    }
    var board by remember(seed, runtime.difficulty) { mutableStateOf(initial) }
    var selected by remember(seed) { mutableIntStateOf(-1) }
    var mistakes by remember(seed) { mutableIntStateOf(0) }
    val fixed = remember(initial) { initial.mapIndexedNotNull { i, v -> if (v != 0) i else null }.toSet() }

    LaunchedEffect(board) {
        val filled = board.count { it != 0 }
        runtime.updateHud((filled * 15 - mistakes * 10).coerceAtLeast(0), "$filled/${board.size}", filled.toFloat() / board.size)
        if (board == solution) {
            runtime.playCorrect()
            val acc = ((board.size - fixed.size - mistakes).coerceAtLeast(1)).toFloat() / (board.size - fixed.size).coerceAtLeast(1)
            runtime.finish(GameFinishPayload(250 + runtime.difficulty.level * 60 - mistakes * 15, (acc * 10).toInt(), 10))
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GamePromptCard(
            title = runtime.t("${size}×$size Sudoku", "${size}×$size सुडोकू"),
            subtitle = runtime.t("Mistakes: $mistakes", "त्रुटियाँ: $mistakes"),
            accent = runtime.game.category.accent,
        )
        Column(Modifier.fillMaxWidth().widthIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (r in 0 until size) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val value = board[idx]
                        val isSel = idx == selected
                        val isFixed = idx in fixed
                        val isError = value != 0 && value != solution[idx]
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isSel -> runtime.game.category.accent.copy(alpha = 0.28f)
                                isError -> RoseError.copy(alpha = 0.25f)
                                isFixed -> MaterialTheme.colorScheme.surfaceContainerHighest
                                else -> MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                if ((c % boxW == 0) || (r % boxH == 0) || isSel) 1.5.dp else 0.8.dp,
                                if (isSel) runtime.game.category.accent else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable(enabled = !isFixed && !runtime.isPaused) {
                                    runtime.playTap()
                                    selected = idx
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (value == 0) "" else value.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = when {
                                        isError -> RoseError
                                        isFixed -> MaterialTheme.colorScheme.onSurface
                                        else -> runtime.game.category.accent
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().widthIn(max = 360.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..size).forEach { n ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f).height(48.dp).clickable(enabled = selected >= 0) {
                        if (n == solution[selected]) runtime.playTap() else { runtime.playIncorrect(); mistakes++ }
                        board = board.toMutableList().also { it[selected] = n }
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(n.toString(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

// 12. NONOGRAM — Row/Column clue shading puzzle
@Composable
private fun NonogramGame(runtime: GameRuntime, seed: Int) {
    val size = if (runtime.difficulty.level <= 2) 4 else 5
    val target = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 59 + runtime.difficulty.level)
        List(size * size) { rng.nextFloat() < 0.56f }.let { grid ->
            if (grid.count { it } < size) grid.mapIndexed { i, v -> v || i < size } else grid
        }
    }
    fun clues(line: List<Boolean>): String {
        val runs = mutableListOf<Int>()
        var count = 0
        line.forEach { if (it) count++ else if (count > 0) { runs += count; count = 0 } }
        if (count > 0) runs += count
        return if (runs.isEmpty()) "0" else runs.joinToString(" ")
    }
    var user by remember(seed, runtime.difficulty) { mutableStateOf(List(size * size) { false }) }

    LaunchedEffect(user) {
        val matched = user.indices.count { user[it] == target[it] }
        runtime.updateHud(matched * 10, "${user.count { it }}/${target.count { it }}", matched.toFloat() / target.size)
        if (user == target) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload(240 + runtime.difficulty.level * 50, size, size))
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GamePromptCard(
            title = runtime.t("Nonogram ${size}×$size", "नोनोग्राम ${size}×$size"),
            subtitle = runtime.t("Shade cells matching row & column clues", "पंक्ति व स्तंभ संकेतों के अनुसार खाने भरें"),
            accent = runtime.game.category.accent,
        )
        // Column clues
        Row(Modifier.fillMaxWidth().widthIn(max = 360.dp)) {
            Spacer(Modifier.width(44.dp))
            for (c in 0 until size) {
                val col = (0 until size).map { r -> target[r * size + c] }
                Text(
                    text = clues(col).replace(" ", "\n"),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = runtime.game.category.accent,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        for (r in 0 until size) {
            val rowLine = (0 until size).map { c -> target[r * size + c] }
            Row(Modifier.fillMaxWidth().widthIn(max = 360.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = clues(rowLine),
                    style = MaterialTheme.typography.labelSmall,
                    color = runtime.game.category.accent,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(40.dp).padding(end = 4.dp),
                )
                for (c in 0 until size) {
                    val idx = r * size + c
                    val shaded = user[idx]
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (shaded) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clickable(enabled = !runtime.isPaused) {
                                runtime.playTap()
                                user = user.toMutableList().also { it[idx] = !it[idx] }
                            },
                    ) {}
                }
            }
        }
    }
}

// 13. LOGIC GRID — Deduce matches from textual clues
@Composable
private fun LogicGridGame(runtime: GameRuntime, seed: Int) {
    val puzzles = remember {
        listOf(
            Triple(
                "Asha, Ben, and Leo each own one pet: Cat, Dog, or Bird.\n• Asha does not have a Cat.\n• Ben has the Bird.\nWho owns the Cat?",
                listOf("Asha", "Ben", "Leo", "None"), 2
            ),
            Triple(
                "Three books (Red, Blue, Green) sit left-to-right.\n• Red is not first.\n• Blue is directly left of Green.\nWhich book is first (leftmost)?",
                listOf("Red", "Blue", "Green", "Cannot tell"), 1
            ),
            Triple(
                "Sam finished before Raj. Nia finished after Raj.\nMia finished before Sam.\nWho finished 2nd?",
                listOf("Mia", "Sam", "Raj", "Nia"), 1
            ),
            Triple(
                "Cup A holds less than Cup B. Cup C holds more than Cup B.\nCup D holds less than Cup A.\nWhich cup holds the most?",
                listOf("Cup A", "Cup B", "Cup C", "Cup D"), 2
            ),
            Triple(
                "Kira works on Mon, Tue, or Wed.\n• Not on Tue.\n• Not immediately before Tue.\nWhich day does Kira work?",
                listOf("Monday", "Tuesday", "Wednesday", "Thursday"), 2
            ),
        )
    }
    val totalRounds = 4
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val order = remember(seed) { puzzles.indices.shuffled(Random(seed * 19)) }
    val p = puzzles[order[round % order.size]]

    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$totalRounds", round.toFloat() / totalRounds) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Deduction Clue", "तर्क संकेत"), accent = runtime.game.category.accent) {
            Text(p.first, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
        }
        OptionButtonGrid(p.second) { idx ->
            if (idx == p.third) { runtime.playCorrect(); correct++; score += 120 }
            else runtime.playIncorrect()
            if (round + 1 >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
            else round++
        }
    }
}

// 14. NUMBER SEQUENCE — Deduce next number in algorithmic series
@Composable
private fun NumberSequenceGame(runtime: GameRuntime, seed: Int) {
    val totalRounds = 6
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    val (seq, ans, options) = remember(round, seed, runtime.difficulty) {
        val rng = Random(seed * 41 + round * 17)
        val a = rng.nextInt(2, 9)
        val d = rng.nextInt(2, 6 + runtime.difficulty.level * 2)
        val list = when ((round + runtime.difficulty.level) % 4) {
            0 -> List(4) { a + it * d } to (a + 4 * d)
            1 -> List(4) { a * (1 shl it) } to (a * 16)
            2 -> listOf(a, a + d, a + 3 * d, a + 6 * d) to (a + 10 * d)
            else -> listOf(a, a * 2 + 1, (a * 2 + 1) * 2 + 1, ((a * 2 + 1) * 2 + 1) * 2 + 1) to ((((a * 2 + 1) * 2 + 1) * 2 + 1) * 2 + 1)
        }
        val opts = listOf(list.second, list.second + d, list.second - d.coerceAtLeast(1), list.second + 2 * d).distinct().take(4).shuffled(rng)
        Triple(list.first, list.second, if (opts.size == 4) opts else listOf(list.second, list.second + 1, list.second + 2, list.second + 3).shuffled(rng))
    }

    LaunchedEffect(round) { runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        GamePromptCard(title = runtime.t("Find the Next Number", "अगली संख्या पहचानें"), accent = runtime.game.category.accent) {
            Text(seq.joinToString("   ") + "   ?", style = MaterialTheme.typography.headlineMedium, color = runtime.game.category.accent)
        }
        OptionButtonGrid(options.map { it.toString() }) { idx ->
            if (options[idx] == ans) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
            else round++
        }
    }
}

// 15. ODD ONE OUT — Spot rule-breaking item
@Composable
private fun OddOneOutGame(runtime: GameRuntime, seed: Int) {
    val sets = remember {
        listOf(
            Triple(listOf("2", "4", "6", "9"), 3, "Only odd number"),
            Triple(listOf("Triangle", "Square", "Hexagon", "Circle"), 3, "No straight edges"),
            Triple(listOf("7", "11", "13", "15"), 3, "Not prime"),
            Triple(listOf("A", "E", "I", "B"), 3, "Not a vowel"),
            Triple(listOf("4", "9", "16", "20"), 3, "Not a perfect square"),
            Triple(listOf("Mars", "Venus", "Moon", "Earth"), 2, "Not a planet"),
        )
    }
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val order = remember(seed) { sets.indices.shuffled(Random(seed * 31)) }
    val q = sets[order[round % order.size]]
    val perm = remember(round, seed) { (0..3).shuffled(Random(seed + round * 11)) }

    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$totalRounds", round.toFloat() / totalRounds) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        GamePromptCard(title = runtime.t("Pick the Odd One Out", "विषम विकल्प चुनें"), accent = runtime.game.category.accent)
        OptionButtonGrid(perm.map { q.first[it] }) { idx ->
            if (perm[idx] == q.second) { runtime.playCorrect(); correct++; score += 95 }
            else runtime.playIncorrect()
            if (round + 1 >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
            else round++
        }
    }
}

// 16. TRUE OR FALSE LOGIC — Syllogism evaluator
@Composable
private fun TrueFalseLogicGame(runtime: GameRuntime, seed: Int) {
    val questions = remember {
        listOf(
            "All squares are rectangles.\nAll rectangles have 4 sides.\nConclusion: All squares have 4 sides." to true,
            "Some cats are black.\nAll black things are heavy.\nConclusion: All cats are heavy." to false,
            "If it rains, the ground is wet.\nThe ground is NOT wet.\nConclusion: It did not rain." to true,
            "No fish can fly.\nSalmon are fish.\nConclusion: Salmon cannot fly." to true,
            "All roses are flowers.\nSome flowers fade fast.\nConclusion: All roses fade fast." to false,
            "Every prime > 2 is odd.\n17 is prime.\nConclusion: 17 is odd." to true,
        )
    }
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val order = remember(seed) { questions.indices.shuffled(Random(seed * 29)) }
    val item = questions[order[round % order.size]]

    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$totalRounds", round.toFloat() / totalRounds) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Is the conclusion valid?", "क्या निष्कर्ष सही है?"), accent = runtime.game.category.accent) {
            Text(item.first, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
        OptionButtonGrid(listOf(runtime.t("TRUE", "सत्य"), runtime.t("FALSE", "असत्य"))) { idx ->
            val guess = idx == 0
            if (guess == item.second) { runtime.playCorrect(); correct++; score += 100 }
            else runtime.playIncorrect()
            if (round + 1 >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
            else round++
        }
    }
}

// 17. MISSING NUMBER — Matrix row sum/product rule
@Composable
private fun MissingNumberGame(runtime: GameRuntime, seed: Int) {
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    val (rows, ans, options) = remember(round, seed) {
        val rng = Random(seed * 89 + round * 13)
        val r1a = rng.nextInt(2, 9); val r1b = rng.nextInt(2, 9)
        val r2a = rng.nextInt(2, 9); val r2b = rng.nextInt(2, 9)
        val r3a = rng.nextInt(2, 9); val r3b = rng.nextInt(2, 9)
        val ruleMul = runtime.difficulty.level >= 3
        val fn: (Int, Int) -> Int = if (ruleMul) { a, b -> a * b } else { a, b -> a + b }
        val target = fn(r3a, r3b)
        val matrix = listOf(
            listOf("$r1a", "$r1b", "${fn(r1a, r1b)}"),
            listOf("$r2a", "$r2b", "${fn(r2a, r2b)}"),
            listOf("$r3a", "$r3b", "?"),
        )
        val opts = listOf(target, target + 2, target - 1, target + 4).distinct().take(4).shuffled(rng)
        Triple(matrix, target, opts)
    }

    LaunchedEffect(round) { runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Find the Missing Value", "लुप्त मान ज्ञात करें"), accent = runtime.game.category.accent) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { cell ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (cell == "?") runtime.game.category.accent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(cell, style = MaterialTheme.typography.titleLarge, color = if (cell == "?") runtime.game.category.accent else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        }
        OptionButtonGrid(options.map { it.toString() }) { idx ->
            if (options[idx] == ans) { runtime.playCorrect(); correct++; score += 100 }
            else runtime.playIncorrect()
            if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
            else round++
        }
    }
}

// 18. RIVER CROSSING — Classic Fox, Goose, Grain puzzle
@Composable
private fun RiverCrossingGame(runtime: GameRuntime, seed: Int) {
    // State: left bank set containing F(Fox), G(Goose), B(Beans); boatOnLeft
    val items = listOf("Fox" to "लोमड़ी", "Goose" to "हंस", "Beans" to "बीज")
    var onRight by remember(seed) { mutableStateOf(setOf<String>()) }
    var boatRight by remember(seed) { mutableStateOf(false) }
    var moves by remember(seed) { mutableIntStateOf(0) }
    var msg by remember(seed) { mutableStateOf("") }

    fun unsafe(side: Set<String>, boatHere: Boolean): Boolean {
        if (boatHere) return false
        return ("Fox" in side && "Goose" in side) || ("Goose" in side && "Beans" in side)
    }

    fun cross(carry: String?) {
        runtime.playTap()
        val nextRight = onRight.toMutableSet()
        if (carry != null) {
            if (!boatRight && carry !in nextRight) nextRight.add(carry)
            else if (boatRight && carry in nextRight) nextRight.remove(carry)
        }
        val nextBoatRight = !boatRight
        val nextLeft = items.map { it.first }.filter { it !in nextRight }.toSet()
        moves++
        if (unsafe(nextLeft, !nextBoatRight) || unsafe(nextRight, nextBoatRight)) {
            runtime.playIncorrect()
            msg = runtime.t("Unsafe pair left alone! Try again.", "खतरनाक जोड़ी अकेली छूट गई! फिर प्रयास करें।")
            return
        }
        onRight = nextRight
        boatRight = nextBoatRight
        msg = ""
        runtime.updateHud((200 - moves * 12).coerceAtLeast(20), "Moves: $moves", onRight.size / 3f)
        if (onRight.size == 3) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload((320 - moves * 15).coerceAtLeast(80), 3, 3))
        }
    }

    val leftBank = items.filter { it.first !in onRight }
    val rightBank = items.filter { it.first in onRight }
    val boatBank = if (boatRight) rightBank else leftBank

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GamePromptCard(
            title = runtime.t("Cross Safely (Fox, Goose, Beans)", "सभी को सुरक्षित पार ले जाएँ"),
            subtitle = runtime.t("Moves: $moves · Boat on ${if (boatRight) "Right" else "Left"}", "चालें: $moves"),
            accent = runtime.game.category.accent,
        ) {
            if (msg.isNotEmpty()) StatusPill(msg, RoseError)
        }
        Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(runtime.t("LEFT", "बायाँ"), style = MaterialTheme.typography.labelSmall)
                    leftBank.forEach { StatusPill(runtime.t(it.first, it.second), MaterialTheme.colorScheme.primary) }
                }
            }
            Box(Modifier.width(44.dp).fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(Color(0xFF0E3240)), contentAlignment = Alignment.Center) {
                Text(if (boatRight) "→\n≈" else "←\n≈", textAlign = TextAlign.Center, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
            }
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(runtime.t("RIGHT", "दायाँ"), style = MaterialTheme.typography.labelSmall)
                    rightBank.forEach { StatusPill(runtime.t(it.first, it.second), EmeraldSuccess) }
                }
            }
        }
        Text(runtime.t("Choose passenger to cross:", "किसे साथ ले जाएँ:"), style = MaterialTheme.typography.labelLarge)
        OptionButtonGrid(
            options = boatBank.map { runtime.t("Take ${it.first}", "${it.second} ले जाएँ") } + runtime.t("Row Alone", "अकेले पार करें"),
            onSelect = { idx ->
                val carry = boatBank.getOrNull(idx)?.first
                cross(carry)
            }
        )
    }
}

// 19. TOWER OF HANOI — Interactive 3-peg disc mover
@Composable
private fun TowerOfHanoiGame(runtime: GameRuntime, seed: Int) {
    val discs = when (runtime.difficulty) {
        Difficulty.EASY -> 3
        Difficulty.MEDIUM -> 3
        Difficulty.HARD -> 4
        Difficulty.EXPERT -> 5
    }
    var pegs by remember(seed, runtime.difficulty) { mutableStateOf(listOf((discs downTo 1).toList(), emptyList(), emptyList())) }
    var selectedPeg by remember(seed) { mutableIntStateOf(-1) }
    var moves by remember(seed) { mutableIntStateOf(0) }
    val optimal = (1 shl discs) - 1

    LaunchedEffect(moves, pegs) {
        runtime.updateHud((300 - (moves - optimal).coerceAtLeast(0) * 15).coerceAtLeast(40), "$moves / min $optimal", pegs[2].size.toFloat() / discs)
        if (pegs[2].size == discs) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload((350 - (moves - optimal).coerceAtLeast(0) * 18).coerceAtLeast(80), discs, discs))
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(
            title = runtime.t("Move Stack to Peg 3", "सभी डिस्क खंभा 3 पर रखें"),
            subtitle = runtime.t("Moves: $moves (Optimal: $optimal)", "चालें: $moves (न्यूनतम: $optimal)"),
            accent = runtime.game.category.accent,
        )
        Row(Modifier.fillMaxWidth().height(210.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pegs.forEachIndexed { pegIdx, stack ->
                val isSel = selectedPeg == pegIdx
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSel) runtime.game.category.accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.5.dp, if (isSel) runtime.game.category.accent else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f).fillMaxHeight().clickable(enabled = !runtime.isPaused) {
                        if (selectedPeg == -1) {
                            if (stack.isNotEmpty()) { runtime.playTap(); selectedPeg = pegIdx }
                        } else if (selectedPeg == pegIdx) {
                            selectedPeg = -1
                        } else {
                            val from = pegs[selectedPeg]
                            val moving = from.lastOrNull() ?: return@clickable
                            val topTarget = stack.lastOrNull()
                            if (topTarget == null || moving < topTarget) {
                                runtime.playTap()
                                val next = pegs.map { it.toMutableList() }
                                next[selectedPeg].removeAt(next[selectedPeg].lastIndex)
                                next[pegIdx].add(moving)
                                pegs = next
                                moves++
                            } else {
                                runtime.playIncorrect()
                            }
                            selectedPeg = -1
                        }
                    },
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        stack.reversed().forEach { sizeVal ->
                            Box(
                                Modifier
                                    .padding(vertical = 3.dp)
                                    .fillMaxWidth(0.32f + sizeVal * 0.13f)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(runtime.game.category.accent.copy(alpha = 0.45f + sizeVal * 0.1f))
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Peg ${pegIdx + 1}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

// 20. DEDUCTION MASTER — Mastermind code breaker
@Composable
private fun DeductionMasterGame(runtime: GameRuntime, seed: Int) {
    val codeLen = if (runtime.difficulty.level <= 2) 3 else 4
    val palette = remember { listOf("B" to Color(0xFF38BDF8), "P" to Color(0xFFA78BFA), "G" to Color(0xFF10B981), "A" to Color(0xFFF59E0B), "R" to Color(0xFFF43F5E)) }
    val secret = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 107 + runtime.difficulty.level)
        List(codeLen) { rng.nextInt(if (runtime.difficulty.level == 1) 4 else 5) }
    }
    var guess by remember(seed) { mutableStateOf(listOf<Int>()) }
    var history by remember(seed) { mutableStateOf(listOf<Triple<List<Int>, Int, Int>>()) } // guess, exact, partial
    val maxTries = 8

    fun submit() {
        if (guess.size != codeLen) return
        var exact = 0
        val secRem = mutableListOf<Int>()
        val gRem = mutableListOf<Int>()
        for (i in 0 until codeLen) {
            if (guess[i] == secret[i]) exact++
            else { secRem += secret[i]; gRem += guess[i] }
        }
        var partial = 0
        for (g in gRem) {
            if (g in secRem) { partial++; secRem.remove(g) }
        }
        history = listOf(Triple(guess, exact, partial)) + history
        runtime.updateHud((maxTries - history.size) * 40 + exact * 30, "${history.size}/$maxTries", history.size.toFloat() / maxTries)
        guess = emptyList()
        if (exact == codeLen) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload(250 + (maxTries - history.size) * 45, 1, 1))
        } else if (history.size >= maxTries) {
            runtime.playIncorrect()
            runtime.finish(GameFinishPayload(40, 0, 1, completed = false))
        } else {
            runtime.playTap()
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GamePromptCard(
            title = runtime.t("Crack the $codeLen-Color Code", "$codeLen-रंग का कोड तोड़ें"),
            subtitle = runtime.t("● Exact match   ○ Right color", "● सटीक स्थान   ○ केवल सही रंग"),
            accent = runtime.game.category.accent,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                for (i in 0 until codeLen) {
                    val col = guess.getOrNull(i)?.let { palette[it].second }
                    Box(Modifier.size(36.dp).clip(CircleShape).background(col ?: MaterialTheme.colorScheme.surfaceContainerHighest))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            palette.take(if (runtime.difficulty.level == 1) 4 else 5).forEachIndexed { idx, (_, c) ->
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(c)
                        .clickable { if (guess.size < codeLen) { runtime.playTap(); guess = guess + idx } }
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { guess = guess.dropLast(1) }, Modifier.weight(1f).height(48.dp)) { Text("⌫") }
            Button(onClick = { submit() }, enabled = guess.size == codeLen, modifier = Modifier.weight(2f).height(48.dp)) {
                Text(runtime.t("Check Code", "कोड जाँचें"))
            }
        }
        history.forEach { (g, ex, pt) ->
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        g.forEach { Box(Modifier.size(20.dp).clip(CircleShape).background(palette[it].second)) }
                    }
                    Text("● $ex   ○ $pt", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                }
            }
        }
    }
}
