package com.example

import android.app.Application
import com.example.core.audio.OfflineAudioEngine
import com.example.core.data.db.MindVerseDatabase
import com.example.core.data.prefs.UserPreferencesStore
import com.example.core.data.repository.MindVerseRepository

class MindVerseApplication : Application() {
    lateinit var repository: MindVerseRepository
        private set
    lateinit var audioEngine: OfflineAudioEngine
        private set

    override fun onCreate() {
        super.onCreate()
        val db = MindVerseDatabase.getInstance(this)
        val prefs = UserPreferencesStore(this)
        repository = MindVerseRepository(db.mindVerseDao(), prefs)
        audioEngine = OfflineAudioEngine(this)
    }
}
