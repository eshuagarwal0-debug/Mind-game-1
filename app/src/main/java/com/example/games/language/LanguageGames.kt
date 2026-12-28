package com.example.games.language

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.engine.GameFinishPayload
import com.example.games.engine.GamePromptCard
import com.example.games.engine.GameRuntime
import com.example.games.engine.OptionButtonGrid
import com.example.games.engine.StatusPill
import com.example.ui.theme.EmeraldSuccess
import kotlin.random.Random

@Composable
fun LanguageGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        61 -> WordSearchGame(runtime, seed)
        62 -> WordScrambleGame(runtime, seed)
        63 -> AnagramChallengeGame(runtime, seed)
        64 -> SynonymMatchGame(runtime, seed)
        65 -> AntonymMatchGame(runtime, seed)
        66 -> MissingLettersGame(runtime, seed)
        67 -> WordAssociationGame(runtime, seed)
        68 -> SpellingBeeGame(runtime, seed)
        69 -> SentenceBuilderGame(runtime, seed)
        70 -> VocabularyMasterGame(runtime, seed)
        else -> WordScrambleGame(runtime, seed)
    }
}

// 61. WORD SEARCH — Tap cells forming hidden words inside a 5x5 grid
@Composable
private fun WordSearchGame(runtime: GameRuntime, seed: Int) {
    val words = listOf("MIND", "STAR", "FLOW", "WAVE", "LOGIC").take(if (runtime.difficulty.level <= 2) 2 else 3)
    val size = 5
    val grid = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 29 + runtime.difficulty.level)
        val filler = "BCEGHJKNOPQRTUXYZ"
        val g = MutableList(size * size) { filler.random(rng) }
        words.forEachIndexed { r, w ->
            w.forEachIndexed { c, ch -> if (r * size + c < g.size) g[r * size + c] = ch }
        }
        g
    }
    var selected by remember(seed) { mutableStateOf(setOf<Int>()) }
    var foundWords by remember(seed) { mutableStateOf(setOf<String>()) }

    LaunchedEffect(foundWords.size) {
        runtime.updateHud(foundWords.size * 100, "${foundWords.size}/${words.size}", foundWords.size.toFloat() / words.size)
        if (foundWords.size == words.size) {
            runtime.playCorrect()
            runtime.finish(GameFinishPayload(words.size * 120, words.size, words.size))
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GamePromptCard(title = runtime.t("Find Hidden Words", "छिपे शब्द ढूँढें"), accent = runtime.game.category.accent) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                words.forEach { w -> StatusPill(w, if (w in foundWords) EmeraldSuccess else runtime.game.category.accent) }
            }
        }
        Column(Modifier.fillMaxWidth().widthIn(max = 350.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until size) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val isSel = idx in selected
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) runtime.game.category.accent.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (isSel) runtime.game.category.accent else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable {
                                runtime.playTap()
                                val next = if (isSel) selected - idx else selected + idx
                                selected = next
                                // Check if any full word row is selected
                                words.forEachIndexed { wr, w ->
                                    val wordIndices = w.indices.map { wc -> wr * size + wc }.toSet()
                                    if (w !in foundWords && wordIndices.all { it in next }) {
                                        runtime.playCorrect()
                                        foundWords = foundWords + w
                                    }
                                }
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(grid[idx].toString(), style = MaterialTheme.typography.titleLarge) }
                        }
                    }
                }
            }
        }
    }
}

// 62. WORD SCRAMBLE — Tap letter tiles in order to form the word
@Composable
private fun WordScrambleGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf("BRAIN", "FOCUS", "LIGHT", "SMART", "LOGIC", "ORBIT", "CLOUD", "PRISM")
    val total = 4
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val target = bank[(round + seed) % bank.size]
    val scrambled = remember(round, seed) { target.toList().shuffled(Random(seed * 31 + round * 17)) }
    var pickedIndices by remember(round, seed) { mutableStateOf(listOf<Int>()) }

    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    val built = pickedIndices.joinToString("") { scrambled[it].toString() }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        GamePromptCard(title = runtime.t("Unscramble the Word", "अक्षर जोड़कर शब्द बनाएँ"), accent = runtime.game.category.accent) {
            Text(built.ifEmpty { "_ ".repeat(target.length) }, style = MaterialTheme.typography.headlineLarge, color = runtime.game.category.accent, letterSpacing = 4.sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            scrambled.forEachIndexed { idx, ch ->
                val used = idx in pickedIndices
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f).height(56.dp).clickable(enabled = !used) {
                        runtime.playTap()
                        val next = pickedIndices + idx
                        pickedIndices = next
                        if (next.size == target.length) {
                            val word = next.joinToString("") { scrambled[it].toString() }
                            if (word == target) { runtime.playCorrect(); correct++; score += 110 }
                            else runtime.playIncorrect()
                            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
                            else round++
                        }
                    },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (used) "" else ch.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        OutlinedButton(onClick = { pickedIndices = emptyList() }, modifier = Modifier.height(48.dp)) { Text(runtime.t("Clear", "साफ़ करें")) }
    }
}

// 63. ANAGRAM CHALLENGE
@Composable
private fun AnagramChallengeGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf(
        Triple("LISTEN", "SILENT", listOf("SILENT", "SISTER", "TINSEL", "LINING").take(3) + "LISTEN_X"),
        Triple("EARTH", "HEART", listOf("HEART", "HEARD", "THEIR", "CHART")),
        Triple("NIGHT", "THING", listOf("THING", "LIGHT", "MIGHT", "TIGHT")),
        Triple("STONE", "NOTES", listOf("NOTES", "STOVE", "BONES", "TONES")),
        Triple("SPARE", "PEARS", listOf("PEARS", "SPEAK", "SPARK", "YEARS")),
    ).map { if (it.first == "LISTEN") Triple("LISTEN", "SILENT", listOf("SILENT", "SISTER", "CLIENT", "LINING")) else it }
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val q = bank[(round + seed) % bank.size]
    val opts = remember(round, seed) { q.third.shuffled(Random(seed + round * 19)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Exact Anagram of:", "सही एनाग्राम चुनें:"), subtitle = q.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == q.second) { runtime.playCorrect(); correct++; score += 100 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 64. SYNONYM MATCH
@Composable
private fun SynonymMatchGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf(
        Triple("SWIFT", "Rapid", listOf("Rapid", "Heavy", "Silent", "Dull")),
        Triple("VIVID", "Bright", listOf("Bright", "Faint", "Slow", "Cold")),
        Triple("CALM", "Serene", listOf("Serene", "Fierce", "Noisy", "Harsh")),
        Triple("BRAVE", "Courageous", listOf("Courageous", "Timid", "Fragile", "Tired")),
        Triple("LUCID", "Clear", listOf("Clear", "Foggy", "Rigid", "Loud")),
    )
    WordChoiceTemplate(runtime, seed, "Pick the Synonym", "पर्यायवाची चुनें", bank)
}

// 65. ANTONYM MATCH
@Composable
private fun AntonymMatchGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf(
        Triple("EXPAND", "Shrink", listOf("Shrink", "Grow", "Stretch", "Open")),
        Triple("ANCIENT", "Modern", listOf("Modern", "Old", "Classic", "Past")),
        Triple("BOLD", "Timid", listOf("Timid", "Brave", "Loud", "Strong")),
        Triple("ABUNDANT", "Scarce", listOf("Scarce", "Plentiful", "Rich", "Full")),
        Triple("CLARITY", "Confusion", listOf("Confusion", "Focus", "Light", "Order")),
    )
    WordChoiceTemplate(runtime, seed, "Pick the Antonym", "विलोम शब्द चुनें", bank)
}

// 66. MISSING LETTERS
@Composable
private fun MissingLettersGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf(
        Triple("M _ N D   (Thinker)", "I", listOf("I", "E", "O", "U")),
        Triple("P _ T T E R N   (Sequence)", "A", listOf("A", "E", "I", "O")),
        Triple("F O _ U S   (Attention)", "C", listOf("C", "K", "S", "T")),
        Triple("L _ G I C   (Reasoning)", "O", listOf("O", "A", "E", "I")),
        Triple("P U _ Z L E   (Riddle)", "Z", listOf("Z", "S", "X", "C")),
    )
    WordChoiceTemplate(runtime, seed, "Fill the Missing Letter", "लुप्त अक्षर भरें", bank)
}

// 67. WORD ASSOCIATION
@Composable
private fun WordAssociationGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf(
        Triple("Rain · Cloud · Umbrella", "Storm", listOf("Storm", "Desert", "Metal", "Paper")),
        Triple("Keys · Screen · Code", "Laptop", listOf("Laptop", "Pillow", "Bridge", "River")),
        Triple("Petal · Root · Soil", "Flower", listOf("Flower", "Clock", "Train", "Glass")),
        Triple("Page · Chapter · Shelf", "Book", listOf("Book", "Ocean", "Wheel", "Flame")),
        Triple("Star · Orbit · Planet", "Galaxy", listOf("Galaxy", "Garden", "Chair", "Bread")),
    )
    WordChoiceTemplate(runtime, seed, "Which word links all three?", "तीनों से जुड़ा शब्द चुनें", bank)
}

// 68. SPELLING BEE
@Composable
private fun SpellingBeeGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf(
        Triple("Select the correct spelling", "RHYTHM", listOf("RHYTHM", "RYTHM", "RHYTEM", "RITHYM")),
        Triple("Select the correct spelling", "CONSCIOUS", listOf("CONSCIOUS", "CONCIOUS", "CONSIOUS", "CONSCUOS")),
        Triple("Select the correct spelling", "SEPARATE", listOf("SEPARATE", "SEPERATE", "SEPARETE", "SEPRATE")),
        Triple("Select the correct spelling", "ACHIEVE", listOf("ACHIEVE", "ACHEIVE", "ACHIVE", "ACIEVE")),
        Triple("Select the correct spelling", "CALENDAR", listOf("CALENDAR", "CALENDER", "CALANDAR", "CALENDOR")),
    )
    WordChoiceTemplate(runtime, seed, "Spelling Check", "सही वर्तनी पहचानें", bank)
}

// 69. SENTENCE BUILDER — Order shuffled words into a meaningful sentence
@Composable
private fun SentenceBuilderGame(runtime: GameRuntime, seed: Int) {
    val sentences = listOf(
        listOf("Small", "steps", "build", "great", "minds"),
        listOf("Calm", "focus", "sharpens", "clear", "thinking"),
        listOf("Daily", "practice", "strengthens", "your", "memory"),
    )
    val total = 3
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val target = sentences[(round + seed) % sentences.size]
    val shuffled = remember(round, seed) { target.shuffled(Random(seed * 43 + round * 19)) }
    var picked by remember(round, seed) { mutableStateOf(listOf<Int>()) }

    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    val preview = picked.joinToString(" ") { shuffled[it] }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Build the Sentence", "सही वाक्य बनाएँ"), subtitle = preview.ifEmpty { "Tap words in order" }, accent = runtime.game.category.accent)
        OptionButtonGrid(shuffled.mapIndexed { idx, w -> if (idx in picked) "✓ $w" else w }) { idx ->
            if (idx !in picked) {
                runtime.playTap()
                val next = picked + idx
                picked = next
                if (next.size == target.size) {
                    val result = next.map { shuffled[it] }
                    if (result == target) { runtime.playCorrect(); correct++; score += 140 }
                    else runtime.playIncorrect()
                    if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
                    else round++
                }
            }
        }
        OutlinedButton(onClick = { picked = emptyList() }, modifier = Modifier.height(48.dp)) { Text(runtime.t("Reset Order", "क्रम रीसेट")) }
    }
}

// 70. VOCABULARY MASTER
@Composable
private fun VocabularyMasterGame(runtime: GameRuntime, seed: Int) {
    val bank = listOf(
        Triple("Lasting for a very short time", "Ephemeral", listOf("Ephemeral", "Eternal", "Robust", "Static")),
        Triple("Able to adapt easily", "Resilient", listOf("Resilient", "Brittle", "Rigid", "Opaque")),
        Triple("Clear and easy to understand", "Articulate", listOf("Articulate", "Vague", "Silent", "Random")),
        Triple("Present everywhere", "Ubiquitous", listOf("Ubiquitous", "Rare", "Hidden", "Local")),
        Triple("Showing deep insight", "Astute", listOf("Astute", "Careless", "Blunt", "Meek")),
    )
    WordChoiceTemplate(runtime, seed, "Match the Definition", "परिभाषा से शब्द चुनें", bank)
}

@Composable
private fun WordChoiceTemplate(
    runtime: GameRuntime,
    seed: Int,
    titleEn: String,
    titleHi: String,
    bank: List<Triple<String, String, List<String>>>,
) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val item = bank[(round + seed) % bank.size]
    val opts = remember(round, seed) { item.third.shuffled(Random(seed * 17 + round * 13)) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/$total", round.toFloat() / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t(titleEn, titleHi), subtitle = item.first, accent = runtime.game.category.accent)
        OptionButtonGrid(opts) { idx ->
            if (opts[idx] == item.second) { runtime.playCorrect(); correct++; score += 95 }
            else runtime.playIncorrect()
            if (round + 1 >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}
