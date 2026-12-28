package com.example.core.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LocalProfileEntity::class,
        GameScoreEntity::class,
        GameBestEntity::class,
        DailyWorkoutEntity::class,
        AchievementEntity::class,
        FavoriteGameEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class MindVerseDatabase : RoomDatabase() {
    abstract fun mindVerseDao(): MindVerseDao

    companion object {
        @Volatile
        private var INSTANCE: MindVerseDatabase? = null

        fun getInstance(context: Context): MindVerseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MindVerseDatabase::class.java,
                    "mindverse_offline.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
