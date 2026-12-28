package com.example.games.strategy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun StrategyGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        91 -> ChessPuzzlesGame(runtime, seed)
        92 -> CheckersTacticsGame(runtime, seed)
        93 -> TowerBuilderGame(runtime, seed)
        94 -> PathFinderGame(runtime, seed)
        95 -> ResourceManagerGame(runtime, seed)
        96 -> MoveOptimizerGame(runtime, seed)
        97 -> TrafficEscapeGame(runtime, seed)
        98 -> MatchstickPuzzleGame(runtime, seed)
        99 -> StrategicSequenceGame(runtime, seed)
        100 -> MasterPlannerGame(runtime, seed)
        else -> MoveOptimizerGame(runtime, seed)
    }
}

// 91. CHESS PUZZLES — Mate-in-1 / Tactical move picker
@Composable
private fun ChessPuzzlesGame(runtime: GameRuntime, seed: Int) {
    val puzzles = listOf(
        Triple("Back-rank Mate: White Rook on e1, Black King on g8 trapped behind f7,g7,h7 pawns.\nBest move?", "Re8#", listOf("Re8#", "Re4", "Kf1", "Rd1")),
        Triple("Queen Mate: White Queen f3, White Bishop c4, Black King e8, Black pawn f7.\nBest move?", "Qxf7#", listOf("Qxf7#", "Qe3", "Bd5", "Qf5")),
        Triple("Knight Fork: White Knight e5 attacks King & Queen by jumping to which square?", "Nxf7", listOf("Nxf7", "Nc4", "Nd3", "Ng4")),
        Triple("Smothered Pattern: Which piece can deliver checkmate over blocking pawns?", "Knight", listOf("Knight", "Bishop", "Rook", "Pawn")),
        Triple("Endgame rule: White King + Rook vs lone Black King—what cuts off the King?", "Rook wall", listOf("Rook wall", "Repeat checks", "Stalemate", "Edge retreat")),
    )
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val q = puzzles[(round + seed) % puzzles.size]
    val opts = remember(round, seed) { q.third.shuffled(Random(seed + round * 17)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("♔ Find the Winning Move", "♔ विजेता चाल चुनें"), subtitle = q.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == q.second) { runtime.playCorrect(); correct++; score += 120 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 92. CHECKERS TACTICS — Choose optimal capture jump
@Composable
private fun CheckersTacticsGame(runtime: GameRuntime, seed: Int) {
    val puzzles = listOf(
        Triple("Piece at (3,2). Enemy at (4,3) & (6,5) with open (5,4) and (7,6).\nMax captures in 1 turn?", "Double Jump (2)", listOf("Double Jump (2)", "Single Jump (1)", "Step Left", "Hold Position")),
        Triple("Your King can jump 2 pieces diagonally or capture 1 safe piece.\nMandatory checkers rule?", "Must take jump", listOf("Must take jump", "Choose either", "Forfeit turn", "Retreat king")),
        Triple("Which board position protects your checker from being jumped?", "Back rank / Edge", listOf("Back rank / Edge", "Center open", "Isolated front", "Corner gap")),
        Triple("Reaching the opponent's far back row grants what advantage?", "King (moves both ways)", listOf("King (moves both ways)", "Extra turn", "Remove 2 pawns", "Swap colors")),
    )
    val total = 4
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val q = puzzles[(round + seed) % puzzles.size]
    val opts = remember(round, seed) { q.third.shuffled(Random(seed + round * 11)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Checkers Tactics", "चेकर्स रणनीति"), subtitle = q.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == q.second) { runtime.playCorrect(); correct++; score += 110 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 93. TOWER BUILDER — Precision timing stacker
@Composable
private fun TowerBuilderGame(runtime: GameRuntime, seed: Int) {
    val targetLevels = 8
    var level by remember(seed) { mutableIntStateOf(0) }
    var cursor by remember(seed) { mutableFloatStateOf(0f) } // 0..1
    var dir by remember(seed) { mutableFloatStateOf(1f) }
    var targetCenter by remember(seed) { mutableFloatStateOf(0.5f) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var perfects by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(level, seed) {
        val speed = 0.03f + runtime.difficulty.level * 0.012f + level * 0.004f
        while (level < targetLevels) {
            while (runtime.isPaused) delay(80)
            delay(30)
            cursor += dir * speed
            if (cursor >= 1f) { cursor = 1f; dir = -1f }
            if (cursor <= 0f) { cursor = 0f; dir = 1f }
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Drop Block Near Center!", "ब्लॉक को केंद्र पर गिराएँ!"), subtitle = "Floor $level / $targetLevels", accent = runtime.game.category.accent) {
            BoxWithConstraints(Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
                val trackW = maxWidth
                // Target zone
                Box(Modifier.offset(x = trackW * (targetCenter - 0.14f)).fillMaxHeight().width(trackW * 0.28f).background(EmeraldSuccess.copy(alpha = 0.28f)))
                // Moving block
                Box(Modifier.offset(x = trackW * (cursor - 0.08f).coerceIn(0f, 0.84f)).fillMaxHeight().width(trackW * 0.16f).clip(RoundedCornerShape(10.dp)).background(runtime.game.category.accent))
            }
        }
        Button(
            onClick = {
                val dist = kotlin.math.abs(cursor - targetCenter)
                if (dist <= 0.16f) {
                    runtime.playCorrect(); perfects++; score += (100 - (dist * 300).toInt()).coerceAtLeast(35)
                } else {
                    runtime.playIncorrect(); score += 15
                }
                val next = level + 1
                level = next
                runtime.updateHud(score, "$next/$targetLevels", next.toFloat() / targetLevels)
                if (next >= targetLevels) {
                    runtime.finish(GameFinishPayload(score, perfects.coerceAtLeast(1), targetLevels))
                } else {
                    targetCenter = Random(seed * 29 + next * 17).nextFloat() * 0.4f + 0.3f
                }
            },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(18.dp),
        ) { Text(runtime.t("DROP BLOCK", "ब्लॉक गिराएँ"), style = MaterialTheme.typography.titleMedium) }
    }
}

// 94. PATH FINDER — Minimum-cost route across weighted 3x3 grid
@Composable
private fun PathFinderGame(runtime: GameRuntime, seed: Int) {
    val grid = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 53 + runtime.difficulty.level)
        List(9) { if (it == 0 || it == 8) 0 else rng.nextInt(1, 9) }
    }
    // Optimal right/down paths from 0 to 8
    val optimal = remember(grid) {
        val dp = IntArray(9) { 9999 }
        dp[0] = 0
        for (r in 0..2) for (c in 0..2) {
            val i = r * 3 + c
            if (r > 0) dp[i] = minOf(dp[i], dp[(r - 1) * 3 + c] + grid[i])
            if (c > 0) dp[i] = minOf(dp[i], dp[r * 3 + (c - 1)] + grid[i])
        }
        dp[8]
    }
    var curIdx by remember(seed) { mutableIntStateOf(0) }
    var cost by remember(seed) { mutableIntStateOf(0) }
    var visited by remember(seed) { mutableStateOf(setOf(0)) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Lowest-Cost Path to EXIT", "न्यूनतम लागत मार्ग खोजें"), subtitle = "Cost: $cost  (Best possible: $optimal)", accent = runtime.game.category.accent)
        Column(Modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0..2) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val cr = curIdx / 3; val cc = curIdx % 3
                        val isNext = (r == cr + 1 && c == cc) || (r == cr && c == cc + 1)
                        val isVis = idx in visited
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                idx == curIdx -> runtime.game.category.accent
                                idx == 8 -> EmeraldSuccess.copy(alpha = 0.25f)
                                isVis -> runtime.game.category.accent.copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(if (isNext) 2.dp else 1.dp, if (isNext) EmeraldSuccess else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable(enabled = isNext) {
                                runtime.playTap()
                                cost += grid[idx]
                                curIdx = idx
                                visited = visited + idx
                                runtime.updateHud((250 - (cost - optimal) * 15).coerceAtLeast(30), "Cost $cost", (r + c) / 4f)
                                if (idx == 8) {
                                    val perfect = cost == optimal
                                    if (perfect) runtime.playCorrect()
                                    runtime.finish(GameFinishPayload((320 - (cost - optimal) * 20).coerceAtLeast(60), if (perfect) 1 else 0, 1, completed = true))
                                }
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (idx == 0) "S" else if (idx == 8) "E" else grid[idx].toString(), style = MaterialTheme.typography.titleLarge, color = if (idx == curIdx) Color(0xFF0B1120) else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 95. RESOURCE MANAGER — Hit 25 Research in 6 turns balancing Energy & Coins
@Composable
private fun ResourceManagerGame(runtime: GameRuntime, seed: Int) {
    val goal = 20 + runtime.difficulty.level * 5
    var turnsLeft by remember(seed) { mutableIntStateOf(6) }
    var energy by remember(seed) { mutableIntStateOf(4) }
    var research by remember(seed) { mutableIntStateOf(0) }
    var coins by remember(seed) { mutableIntStateOf(5) }

    fun takeAction(type: Int) {
        if (turnsLeft <= 0) return
        when (type) {
            0 -> { energy += 3; runtime.playTap() } // Rest
            1 -> { if (energy >= 2) { energy -= 2; research += 7; runtime.playCorrect() } else { runtime.playIncorrect(); return } } // Study
            2 -> { if (coins >= 3 && energy >= 1) { coins -= 3; energy -= 1; research += 11; runtime.playCorrect() } else { runtime.playIncorrect(); return } } // Boost
            3 -> { coins += 4; energy = (energy - 1).coerceAtLeast(0); runtime.playTap() } // Earn
        }
        turnsLeft--
        runtime.updateHud(research * 12, "Turns: $turnsLeft", research.toFloat() / goal)
        if (research >= goal || turnsLeft == 0) {
            val won = research >= goal
            if (won) runtime.playCorrect() else runtime.playIncorrect()
            runtime.finish(GameFinishPayload(research * 14 + turnsLeft * 40, if (won) 1 else 0, 1, completed = won))
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Goal: $goal Research", "लक्ष्य: $goal शोध"), subtitle = "Turns left: $turnsLeft", accent = runtime.game.category.accent) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatusPill("⚡ $energy", Color(0xFFF59E0B))
                StatusPill("◈ $coins", Color(0xFF38BDF8))
                StatusPill("✦ $research/$goal", EmeraldSuccess)
            }
        }
        OptionButtonGrid(
            listOf(
                "Rest\n(+3 ⚡)",
                "Research\n(−2 ⚡ → +7 ✦)",
                "Boost\n(−3 ◈ −1 ⚡ → +11 ✦)",
                "Earn\n(−1 ⚡ → +4 ◈)",
            ),
            onSelect = { takeAction(it) },
        )
    }
}

// 96. MOVE OPTIMIZER — 3x3 Lights Out puzzle
@Composable
private fun MoveOptimizerGame(runtime: GameRuntime, seed: Int) {
    val size = 3
    var board by remember(seed, runtime.difficulty) {
        val state = MutableList(9) { false }
        fun flip(i: Int) {
            val r = i / 3; val c = i % 3
            listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1).forEach { (nr, nc) ->
                if (nr in 0..2 && nc in 0..2) state[nr * 3 + nc] = !state[nr * 3 + nc]
            }
        }
        val rng = Random(seed * 73 + runtime.difficulty.level)
        // Generate guaranteed solvable inverse from all-ON
        state.indices.forEach { state[it] = true }
        repeat(1 + runtime.difficulty.level) { flip(rng.nextInt(9)) }
        mutableStateOf(state.toList())
    }
    var moves by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(board) {
        val lit = board.count { it }
        runtime.updateHud(lit * 30, "Lit: $lit/9 · Moves: $moves", lit / 9f)
        if (lit == 9) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload((320 - moves * 15).coerceAtLeast(80), 9, 9))
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        GamePromptCard(title = runtime.t("Light All 9 Tiles!", "सभी 9 टाइलें जलाएँ!"), subtitle = "Moves: $moves", accent = runtime.game.category.accent)
        Column(Modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0..2) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val on = board[idx]
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (on) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.2.dp, if (on) Color.White else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable {
                                runtime.playTap()
                                val next = board.toMutableList()
                                listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1).forEach { (nr, nc) ->
                                    if (nr in 0..2 && nc in 0..2) next[nr * 3 + nc] = !next[nr * 3 + nc]
                                }
                                board = next
                                moves++
                            },
                        ) {}
                    }
                }
            }
        }
    }
}

// 97. TRAFFIC ESCAPE — Slide blocker vertically to clear Cyan Hero Car
@Composable
private fun TrafficEscapeGame(runtime: GameRuntime, seed: Int) {
    // Simplified interactive 4x4 Rush Hour micro-puzzle
    var heroCol by remember(seed) { mutableIntStateOf(0) } // row 1, wants col 3
    var blockerRow by remember(seed) { mutableIntStateOf(1) } // col 2, blocks row 1 when blockerRow in 0..1
    var moves by remember(seed) { mutableIntStateOf(0) }

    fun tryMove(action: String) {
        when (action) {
            "BLOCK_UP" -> if (blockerRow > 0) { blockerRow--; moves++; runtime.playTap() }
            "BLOCK_DOWN" -> if (blockerRow < 2) { blockerRow++; moves++; runtime.playTap() }
            "HERO_RIGHT" -> {
                val nextCol = heroCol + 1
                val blocked = (nextCol == 2) && (blockerRow == 0 || blockerRow == 1)
                if (!blocked && nextCol <= 3) {
                    heroCol = nextCol; moves++; runtime.playTap()
                    if (heroCol == 3) {
                        runtime.playCorrect()
                        runtime.finish(GameFinishPayload((280 - moves * 15).coerceAtLeast(80), 1, 1))
                    }
                } else runtime.playIncorrect()
            }
        }
        runtime.updateHud((200 - moves * 15).coerceAtLeast(20), "Moves: $moves", heroCol / 3f)
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Free the Cyan Car →", "मुख्य कार को बाहर निकालें →"), subtitle = "Moves: $moves", accent = runtime.game.category.accent)
        Column(Modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (r in 0..3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0..3) {
                        val isHero = (r == 1 && (c == heroCol))
                        val isBlocker = (c == 2 && (r == blockerRow || r == blockerRow + 1))
                        val isExit = (r == 1 && c == 3)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isHero -> Color(0xFF38BDF8)
                                isBlocker -> RoseError.copy(alpha = 0.78f)
                                isExit -> EmeraldSuccess.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier.weight(1f).aspectRatio(1f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (isHero) "▸" else if (isBlocker) "▮" else if (isExit) "EXIT" else "", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0B1120))
                            }
                        }
                    }
                }
            }
        }
        OptionButtonGrid(listOf("↑ Slide Blocker Up", "↓ Slide Blocker Down", "→ Drive Car Right"), columns = 1) { idx ->
            when (idx) {
                0 -> tryMove("BLOCK_UP")
                1 -> tryMove("BLOCK_DOWN")
                else -> tryMove("HERO_RIGHT")
            }
        }
    }
}

// 98. MATCHSTICK PUZZLE — Move 1 stick to fix the equation
@Composable
private fun MatchstickPuzzleGame(runtime: GameRuntime, seed: Int) {
    val puzzles = listOf(
        Triple("6 + 4 = 4   (Move 1 stick)", "8 − 4 = 4", listOf("8 − 4 = 4", "5 + 4 = 4", "6 + 1 = 4", "0 + 4 = 4")),
        Triple("5 + 7 = 2   (Move 1 stick)", "9 − 7 = 2", listOf("9 − 7 = 2", "5 + 2 = 2", "6 + 7 = 2", "5 − 7 = 2")),
        Triple("3 + 3 = 8   (Move 1 stick)", "5 + 3 = 8", listOf("5 + 3 = 8", "3 + 2 = 8", "3 − 3 = 8", "9 + 3 = 8")),
        Triple("9 − 3 = 4   (Move 1 stick)", "8 − 3 = 5", listOf("8 − 3 = 5", "9 + 3 = 4", "7 − 3 = 4", "9 − 8 = 4")),
    )
    val total = 4
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val q = puzzles[(round + seed) % puzzles.size]
    val opts = remember(round, seed) { q.third.shuffled(Random(seed + round * 19)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Fix With 1 Matchstick", "1 तीली बदलकर सही करें"), subtitle = q.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == q.second) { runtime.playCorrect(); correct++; score += 115 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 99. STRATEGIC SEQUENCE — Subtraction Nim game vs optimal local AI
@Composable
private fun StrategicSequenceGame(runtime: GameRuntime, seed: Int) {
    val startStones = 13 + runtime.difficulty.level * 2
    var stones by remember(seed, runtime.difficulty) { mutableIntStateOf(startStones) }
    var status by remember(seed) { mutableStateOf("Your turn: take 1, 2, or 3 stones") }
    var playerWon by remember(seed) { mutableStateOf<Boolean?>(null) }

    fun take(k: Int) {
        if (playerWon != null || k > stones) return
        runtime.playTap()
        stones -= k
        runtime.updateHud((startStones - stones) * 18, "Left: $stones", (startStones - stones).toFloat() / startStones)
        if (stones == 0) {
            playerWon = true
            runtime.playCorrect()
            runtime.finish(GameFinishPayload(280 + runtime.difficulty.level * 50, 1, 1))
            return
        }
        // Local AI opponent
        val aiTake = if (stones % 4 != 0 && runtime.difficulty.level >= 2) stones % 4 else ((stones - 1).coerceAtLeast(1)).coerceAtMost(Random(seed + stones).nextInt(1, 4))
        stones = (stones - aiTake).coerceAtLeast(0)
        status = runtime.t("Opponent took $aiTake · $stones left", "विरोधी ने $aiTake लिए · $stones शेष")
        if (stones == 0) {
            playerWon = false
            runtime.playIncorrect()
            runtime.finish(GameFinishPayload(70, 0, 1, completed = false))
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Nim: Take the Last Stone!", "निम: आखिरी पत्थर आप लें!"), subtitle = status, accent = runtime.game.category.accent) {
            Text("◆ ".repeat(stones.coerceAtMost(12)) + if (stones > 12) " +${stones - 12}" else "", fontSize = 24.sp, color = runtime.game.category.accent)
            Text("$stones stones", style = MaterialTheme.typography.headlineSmall)
        }
        OptionButtonGrid(listOf("Take 1", "Take 2", "Take 3"), columns = 3) { idx -> take(idx + 1) }
    }
}

// 100. MASTER PLANNER — Order dependent tasks respecting prerequisites
@Composable
private fun MasterPlannerGame(runtime: GameRuntime, seed: Int) {
    val tasks = listOf(
        Triple("Design", "Start first", 0),
        Triple("Build", "After Design", 1),
        Triple("Test", "After Build", 2),
        Triple("Launch", "After Test", 3),
    )
    var picked by remember(seed) { mutableStateOf(listOf<Int>()) }
    val shuffled = remember(seed) { tasks.indices.toList().shuffled(Random(seed * 31)) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Order Tasks by Dependency", "सही क्रम में कार्य व्यवस्थित करें"), subtitle = picked.joinToString(" → ") { tasks[it].first }.ifEmpty { "Tap Step 1 first" }, accent = runtime.game.category.accent)
        OptionButtonGrid(shuffled.map { i -> "${tasks[i].first}\n(${tasks[i].second})" }) { idx ->
            val taskId = shuffled[idx]
            if (taskId !in picked) {
                runtime.playTap()
                val next = picked + taskId
                picked = next
                runtime.updateHud(next.size * 50, "${next.size}/4", next.size / 4f)
                if (next.size == 4) {
                    val correctOrder = next == listOf(0, 1, 2, 3)
                    if (correctOrder) runtime.playCorrect() else runtime.playIncorrect()
                    runtime.finish(GameFinishPayload(if (correctOrder) 320 else 90, if (correctOrder) 4 else 1, 4))
                }
            }
        }
        OutlinedButton(onClick = { picked = emptyList() }, modifier = Modifier.height(48.dp)) { Text(runtime.t("Reset Plan", "योजना रीसेट")) }
    }
}
