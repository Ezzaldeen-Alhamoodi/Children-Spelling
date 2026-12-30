package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CompletedStageEntity::class,
        PracticedItemEntity::class,
        ReviewItemEntity::class,
        JourneyMetaEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SpellingDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: SpellingDatabase? = null

        fun getInstance(context: Context): SpellingDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SpellingDatabase::class.java,
                    "rihlat_al_imla_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
