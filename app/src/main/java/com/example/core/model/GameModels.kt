package com.example.core.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class Difficulty(val level: Int, val labelEn: String, val labelHi: String, val xpMultiplier: Double) {
    EASY(1, "Easy", "आसान", 1.0),
    MEDIUM(2, "Medium", "मध्यम", 1.35),
    HARD(3, "Hard", "कठिन", 1.75),
    EXPERT(4, "Expert", "विशेषज्ञ", 2.25);

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) labelHi else labelEn

    companion object {
        fun fromLevel(level: Int): Difficulty = entries.firstOrNull { it.level == level } ?: EASY
    }
}

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class ThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String): ThemeMode = entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class GameCategory(
    val id: Int,
    val titleEn: String,
    val titleHi: String,
    val accent: Color,
    val descriptionEn: String,
    val descriptionHi: String,
) {
    MEMORY(1, "Memory & Recall", "स्मृति और याददाश्त", CatMemory, "Strengthen short-term and working recall", "अल्पकालिक और कार्यशील स्मृति को मजबूत करें"),
    LOGIC(2, "Logic & Reasoning", "तर्क और विवेक", CatLogic, "Deductive puzzles and structured thinking", "तार्किक पहेलियाँ और व्यवस्थित सोच"),
    FOCUS(3, "Focus & Attention", "एकाग्रता और ध्यान", CatFocus, "Selective tracking and distraction control", "चयनात्मक ध्यान और विकर्षण नियंत्रण"),
    MATH(4, "Mathematics", "गणित", CatMath, "Rapid arithmetic and numerical agility", "तेज अंकगणित और संख्यात्मक दक्षता"),
    SPEED(5, "Speed & Reaction", "गति और प्रतिक्रिया", CatSpeed, "Milliseconds reflexes and quick decisions", "तेज प्रतिक्रिया और त्वरित निर्णय"),
    PATTERN(6, "Pattern Recognition", "पैटर्न पहचान", CatPattern, "Spot hidden rules and visual progressions", "छिपे हुए नियम और दृश्य पैटर्न पहचानें"),
    LANGUAGE(7, "Language & Vocabulary", "भाषा और शब्दावली", CatLanguage, "Word mastery in English and Hindi", "अंग्रेजी और हिन्दी में शब्द कौशल"),
    SPATIAL(8, "Spatial Intelligence", "स्थानिक बुद्धि", CatSpatial, "Rotation, folding, mazes and geometry", "घूर्णन, ज्यामिति और भूलभुलैया"),
    MULTITASK(9, "Multitasking", "मल्टीटास्किंग", CatMultitask, "Split attention and dual working memory", "दोहरा कार्य और कार्यशील स्मृति"),
    STRATEGY(10, "Strategy & Planning", "रणनीति और योजना", CatStrategy, "Optimize moves, routes and tactics", "चाल, मार्ग और रणनीति का अनुकूलन");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) titleHi else titleEn
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) descriptionHi else descriptionEn

    companion object {
        fun fromId(id: Int): GameCategory = entries.firstOrNull { it.id == id } ?: MEMORY
    }
}

data class GameDefinition(
    val id: Int,
    val category: GameCategory,
    val titleEn: String,
    val titleHi: String,
    val instructionsEn: String,
    val instructionsHi: String,
    val shortTagEn: String,
    val shortTagHi: String,
    val timed: Boolean = true,
    val usesAudio: Boolean = false,
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) titleHi else titleEn
    fun instructions(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) instructionsHi else instructionsEn
    fun shortTag(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) shortTagHi else shortTagEn
}

data class GameSessionResult(
    val gameId: Int,
    val categoryId: Int,
    val difficulty: Difficulty,
    val score: Int,
    val accuracy: Float, // 0f..1f
    val avgResponseMs: Long,
    val durationMs: Long,
    val completed: Boolean,
    val xpEarned: Int = 0,
    val isNewBest: Boolean = false,
    val recommendedNextDifficulty: Difficulty = difficulty,
    val unlockedAchievementIds: List<String> = emptyList(),
)

data class CategoryStats(
    val category: GameCategory,
    val gamesPlayed: Int = 0,
    val avgAccuracy: Float = 0f,
    val avgResponseMs: Long = 0L,
    val totalScore: Long = 0L,
    val bestScore: Int = 0,
    val uniqueGamesPlayed: Int = 0,
)

data class DailyPoint(
    val dayLabel: String,
    val dateKey: String,
    val gamesPlayed: Int,
    val avgAccuracy: Float,
    val totalXp: Int,
)

data class AchievementDef(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val xpBonus: Int,
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) titleHi else titleEn
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) descriptionHi else descriptionEn
}

data class DailyWorkoutItem(
    val gameId: Int,
    val recommendedDifficulty: Difficulty,
    val completed: Boolean,
)

data class PlayerAvatar(val id: Int, val symbol: String, val labelEn: String)
