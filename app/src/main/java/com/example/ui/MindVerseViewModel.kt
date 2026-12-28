package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.audio.OfflineAudioEngine
import com.example.core.data.db.DailyWorkoutEntity
import com.example.core.data.db.GameBestEntity
import com.example.core.data.db.GameScoreEntity
import com.example.core.data.db.LocalProfileEntity
import com.example.core.data.prefs.UserSettings
import com.example.core.data.repository.MindVerseRepository
import com.example.core.engine.DailyWorkoutGenerator
import com.example.core.engine.GamificationEngine
import com.example.core.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MindVerseUiState(
    val profile: LocalProfileEntity = LocalProfileEntity(),
    val settings: UserSettings = UserSettings(),
    val allScores: List<GameScoreEntity> = emptyList(),
    val bests: Map<Int, GameBestEntity> = emptyMap(),
    val favorites: Set<Int> = emptySet(),
    val unlockedAchievements: Set<String> = emptySet(),
    val todayWorkout: DailyWorkoutEntity? = null,
    val level: Int = 1,
    val levelProgress: Float = 0f,
    val workoutItems: List<DailyWorkoutItem> = emptyList(),
    val categoryStats: List<CategoryStats> = emptyList(),
    val dailyTrend: List<DailyPoint> = emptyList(),
    val weeklyPlays: Int = 0,
    val activeDaysCount: Int = 0,
    val overallAccuracy: Float = 0f,
    val overallAvgPaceMs: Long = 0L,
    val recentlyPlayedIds: List<Int> = emptyList(),
    val dailyChallengeGameId: Int = 1,
)

class MindVerseViewModel(
    private val repository: MindVerseRepository,
    val audio: OfflineAudioEngine,
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val uiState: StateFlow<MindVerseUiState> = combine(
        repository.profileFlow,
        repository.settingsFlow,
        repository.allScoresFlow,
        repository.allBestsFlow,
        combine(
            repository.favoritesFlow,
            repository.achievementsFlow,
            repository.observeTodayWorkout(),
        ) { favs, achs, workout -> Triple(favs, achs, workout) }
    ) { profile, settings, scores, bests, extra ->
        val (favs, achs, workout) = extra
        // Sync audio settings immediately
        audio.soundEnabled = settings.soundEnabled
        audio.hapticsEnabled = settings.hapticsEnabled
        if (audio.musicEnabled != settings.musicEnabled) {
            audio.updateMusic(settings.musicEnabled)
        }

        val todayKey = DailyWorkoutGenerator.todayDateKey()
        val workoutItems = buildWorkoutItems(workout)
        val catStats = computeCategoryStats(scores, bests)
        val trend = computeDailyTrend(scores, days = 7)
        val weekKeys = (0..6).map { DailyWorkoutGenerator.dateKeyDaysAgo(it) }.toSet()
        val weeklyPlays = scores.count { it.dateKey in weekKeys }
        val activeDays = scores.map { it.dateKey }.toSet().size
        val overallAcc = if (scores.isEmpty()) 0f else scores.map { it.accuracy }.average().toFloat()
        val paceScores = scores.filter { it.avgResponseMs > 0L }
        val overallPace = if (paceScores.isEmpty()) 0L else paceScores.map { it.avgResponseMs }.average().toLong()
        val recentIds = scores.map { it.gameId }.distinct().take(10)

        MindVerseUiState(
            profile = profile,
            settings = settings,
            allScores = scores,
            bests = bests,
            favorites = favs,
            unlockedAchievements = achs,
            todayWorkout = workout,
            level = GamificationEngine.levelFromXp(profile.totalXp),
            levelProgress = GamificationEngine.levelProgress(profile.totalXp),
            workoutItems = workoutItems,
            categoryStats = catStats,
            dailyTrend = trend,
            weeklyPlays = weeklyPlays,
            activeDaysCount = activeDays,
            overallAccuracy = overallAcc,
            overallAvgPaceMs = overallPace,
            recentlyPlayedIds = recentIds,
            dailyChallengeGameId = DailyWorkoutGenerator.dailyChallengeGameId(todayKey),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MindVerseUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureTodayWorkout()
        }
    }

    fun observeGameHistory(gameId: Int): Flow<List<GameScoreEntity>> = repository.observeGameHistory(gameId)

    suspend fun recordSession(result: GameSessionResult): GameSessionResult = repository.recordSession(result)

    fun toggleFavorite(gameId: Int) {
        viewModelScope.launch {
            val isFav = gameId in uiState.value.favorites
            repository.toggleFavorite(gameId, isFav)
        }
    }

    fun updateProfile(name: String, avatarId: Int) {
        viewModelScope.launch { repository.updateProfile(name, avatarId) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(lang) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setMusicEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String, successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            try {
                repository.importBackupJson(json)
                repository.ensureTodayWorkout()
                _statusMessage.value = successMsg
            } catch (_: Throwable) {
                _statusMessage.value = errorMsg
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            repository.ensureTodayWorkout()
        }
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun consumeMessage() {
        _statusMessage.value = null
    }

    private fun buildWorkoutItems(workout: DailyWorkoutEntity?): List<DailyWorkoutItem> {
        if (workout == null) return emptyList()
        val ids = workout.gameIdsCsv.split(",").mapNotNull { it.toIntOrNull() }
        val diffs = workout.difficultiesCsv.split(",").mapNotNull { it.toIntOrNull() }
        val completed = workout.completedGameIdsCsv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        return ids.mapIndexed { idx, id ->
            DailyWorkoutItem(
                gameId = id,
                recommendedDifficulty = Difficulty.fromLevel(diffs.getOrElse(idx) { 1 }),
                completed = id in completed,
            )
        }
    }

    private fun computeCategoryStats(
        scores: List<GameScoreEntity>,
        bests: Map<Int, GameBestEntity>,
    ): List<CategoryStats> {
        val byCat = scores.groupBy { it.categoryId }
        return GameCategory.entries.map { cat ->
            val list = byCat[cat.id].orEmpty()
            val paceList = list.filter { it.avgResponseMs > 0L }
            val unique = bests.values.count { it.categoryId == cat.id }
            CategoryStats(
                category = cat,
                gamesPlayed = list.size,
                avgAccuracy = if (list.isEmpty()) 0f else list.map { it.accuracy }.average().toFloat(),
                avgResponseMs = if (paceList.isEmpty()) 0L else paceList.map { it.avgResponseMs }.average().toLong(),
                totalScore = list.sumOf { it.score.toLong() },
                bestScore = list.maxOfOrNull { it.score } ?: 0,
                uniqueGamesPlayed = unique,
            )
        }
    }

    private fun computeDailyTrend(scores: List<GameScoreEntity>, days: Int): List<DailyPoint> {
        val byDate = scores.groupBy { it.dateKey }
        return (days - 1 downTo 0).map { ago ->
            val key = DailyWorkoutGenerator.dateKeyDaysAgo(ago)
            val list = byDate[key].orEmpty()
            DailyPoint(
                dayLabel = DailyWorkoutGenerator.dayShortLabel(ago),
                dateKey = key,
                gamesPlayed = list.size,
                avgAccuracy = if (list.isEmpty()) 0f else list.map { it.accuracy }.average().toFloat(),
                totalXp = list.sumOf { it.xpEarned },
            )
        }
    }

    class Factory(
        private val repository: MindVerseRepository,
        private val audio: OfflineAudioEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MindVerseViewModel(repository, audio) as T
        }
    }
}
