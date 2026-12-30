package com.example.data.local.db

import androidx.room.Entity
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
    val lastPracticedAt: Long = System.currentTimeMillis()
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
    val lastUnitId: String = "U01",
    val lastStageId: String = "U01_S1",
    val totalStars: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unitId: String,
    val title: String,
    val description: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
