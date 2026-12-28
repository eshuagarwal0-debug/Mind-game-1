package com.example.core.data.db

import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val profile: LocalProfileEntity?,
    val scores: List<GameScoreEntity>,
    val bests: List<GameBestEntity>,
    val workouts: List<DailyWorkoutEntity>,
    val achievements: List<AchievementEntity>,
    val favorites: List<FavoriteGameEntity>,
)

object BackupSerializer {

    fun toJson(payload: BackupPayload): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        payload.profile?.let { p ->
            root.put(
                "profile",
                JSONObject()
                    .put("name", p.name)
                    .put("avatarId", p.avatarId)
                    .put("totalXp", p.totalXp)
                    .put("currentStreak", p.currentStreak)
                    .put("longestStreak", p.longestStreak)
                    .put("lastActiveDate", p.lastActiveDate)
                    .put("createdAt", p.createdAt)
            )
        }

        val scoresArr = JSONArray()
        for (s in payload.scores) {
            scoresArr.put(
                JSONObject()
                    .put("gameId", s.gameId)
                    .put("categoryId", s.categoryId)
                    .put("difficultyLevel", s.difficultyLevel)
                    .put("score", s.score)
                    .put("accuracy", s.accuracy.toDouble())
                    .put("avgResponseMs", s.avgResponseMs)
                    .put("durationMs", s.durationMs)
                    .put("completed", s.completed)
                    .put("xpEarned", s.xpEarned)
                    .put("playedAt", s.playedAt)
                    .put("dateKey", s.dateKey)
            )
        }
        root.put("scores", scoresArr)

        val bestsArr = JSONArray()
        for (b in payload.bests) {
            bestsArr.put(
                JSONObject()
                    .put("gameId", b.gameId)
                    .put("categoryId", b.categoryId)
                    .put("bestScore", b.bestScore)
                    .put("bestAccuracy", b.bestAccuracy.toDouble())
                    .put("fastestResponseMs", b.fastestResponseMs)
                    .put("playCount", b.playCount)
                    .put("currentDifficultyLevel", b.currentDifficultyLevel)
                    .put("lastPlayedAt", b.lastPlayedAt)
            )
        }
        root.put("bests", bestsArr)

        val workoutsArr = JSONArray()
        for (w in payload.workouts) {
            workoutsArr.put(
                JSONObject()
                    .put("dateKey", w.dateKey)
                    .put("gameIdsCsv", w.gameIdsCsv)
                    .put("difficultiesCsv", w.difficultiesCsv)
                    .put("completedGameIdsCsv", w.completedGameIdsCsv)
                    .put("bonusClaimed", w.bonusClaimed)
            )
        }
        root.put("workouts", workoutsArr)

        val achArr = JSONArray()
        for (a in payload.achievements) {
            achArr.put(JSONObject().put("id", a.id).put("unlockedAt", a.unlockedAt))
        }
        root.put("achievements", achArr)

        val favArr = JSONArray()
        for (f in payload.favorites) {
            favArr.put(JSONObject().put("gameId", f.gameId).put("addedAt", f.addedAt))
        }
        root.put("favorites", favArr)

        return root.toString(2)
    }

    fun fromJson(json: String): BackupPayload {
        val root = JSONObject(json)
        val profile = root.optJSONObject("profile")?.let { p ->
            LocalProfileEntity(
                id = 1,
                name = p.optString("name", "Explorer"),
                avatarId = p.optInt("avatarId", 0),
                totalXp = p.optInt("totalXp", 0),
                currentStreak = p.optInt("currentStreak", 0),
                longestStreak = p.optInt("longestStreak", 0),
                lastActiveDate = p.optString("lastActiveDate", ""),
                createdAt = p.optLong("createdAt", System.currentTimeMillis()),
            )
        }

        val scores = mutableListOf<GameScoreEntity>()
        root.optJSONArray("scores")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                scores += GameScoreEntity(
                    gameId = o.getInt("gameId"),
                    categoryId = o.getInt("categoryId"),
                    difficultyLevel = o.getInt("difficultyLevel"),
                    score = o.getInt("score"),
                    accuracy = o.getDouble("accuracy").toFloat(),
                    avgResponseMs = o.getLong("avgResponseMs"),
                    durationMs = o.getLong("durationMs"),
                    completed = o.getBoolean("completed"),
                    xpEarned = o.getInt("xpEarned"),
                    playedAt = o.getLong("playedAt"),
                    dateKey = o.getString("dateKey"),
                )
            }
        }

        val bests = mutableListOf<GameBestEntity>()
        root.optJSONArray("bests")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                bests += GameBestEntity(
                    gameId = o.getInt("gameId"),
                    categoryId = o.getInt("categoryId"),
                    bestScore = o.getInt("bestScore"),
                    bestAccuracy = o.getDouble("bestAccuracy").toFloat(),
                    fastestResponseMs = o.getLong("fastestResponseMs"),
                    playCount = o.getInt("playCount"),
                    currentDifficultyLevel = o.getInt("currentDifficultyLevel"),
                    lastPlayedAt = o.getLong("lastPlayedAt"),
                )
            }
        }

        val workouts = mutableListOf<DailyWorkoutEntity>()
        root.optJSONArray("workouts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                workouts += DailyWorkoutEntity(
                    dateKey = o.getString("dateKey"),
                    gameIdsCsv = o.getString("gameIdsCsv"),
                    difficultiesCsv = o.getString("difficultiesCsv"),
                    completedGameIdsCsv = o.optString("completedGameIdsCsv", ""),
                    bonusClaimed = o.optBoolean("bonusClaimed", false),
                )
            }
        }

        val achievements = mutableListOf<AchievementEntity>()
        root.optJSONArray("achievements")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                achievements += AchievementEntity(
                    id = o.getString("id"),
                    unlockedAt = o.getLong("unlockedAt"),
                )
            }
        }

        val favorites = mutableListOf<FavoriteGameEntity>()
        root.optJSONArray("favorites")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                favorites += FavoriteGameEntity(
                    gameId = o.getInt("gameId"),
                    addedAt = o.getLong("addedAt"),
                )
            }
        }

        return BackupPayload(profile, scores, bests, workouts, achievements, favorites)
    }
}
