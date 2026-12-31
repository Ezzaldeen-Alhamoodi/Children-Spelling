package com.example.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "completed_stages")
data class CompletedStageEntity(
    @PrimaryKey val stageId: String,
    val unitId: String,
    val completedAt: Long = System.currentTimeMillis(),
    val starsAwarded: Int = 1
)

@Entity(tableName = "practiced_items")
data class PracticedItemEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "WORD" or "SENTENCE"
    val unitId: String,
    val stageId: String,
    val practicedCount: Int = 1,
    val lastPracticedAt: Long = System.currentTimeMillis(),
    val assessmentStatus: String = "MASTERED", // "MASTERED", "MISTAKE", or "NEEDS_REVIEW"
    val lastPracticeMode: String = "NOTEBOOK" // "NOTEBOOK" or "KEYBOARD"
)

@Entity(tableName = "review_items")
data class ReviewItemEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "WORD" or "SENTENCE"
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journey_meta")
data class JourneyMetaEntity(
    @PrimaryKey val id: Int = 1,
    val schemaVersion: Int = CURRENT_PROGRESS_SCHEMA_VERSION,
    val lastUnitId: String = "U01",
    val lastStageId: String = "U01_S1",
    val totalStars: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
    val goldCoins: Int = 0,
    val dailyGoalDate: String = "",
    val dailyLessonsCompleted: Int = 0,
    val dailyGoalTarget: Int = DEFAULT_DAILY_GOAL_TARGET,
    val dailyGoalBonusClaimed: Boolean = false,
    val celebrationAudioEnabled: Boolean = true,
    val studentName: String = "",
    val selectedAvatarId: String = com.example.data.model.ShopCatalog.DEFAULT_AVATAR_ID,
    val selectedThemeId: String = com.example.data.model.ShopCatalog.DEFAULT_THEME_ID,
    val selectedTitleId: String = com.example.data.model.ShopCatalog.DEFAULT_TITLE_ID,
    val ownedShopItemIds: String = com.example.data.model.ShopCatalog.STARTER_OWNED_IDS_CSV
) {
    companion object {
        const val CURRENT_PROGRESS_SCHEMA_VERSION = 6
        const val DEFAULT_DAILY_GOAL_TARGET = 2
        const val COINS_PER_CORRECT_ANSWER = 5
        const val COINS_PER_STAGE_COMPLETION = 20
        const val COINS_PER_DAILY_GOAL_BONUS = 30
    }
}

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unitId: String,
    val title: String,
    val description: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_units")
data class CustomUnitEntity(
    @PrimaryKey val unitId: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "custom_words",
    indices = [Index(value = ["unitId"])]
)
data class CustomWordEntity(
    @PrimaryKey val wordId: String,
    val unitId: String,
    val word: String,
    val displayWord: String,
    val ruleHint: String? = null,
    val highlightPart: String? = null,
    val customAudioPath: String? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
