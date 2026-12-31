package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CompletedStageEntity::class,
        PracticedItemEntity::class,
        ReviewItemEntity::class,
        JourneyMetaEntity::class,
        AchievementEntity::class,
        CustomUnitEntity::class,
        CustomWordEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class SpellingDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        const val DB_NAME = "rihlat_al_imla_db"

        /**
         * Safe non-destructive migration from Room v1 to v2 adding schemaVersion = 1
         * to journey_meta without losing saved child progress.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN schemaVersion INTEGER NOT NULL DEFAULT 1"
                )
            }
        }

        /**
         * Safe non-destructive migration from Room v2 to v3 adding self-assessment status
         * to practiced_items and bumping journey_meta.schemaVersion to 2 while preserving
         * all stars, completed stages, achievements, and review items.
         */
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE practiced_items ADD COLUMN assessmentStatus TEXT NOT NULL DEFAULT 'MASTERED'"
                )
                db.execSQL(
                    "UPDATE journey_meta SET schemaVersion = 2 WHERE id = 1"
                )
            }
        }

        /**
         * Safe non-destructive migration from Room v3 to v4 adding custom_units and custom_words
         * tables for weekly school dictation units and bumping journey_meta.schemaVersion to 3.
         */
        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_units` (
                        `unitId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`unitId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_words` (
                        `wordId` TEXT NOT NULL,
                        `unitId` TEXT NOT NULL,
                        `word` TEXT NOT NULL,
                        `displayWord` TEXT NOT NULL,
                        `ruleHint` TEXT,
                        `highlightPart` TEXT,
                        `customAudioPath` TEXT,
                        `sortOrder` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`wordId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_custom_words_unitId` ON `custom_words` (`unitId`)"
                )
                db.execSQL(
                    "UPDATE journey_meta SET schemaVersion = 3 WHERE id = 1"
                )
            }
        }

        /**
         * Safe non-destructive migration from Room v4 to v5 adding lastPracticeMode
         * ('NOTEBOOK' default) to practiced_items and bumping journey_meta.schemaVersion to 4.
         */
        val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE practiced_items ADD COLUMN lastPracticeMode TEXT NOT NULL DEFAULT 'NOTEBOOK'"
                )
                db.execSQL(
                    "UPDATE journey_meta SET schemaVersion = 4 WHERE id = 1"
                )
            }
        }

        /**
         * Safe non-destructive migration from Room v5 to v6 adding Gold Coins economy,
         * Daily Goal tracking, and celebration audio toggle to journey_meta while bumping
         * journey_meta.schemaVersion to 5 and preserving all existing progress.
         */
        val MIGRATION_5_6: Migration = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN goldCoins INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN dailyGoalDate TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN dailyLessonsCompleted INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN dailyGoalTarget INTEGER NOT NULL DEFAULT 2"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN dailyGoalBonusClaimed INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN celebrationAudioEnabled INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "UPDATE journey_meta SET schemaVersion = 5 WHERE id = 1"
                )
            }
        }

        /**
         * Safe non-destructive migration from Room v6 to v7 adding Student Profile
         * (studentName) and Genius Shop fields (selectedAvatarId, selectedThemeId,
         * selectedTitleId, ownedShopItemIds) to journey_meta while bumping schemaVersion to 6
         * and preserving all existing progress, stars, gold coins, and daily goal data.
         */
        val MIGRATION_6_7: Migration = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN studentName TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN selectedAvatarId TEXT NOT NULL DEFAULT 'avatar_little_genius'"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN selectedThemeId TEXT NOT NULL DEFAULT 'theme_bright_morning'"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN selectedTitleId TEXT NOT NULL DEFAULT 'title_spelling_hero'"
                )
                db.execSQL(
                    "ALTER TABLE journey_meta ADD COLUMN ownedShopItemIds TEXT NOT NULL DEFAULT 'avatar_little_genius,theme_bright_morning,title_spelling_hero'"
                )
                db.execSQL(
                    "UPDATE journey_meta SET schemaVersion = 6 WHERE id = 1"
                )
            }
        }

        @Volatile
        private var INSTANCE: SpellingDatabase? = null

        fun getInstance(context: Context): SpellingDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SpellingDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }

        internal fun resetInstanceForTests() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }
    }
}
