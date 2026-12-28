package com.example.core.engine

import com.example.core.data.db.GameScoreEntity
import com.example.core.model.AchievementDef
import kotlin.math.floor
import kotlin.math.sqrt

object GamificationEngine {

    val allAchievements: List<AchievementDef> = listOf(
        AchievementDef("first_step", "First Spark", "पहली चिंगारी", "Complete your first brain game.", "अपना पहला ब्रेन गेम पूरा करें।", 50),
        AchievementDef("ten_sessions", "Warming Up", "लगातार अभ्यास", "Complete 10 total game sessions.", "कुल 10 गेम सत्र पूरे करें।", 100),
        AchievementDef("fifty_sessions", "Dedicated Mind", "समर्पित मस्तिष्क", "Complete 50 total game sessions.", "कुल 50 गेम सत्र पूरे करें।", 250),
        AchievementDef("ten_unique", "Explorer", "अन्वेषक", "Try 10 different games.", "10 अलग-अलग गेम आज़माएँ।", 120),
        AchievementDef("twenty_five_unique", "Polymath", "बहुज्ञ", "Try 25 different games.", "25 अलग-अलग गेम आज़माएँ।", 250),
        AchievementDef("fifty_unique", "Master Collector", "महान संग्राहक", "Try 50 different games.", "50 अलग-अलग गेम आज़माएँ।", 400),
        AchievementDef("all_categories", "Balanced Core", "संतुलित केंद्र", "Play at least one game in all 10 categories.", "सभी 10 श्रेणियों में कम से कम एक गेम खेलें।", 300),
        AchievementDef("perfect_score", "Precision", "पूर्ण सटीकता", "Finish a game with 100% accuracy.", "100% सटीकता के साथ एक गेम पूरा करें।", 100),
        AchievementDef("expert_clear", "Grandmaster", "ग्रैंडमास्टर", "Complete any game on Expert difficulty.", "विशेषज्ञ स्तर पर कोई भी गेम पूरा करें।", 180),
        AchievementDef("streak_3", "3-Day Rhythm", "3-दिन की लय", "Reach a 3-day training streak.", "3 दिनों की लगातार स्ट्रीक बनाएँ।", 100),
        AchievementDef("streak_7", "Weekly Habit", "साप्ताहिक आदत", "Reach a 7-day training streak.", "7 दिनों की लगातार स्ट्रीक बनाएँ।", 250),
        AchievementDef("streak_30", "Iron Focus", "अटूट एकाग्रता", "Reach a 30-day training streak.", "30 दिनों की लगातार स्ट्रीक बनाएँ।", 600),
        AchievementDef("daily_done", "Daily Finisher", "दैनिक विजेता", "Complete your first Daily Workout.", "अपना पहला दैनिक अभ्यास पूरा करें।", 150),
        AchievementDef("xp_1000", "Momentum", "गति प्राप्त", "Earn 1,000 total XP.", "कुल 1,000 XP अर्जित करें।", 120),
        AchievementDef("xp_5000", "MindVerse Veteran", "अनुभवी खिलाड़ी", "Earn 5,000 total XP.", "कुल 5,000 XP अर्जित करें।", 350),
        AchievementDef("speed_demon", "Lightning Reflex", "बिजली सी गति", "Average under 800 ms in a Speed game.", "स्पीड गेम में औसत 800 ms से कम समय लें।", 140),
    )

    fun levelFromXp(totalXp: Int): Int {
        // Smooth progressive curve: L1 at 0, L2 at 150, L3 at 400, ...
        return (1 + floor(sqrt(totalXp.coerceAtLeast(0) / 120.0)).toInt()).coerceAtLeast(1)
    }

    fun xpForLevel(level: Int): Int {
        val l = (level - 1).coerceAtLeast(0)
        return l * l * 120
    }

    fun levelProgress(totalXp: Int): Float {
        val lvl = levelFromXp(totalXp)
        val start = xpForLevel(lvl)
        val end = xpForLevel(lvl + 1)
        val span = (end - start).coerceAtLeast(1)
        return ((totalXp - start).toFloat() / span).coerceIn(0f, 1f)
    }

    fun evaluateNewUnlocks(
        alreadyUnlocked: Set<String>,
        allScores: List<GameScoreEntity>,
        currentStreak: Int,
        totalXp: Int,
        dailyWorkoutJustCompleted: Boolean,
    ): List<AchievementDef> {
        val newly = mutableListOf<AchievementDef>()
        val uniqueGames = allScores.map { it.gameId }.toSet().size
        val uniqueCats = allScores.map { it.categoryId }.toSet().size
        val hasPerfect = allScores.any { it.accuracy >= 0.999f && it.completed }
        val hasExpert = allScores.any { it.difficultyLevel >= 4 && it.completed }
        val hasFastSpeed = allScores.any { it.categoryId == 5 && it.avgResponseMs in 1..799L && it.accuracy >= 0.7f }

        fun check(id: String, condition: Boolean) {
            if (condition && id !in alreadyUnlocked) {
                allAchievements.firstOrNull { it.id == id }?.let(newly::add)
            }
        }

        check("first_step", allScores.isNotEmpty())
        check("ten_sessions", allScores.size >= 10)
        check("fifty_sessions", allScores.size >= 50)
        check("ten_unique", uniqueGames >= 10)
        check("twenty_five_unique", uniqueGames >= 25)
        check("fifty_unique", uniqueGames >= 50)
        check("all_categories", uniqueCats >= 10)
        check("perfect_score", hasPerfect)
        check("expert_clear", hasExpert)
        check("streak_3", currentStreak >= 3)
        check("streak_7", currentStreak >= 7)
        check("streak_30", currentStreak >= 30)
        check("daily_done", dailyWorkoutJustCompleted)
        check("xp_1000", totalXp >= 1000)
        check("xp_5000", totalXp >= 5000)
        check("speed_demon", hasFastSpeed)

        return newly
    }
}
