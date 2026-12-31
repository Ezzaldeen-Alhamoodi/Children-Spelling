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

    @Query("SELECT * FROM completed_stages")
    suspend fun getCompletedStagesSnapshot(): List<CompletedStageEntity>

    @Query("SELECT * FROM completed_stages WHERE stageId = :stageId LIMIT 1")
    suspend fun getCompletedStage(stageId: String): CompletedStageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletedStage(stage: CompletedStageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletedStages(stages: List<CompletedStageEntity>)

    @Query("SELECT * FROM practiced_items")
    fun observePracticedItems(): Flow<List<PracticedItemEntity>>

    @Query("SELECT * FROM practiced_items")
    suspend fun getPracticedItemsSnapshot(): List<PracticedItemEntity>

    @Query("SELECT * FROM practiced_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getPracticedItem(itemId: String): PracticedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPracticedItem(item: PracticedItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPracticedItems(items: List<PracticedItemEntity>)

    @Query("SELECT * FROM review_items ORDER BY addedAt DESC")
    fun observeReviewItems(): Flow<List<ReviewItemEntity>>

    @Query("SELECT * FROM review_items ORDER BY addedAt DESC")
    suspend fun getReviewItemsSnapshot(): List<ReviewItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewItem(item: ReviewItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewItems(items: List<ReviewItemEntity>)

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

    @Query("SELECT * FROM achievements ORDER BY unlockedAt ASC")
    suspend fun getAchievementsSnapshot(): List<AchievementEntity>

    @Query("SELECT * FROM achievements WHERE achievementId = :achievementId LIMIT 1")
    suspend fun getAchievement(achievementId: String): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(achievements: List<AchievementEntity>)

    // Custom School Units & Words
    @Query("SELECT * FROM custom_units ORDER BY createdAt DESC")
    fun observeCustomUnits(): Flow<List<CustomUnitEntity>>

    @Query("SELECT * FROM custom_units ORDER BY createdAt DESC")
    suspend fun getCustomUnitsSnapshot(): List<CustomUnitEntity>

    @Query("SELECT * FROM custom_units WHERE unitId = :unitId LIMIT 1")
    suspend fun getCustomUnit(unitId: String): CustomUnitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomUnit(unit: CustomUnitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomUnits(units: List<CustomUnitEntity>)

    @Query("DELETE FROM custom_units WHERE unitId = :unitId")
    suspend fun deleteCustomUnit(unitId: String)

    @Query("SELECT * FROM custom_words ORDER BY sortOrder ASC, createdAt ASC")
    fun observeAllCustomWords(): Flow<List<CustomWordEntity>>

    @Query("SELECT * FROM custom_words ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAllCustomWordsSnapshot(): List<CustomWordEntity>

    @Query("SELECT * FROM custom_words WHERE unitId = :unitId ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getCustomWordsForUnit(unitId: String): List<CustomWordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomWords(words: List<CustomWordEntity>)

    @Query("DELETE FROM custom_words WHERE unitId = :unitId")
    suspend fun deleteCustomWordsForUnit(unitId: String)

    @Query("DELETE FROM review_items WHERE itemId IN (:itemIds)")
    suspend fun deleteReviewItemsByIds(itemIds: List<String>)

    @Transaction
    suspend fun saveCustomUnitWithWords(unit: CustomUnitEntity, words: List<CustomWordEntity>) {
        upsertCustomUnit(unit)
        deleteCustomWordsForUnit(unit.unitId)
        if (words.isNotEmpty()) {
            upsertCustomWords(words)
        }
    }

    @Transaction
    suspend fun deleteCustomUnitCascade(unitId: String) {
        val wordIds = getCustomWordsForUnit(unitId).map { it.wordId }
        if (wordIds.isNotEmpty()) {
            deleteReviewItemsByIds(wordIds)
        }
        deleteCustomWordsForUnit(unitId)
        deleteCustomUnit(unitId)
    }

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

    @Query("DELETE FROM custom_words")
    suspend fun clearCustomWords()

    @Query("DELETE FROM custom_units")
    suspend fun clearCustomUnits()

    @Transaction
    suspend fun resetAllProgress() {
        clearCompletedStages()
        clearPracticedItems()
        clearReviewItems()
        clearJourneyMeta()
        clearAchievements()
    }

    @Transaction
    suspend fun replaceAllFromBackup(
        meta: JourneyMetaEntity,
        completedStages: List<CompletedStageEntity>,
        practicedItems: List<PracticedItemEntity>,
        reviewItems: List<ReviewItemEntity>,
        achievements: List<AchievementEntity>,
        customUnits: List<CustomUnitEntity>,
        customWords: List<CustomWordEntity>
    ) {
        clearCompletedStages()
        clearPracticedItems()
        clearReviewItems()
        clearJourneyMeta()
        clearAchievements()
        clearCustomWords()
        clearCustomUnits()

        upsertJourneyMeta(meta)
        if (completedStages.isNotEmpty()) upsertCompletedStages(completedStages)
        if (practicedItems.isNotEmpty()) upsertPracticedItems(practicedItems)
        if (reviewItems.isNotEmpty()) upsertReviewItems(reviewItems)
        if (achievements.isNotEmpty()) upsertAchievements(achievements)
        if (customUnits.isNotEmpty()) upsertCustomUnits(customUnits)
        if (customWords.isNotEmpty()) upsertCustomWords(customWords)
    }

    @Transaction
    suspend fun updateStudentNameAtomic(cleanName: String, now: Long = System.currentTimeMillis()) {
        val currentMeta = getJourneyMeta() ?: JourneyMetaEntity()
        upsertJourneyMeta(
            currentMeta.copy(
                schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
                studentName = cleanName,
                updatedAt = now
            )
        )
    }

    @Transaction
    suspend fun purchaseShopItemAtomic(
        item: com.example.data.model.ShopItem,
        now: Long = System.currentTimeMillis()
    ): com.example.data.model.ShopPurchaseResult {
        val currentMeta = getJourneyMeta() ?: JourneyMetaEntity()
        val owned = com.example.data.model.ShopCatalog.parseOwnedIds(currentMeta.ownedShopItemIds)
        if (item.id in owned) {
            return com.example.data.model.ShopPurchaseResult.AlreadyOwned(item)
        }
        val price = item.priceCoins.coerceAtLeast(0)
        if (currentMeta.goldCoins < price) {
            return com.example.data.model.ShopPurchaseResult.InsufficientCoins(
                item = item,
                missingCoins = price - currentMeta.goldCoins
            )
        }
        val remaining = (currentMeta.goldCoins - price).coerceAtLeast(0)
        val updatedOwnedCsv = com.example.data.model.ShopCatalog.serializeOwnedIds(owned + item.id)
        upsertJourneyMeta(
            currentMeta.copy(
                schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
                goldCoins = remaining,
                ownedShopItemIds = updatedOwnedCsv,
                updatedAt = now
            )
        )
        return com.example.data.model.ShopPurchaseResult.Success(
            item = item,
            remainingCoins = remaining
        )
    }

    @Transaction
    suspend fun equipShopItemAtomic(
        item: com.example.data.model.ShopItem,
        now: Long = System.currentTimeMillis()
    ): com.example.data.model.ShopEquipResult {
        val currentMeta = getJourneyMeta() ?: JourneyMetaEntity()
        val owned = com.example.data.model.ShopCatalog.parseOwnedIds(currentMeta.ownedShopItemIds)
        if (item.id !in owned) {
            return com.example.data.model.ShopEquipResult.NotOwned(item)
        }
        val updated = when (item.category) {
            com.example.data.model.ShopCategory.AVATAR -> currentMeta.copy(selectedAvatarId = item.id)
            com.example.data.model.ShopCategory.THEME -> currentMeta.copy(selectedThemeId = item.id)
            com.example.data.model.ShopCategory.TITLE -> currentMeta.copy(selectedTitleId = item.id)
        }
        upsertJourneyMeta(
            updated.copy(
                schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
                updatedAt = now
            )
        )
        return com.example.data.model.ShopEquipResult.Success(item)
    }
}
