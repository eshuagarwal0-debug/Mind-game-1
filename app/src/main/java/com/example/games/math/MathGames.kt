package com.example.games.math

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.games.engine.GameFinishPayload
import com.example.games.engine.GamePromptCard
import com.example.games.engine.GameRuntime
import com.example.games.engine.OptionButtonGrid
import kotlin.random.Random

@Composable
fun MathGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        31 -> QuickArithmeticGame(runtime, seed, mode = "ADD")
        32 -> QuickArithmeticGame(runtime, seed, mode = "SUB")
        33 -> QuickArithmeticGame(runtime, seed, mode = "MUL")
        34 -> QuickArithmeticGame(runtime, seed, mode = "DIV")
        35 -> MathEquationGame(runtime, seed)
        36 -> MissingOperatorGame(runtime, seed)
        37 -> NumberComparisonGame(runtime, seed)
        38 -> MentalMathChainGame(runtime, seed)
        39 -> FractionMasterGame(runtime, seed)
        40 -> QuickArithmeticGame(runtime, seed, mode = "MIX", totalQuestions = 15)
        else -> QuickArithmeticGame(runtime, seed, mode = "ADD")
    }
}

private fun makeIntOptions(correct: Int, rng: Random): List<String> {
    val set = mutableSetOf(correct)
    var tries = 0
    while (set.size < 4 && tries < 40) {
        val delta = rng.nextInt(1, 10) * if (rng.nextBoolean()) 1 else -1
        set.add(correct + delta)
        tries++
    }
    return set.toList().shuffled(rng).map { it.toString() }
}

// 31, 32, 33, 34, 40 — Arithmetic drills & Math Marathon
@Composable
private fun QuickArithmeticGame(runtime: GameRuntime, seed: Int, mode: String, totalQuestions: Int = 10) {
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    var streak by remember(seed) { mutableIntStateOf(0) }
    var roundStart by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }
    var totalRt by remember(seed) { mutableLongStateOf(0L) }

    val (prompt, answer, options) = remember(round, seed, runtime.difficulty) {
        val rng = Random(seed * 41 + round * 23 + mode.hashCode())
        val maxVal = 12 + runtime.difficulty.level * 14
        val op = if (mode == "MIX") listOf("ADD", "SUB", "MUL", "DIV")[rng.nextInt(4)] else mode
        when (op) {
            "SUB" -> {
                val a = rng.nextInt(maxVal / 2, maxVal + 10)
                val b = rng.nextInt(2, a)
                Triple("$a − $b = ?", (a - b).toString(), makeIntOptions(a - b, rng))
            }
            "MUL" -> {
                val a = rng.nextInt(2, 6 + runtime.difficulty.level * 4)
                val b = rng.nextInt(2, 10 + runtime.difficulty.level * 2)
                Triple("$a × $b = ?", (a * b).toString(), makeIntOptions(a * b, rng))
            }
            "DIV" -> {
                val b = rng.nextInt(2, 5 + runtime.difficulty.level * 3)
                val q = rng.nextInt(2, 8 + runtime.difficulty.level * 3)
                Triple("${b * q} ÷ $b = ?", q.toString(), makeIntOptions(q, rng))
            }
            else -> {
                val a = rng.nextInt(4, maxVal)
                val b = rng.nextInt(4, maxVal)
                Triple("$a + $b = ?", (a + b).toString(), makeIntOptions(a + b, rng))
            }
        }
    }

    LaunchedEffect(round) {
        roundStart = System.currentTimeMillis()
        runtime.updateHud(score, "$round/$totalQuestions", (round - 1f) / totalQuestions)
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(
            title = prompt,
            subtitle = if (streak >= 2) runtime.t("Combo ×$streak", "कॉम्बो ×$streak") else null,
            accent = runtime.game.category.accent,
        )
        OptionButtonGrid(options) { idx ->
            totalRt += System.currentTimeMillis() - roundStart
            if (options[idx] == answer) {
                runtime.playCorrect(); correct++; streak++
                score += 45 + streak * 8
            } else {
                runtime.playIncorrect(); streak = 0
            }
            if (round >= totalQuestions) runtime.finish(GameFinishPayload(score, correct, totalQuestions, totalRt / totalQuestions))
            else round++
        }
    }
}

// 35. MATH EQUATION — Solve for X
@Composable
private fun MathEquationGame(runtime: GameRuntime, seed: Int) {
    val total = 8
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (eq, ans, opts) = remember(round, seed, runtime.difficulty) {
        val rng = Random(seed * 53 + round * 17)
        val x = rng.nextInt(2, 10 + runtime.difficulty.level * 5)
        val a = rng.nextInt(1, 3 + runtime.difficulty.level)
        val b = rng.nextInt(1, 15)
        val rhs = a * x + b
        val eqStr = if (a == 1) "X + $b = $rhs" else "${a}X + $b = $rhs"
        Triple(eqStr, x.toString(), makeIntOptions(x, rng))
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Solve for X", "X का मान ज्ञात करें"), subtitle = eq, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == ans) { runtime.playCorrect(); correct++; score += 75 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 36. MISSING OPERATOR — Pick +, −, ×, ÷
@Composable
private fun MissingOperatorGame(runtime: GameRuntime, seed: Int) {
    val total = 10
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val ops = listOf("+", "−", "×", "÷")
    val (expr, ansIdx) = remember(round, seed) {
        val rng = Random(seed * 61 + round * 29)
        val op = rng.nextInt(4)
        when (op) {
            0 -> { val a = rng.nextInt(5, 25); val b = rng.nextInt(5, 25); "$a  ?  $b  =  ${a + b}" to 0 }
            1 -> { val a = rng.nextInt(15, 40); val b = rng.nextInt(2, 14); "$a  ?  $b  =  ${a - b}" to 1 }
            2 -> { val a = rng.nextInt(2, 12); val b = rng.nextInt(2, 12); "$a  ?  $b  =  ${a * b}" to 2 }
            else -> { val b = rng.nextInt(2, 9); val q = rng.nextInt(2, 10); "${b * q}  ?  $b  =  $q" to 3 }
        }
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Choose the Missing Sign", "सही गणित चिह्न चुनें"), subtitle = expr, accent = runtime.game.category.accent)
        OptionButtonGrid(ops) { idx ->
            if (idx == ansIdx) { runtime.playCorrect(); correct++; score += 60 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 37. NUMBER COMPARISON — Greater side or Equal
@Composable
private fun NumberComparisonGame(runtime: GameRuntime, seed: Int) {
    val total = 10
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (leftStr, rightStr, ansIdx) = remember(round, seed) {
        val rng = Random(seed * 73 + round * 19)
        val a = rng.nextInt(5, 20); val b = rng.nextInt(5, 20)
        val c = rng.nextInt(5, 20); val d = rng.nextInt(5, 20)
        val lv = a + b; val rv = c + d
        val ans = when { lv > rv -> 0; rv > lv -> 2; else -> 1 }
        Triple("$a + $b", "$c + $d", ans)
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Which side is greater?", "कौन सा पक्ष बड़ा है?"), subtitle = "$leftStr   vs   $rightStr", accent = runtime.game.category.accent)
        OptionButtonGrid(listOf("$leftStr  (>)", "Equal  (=)", "$rightStr  (<)"), columns = 3) { idx ->
            if (idx == ansIdx) { runtime.playCorrect(); correct++; score += 60 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 38. MENTAL MATH — Multi-step chain arithmetic
@Composable
private fun MentalMathChainGame(runtime: GameRuntime, seed: Int) {
    val total = 6
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val (chainText, ans, opts) = remember(round, seed, runtime.difficulty) {
        val rng = Random(seed * 83 + round * 31)
        val start = rng.nextInt(5, 18)
        val add1 = rng.nextInt(3, 12)
        val sub1 = rng.nextInt(2, 8)
        val mul = if (runtime.difficulty.level >= 2) 2 else 1
        val totalVal = (start + add1 - sub1) * mul
        val text = if (mul > 1) "($start + $add1 − $sub1) × $mul = ?" else "$start + $add1 − $sub1 = ?"
        Triple(text, totalVal.toString(), makeIntOptions(totalVal, rng))
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Solve the Chain", "श्रृंखला हल करें"), subtitle = chainText, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == ans) { runtime.playCorrect(); correct++; score += 85 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 39. FRACTION MASTER — Compare and simplify fractions
@Composable
private fun FractionMasterGame(runtime: GameRuntime, seed: Int) {
    val bank = remember {
        listOf(
            Triple("Simplify 4/8", "1/2", listOf("1/2", "1/4", "2/3", "3/4")),
            Triple("Which is larger: 3/4 or 2/3?", "3/4", listOf("3/4", "2/3", "Equal", "1/2")),
            Triple("1/2 + 1/4 = ?", "3/4", listOf("3/4", "2/6", "1/3", "2/4")),
            Triple("Simplify 6/9", "2/3", listOf("2/3", "3/5", "1/3", "3/4")),
            Triple("3/5 + 1/5 = ?", "4/5", listOf("4/5", "3/10", "2/5", "4/10")),
            Triple("Which is larger: 5/6 or 7/9?", "5/6", listOf("5/6", "7/9", "Equal", "3/4")),
        )
    }
    val total = 6
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val order = remember(seed) { bank.indices.shuffled(Random(seed * 17)) }
    val item = bank[order[round % order.size]]
    val opts = remember(round, seed) { item.third.shuffled(Random(seed + round * 7)) }

    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = item.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == item.second) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}
