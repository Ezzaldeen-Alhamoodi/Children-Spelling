package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM completed_stages")
    fun observeCompletedStages(): Flow<List<CompletedStageEntity>>

    @Query("SELECT * FROM completed_stages WHERE stageId = :stageId LIMIT 1")
    suspend fun getCompletedStage(stageId: String): CompletedStageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletedStage(stage: CompletedStageEntity)

    @Query("SELECT * FROM practiced_items")
    fun observePracticedItems(): Flow<List<PracticedItemEntity>>

    @Query("SELECT * FROM practiced_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getPracticedItem(itemId: String): PracticedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPracticedItem(item: PracticedItemEntity)

    @Query("SELECT * FROM review_items ORDER BY addedAt DESC")
    fun observeReviewItems(): Flow<List<ReviewItemEntity>>

    @Query("SELECT * FROM review_items ORDER BY addedAt DESC")
    suspend fun getReviewItemsSnapshot(): List<ReviewItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewItem(item: ReviewItemEntity)

    @Query("DELETE FROM review_items WHERE itemId = :itemId")
    suspend fun deleteReviewItem(itemId: String)

    @Query("SELECT * FROM journey_meta WHERE id = 1 LIMIT 1")
    fun observeJourneyMeta(): Flow<JourneyMetaEntity?>

    @Query("SELECT * FROM journey_meta WHERE id = 1 LIMIT 1")
    suspend fun getJourneyMeta(): JourneyMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJourneyMeta(meta: JourneyMetaEntity)

    @Query("SELECT * FROM achievements ORDER BY unlockedAt ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE achievementId = :achievementId LIMIT 1")
    suspend fun getAchievement(achievementId: String): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Query("DELETE FROM completed_stages")
    suspend fun clearCompletedStages()

    @Query("DELETE FROM practiced_items")
    suspend fun clearPracticedItems()

    @Query("DELETE FROM review_items")
    suspend fun clearReviewItems()

    @Query("DELETE FROM journey_meta")
    suspend fun clearJourneyMeta()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Transaction
    suspend fun resetAllProgress() {
        clearCompletedStages()
        clearPracticedItems()
        clearReviewItems()
        clearJourneyMeta()
        clearAchievements()
    }
}
