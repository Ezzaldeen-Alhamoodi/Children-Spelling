package com.example.data.backup

import com.example.data.local.db.AchievementEntity
import com.example.data.local.db.CompletedStageEntity
import com.example.data.local.db.CustomUnitEntity
import com.example.data.local.db.CustomWordEntity
import com.example.data.local.db.JourneyMetaEntity
import com.example.data.local.db.PracticedItemEntity
import com.example.data.local.db.ProgressDao
import com.example.data.local.db.ReviewItemEntity

class BackupStorageCoordinator(
    private val progressDao: ProgressDao
) {

    suspend fun exportPayload(): SpellingBackupPayload {
        val meta = progressDao.getJourneyMeta() ?: JourneyMetaEntity()
        val completedStages = progressDao.getCompletedStagesSnapshot()
        val practicedItems = progressDao.getPracticedItemsSnapshot()
        val reviewItems = progressDao.getReviewItemsSnapshot()
        val achievements = progressDao.getAchievementsSnapshot()
        val customUnits = progressDao.getCustomUnitsSnapshot()
        val customWordsByUnit = progressDao.getAllCustomWordsSnapshot().groupBy { it.unitId }

        return SpellingBackupPayload(
            appId = SpellingBackupPayload.EXPECTED_APP_ID,
            schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
            exportedAt = System.currentTimeMillis(),
            totalStars = meta.totalStars,
            goldCoins = meta.goldCoins,
            lastUnitId = meta.lastUnitId,
            lastStageId = meta.lastStageId,
            studentName = meta.studentName,
            selectedAvatarId = meta.selectedAvatarId,
            selectedThemeId = meta.selectedThemeId,
            selectedTitleId = meta.selectedTitleId,
            ownedShopItemIds = com.example.data.model.ShopCatalog.parseOwnedIds(meta.ownedShopItemIds).sorted(),
            completedStages = completedStages.map {
                BackupCompletedStage(
                    stageId = it.stageId,
                    unitId = it.unitId,
                    completedAt = it.completedAt,
                    starsAwarded = it.starsAwarded
                )
            },
            practicedItems = practicedItems.map {
                BackupPracticedItem(
                    itemId = it.itemId,
                    itemType = it.itemType,
                    unitId = it.unitId,
                    stageId = it.stageId,
                    practicedCount = it.practicedCount,
                    lastPracticedAt = it.lastPracticedAt,
                    assessmentStatus = it.assessmentStatus,
                    lastPracticeMode = it.lastPracticeMode
                )
            },
            reviewItems = reviewItems.map {
                BackupReviewItem(
                    itemId = it.itemId,
                    itemType = it.itemType,
                    addedAt = it.addedAt
                )
            },
            achievements = achievements.map {
                BackupAchievement(
                    achievementId = it.achievementId,
                    unitId = it.unitId,
                    title = it.title,
                    description = it.description,
                    unlockedAt = it.unlockedAt
                )
            },
            customUnits = customUnits.map { unit ->
                val words = customWordsByUnit[unit.unitId].orEmpty()
                BackupCustomUnit(
                    unitId = unit.unitId,
                    title = unit.title,
                    createdAt = unit.createdAt,
                    words = words.map { w ->
                        BackupCustomWord(
                            wordId = w.wordId,
                            word = w.word,
                            displayWord = w.displayWord,
                            ruleHint = w.ruleHint,
                            highlightPart = w.highlightPart,
                            sortOrder = w.sortOrder,
                            createdAt = w.createdAt
                        )
                    }
                )
            }
        )
    }

    suspend fun restorePayload(payload: SpellingBackupPayload, mode: BackupRestoreMode) {
        val incomingStages = payload.completedStages.map {
            CompletedStageEntity(
                stageId = it.stageId,
                unitId = it.unitId,
                completedAt = it.completedAt,
                starsAwarded = it.starsAwarded
            )
        }
        val incomingPracticed = payload.practicedItems.map {
            PracticedItemEntity(
                itemId = it.itemId,
                itemType = it.itemType,
                unitId = it.unitId,
                stageId = it.stageId,
                practicedCount = it.practicedCount,
                lastPracticedAt = it.lastPracticedAt,
                assessmentStatus = it.assessmentStatus,
                lastPracticeMode = it.lastPracticeMode
            )
        }
        val incomingReviews = payload.reviewItems.map {
            ReviewItemEntity(
                itemId = it.itemId,
                itemType = it.itemType,
                addedAt = it.addedAt
            )
        }
        val incomingAchievements = payload.achievements.map {
            AchievementEntity(
                achievementId = it.achievementId,
                unitId = it.unitId,
                title = it.title,
                description = it.description,
                unlockedAt = it.unlockedAt
            )
        }
        val incomingCustomUnits = payload.customUnits.map {
            CustomUnitEntity(
                unitId = it.unitId,
                title = it.title.trim(),
                createdAt = it.createdAt
            )
        }
        val incomingCustomWords = payload.customUnits.flatMap { unit ->
            unit.words.mapIndexed { index, w ->
                val cleanWord = w.word.trim()
                val cleanDisplay = w.displayWord.trim().ifBlank { cleanWord }
                CustomWordEntity(
                    wordId = w.wordId,
                    unitId = unit.unitId,
                    word = cleanWord,
                    displayWord = cleanDisplay,
                    ruleHint = w.ruleHint?.trim()?.takeIf { it.isNotBlank() },
                    highlightPart = w.highlightPart?.trim()?.takeIf { it.isNotBlank() },
                    customAudioPath = null, // Device-local audio stays private; Arabic TTS fallback plays seamlessly
                    sortOrder = if (w.sortOrder > 0) w.sortOrder else index,
                    createdAt = w.createdAt
                )
            }
        }

        when (mode) {
            BackupRestoreMode.OVERWRITE -> {
                val existingMeta = progressDao.getJourneyMeta()
                val restoredOwned = com.example.data.model.ShopCatalog.serializeOwnedIds(
                    payload.ownedShopItemIds.toSet()
                )
                val restoredOwnedSet = com.example.data.model.ShopCatalog.parseOwnedIds(restoredOwned)
                val restoredMeta = JourneyMetaEntity(
                    id = 1,
                    schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
                    lastUnitId = payload.lastUnitId.ifBlank { "U01" },
                    lastStageId = payload.lastStageId.ifBlank { "U01_S1" },
                    totalStars = maxOf(payload.totalStars, incomingStages.sumOf { it.starsAwarded }),
                    updatedAt = System.currentTimeMillis(),
                    goldCoins = maxOf(0, payload.goldCoins),
                    celebrationAudioEnabled = existingMeta?.celebrationAudioEnabled ?: true,
                    studentName = com.example.data.model.ShopCatalog.sanitizeStudentName(payload.studentName),
                    selectedAvatarId = payload.selectedAvatarId.takeIf { it in restoredOwnedSet }
                        ?: com.example.data.model.ShopCatalog.DEFAULT_AVATAR_ID,
                    selectedThemeId = payload.selectedThemeId.takeIf { it in restoredOwnedSet }
                        ?: com.example.data.model.ShopCatalog.DEFAULT_THEME_ID,
                    selectedTitleId = payload.selectedTitleId.takeIf { it in restoredOwnedSet }
                        ?: com.example.data.model.ShopCatalog.DEFAULT_TITLE_ID,
                    ownedShopItemIds = restoredOwned
                )
                progressDao.replaceAllFromBackup(
                    meta = restoredMeta,
                    completedStages = incomingStages,
                    practicedItems = incomingPracticed,
                    reviewItems = incomingReviews,
                    achievements = incomingAchievements,
                    customUnits = incomingCustomUnits,
                    customWords = incomingCustomWords
                )
            }

            BackupRestoreMode.MERGE -> {
                val existingStagesById = progressDao.getCompletedStagesSnapshot().associateBy { it.stageId }
                val mergedStages = LinkedHashMap<String, CompletedStageEntity>(existingStagesById)
                for (stage in incomingStages) {
                    mergedStages.putIfAbsent(stage.stageId, stage)
                }

                val existingPracticedById = progressDao.getPracticedItemsSnapshot().associateBy { it.itemId }
                val mergedPracticed = LinkedHashMap<String, PracticedItemEntity>(existingPracticedById)
                for (item in incomingPracticed) {
                    val current = mergedPracticed[item.itemId]
                    if (current == null || item.lastPracticedAt >= current.lastPracticedAt) {
                        mergedPracticed[item.itemId] = item.copy(
                            practicedCount = maxOf(current?.practicedCount ?: 0, item.practicedCount)
                        )
                    }
                }

                val existingReviewsById = progressDao.getReviewItemsSnapshot().associateBy { it.itemId }
                val mergedReviews = LinkedHashMap<String, ReviewItemEntity>(existingReviewsById)
                for (review in incomingReviews) {
                    mergedReviews.putIfAbsent(review.itemId, review)
                }

                val existingAchievementsById = progressDao.getAchievementsSnapshot().associateBy { it.achievementId }
                val mergedAchievements = LinkedHashMap<String, AchievementEntity>(existingAchievementsById)
                for (ach in incomingAchievements) {
                    mergedAchievements.putIfAbsent(ach.achievementId, ach)
                }

                val existingCustomWordsById = progressDao.getAllCustomWordsSnapshot().associateBy { it.wordId }
                val mergedCustomWords = incomingCustomWords.map { word ->
                    // Preserve any existing device-local voice recording if the same custom word already exists
                    val existingAudio = existingCustomWordsById[word.wordId]?.customAudioPath
                    if (!existingAudio.isNullOrBlank()) word.copy(customAudioPath = existingAudio) else word
                }

                val currentMeta = progressDao.getJourneyMeta() ?: JourneyMetaEntity()
                val mergedStars = maxOf(
                    currentMeta.totalStars,
                    payload.totalStars,
                    mergedStages.values.sumOf { it.starsAwarded }
                )

                val mergedOwnedSet = com.example.data.model.ShopCatalog.parseOwnedIds(currentMeta.ownedShopItemIds) +
                    com.example.data.model.ShopCatalog.parseOwnedIds(payload.ownedShopItemIds.joinToString(","))
                val mergedName = currentMeta.studentName.ifBlank {
                    com.example.data.model.ShopCatalog.sanitizeStudentName(payload.studentName)
                }

                progressDao.upsertJourneyMeta(
                    currentMeta.copy(
                        schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
                        totalStars = mergedStars,
                        goldCoins = maxOf(currentMeta.goldCoins, payload.goldCoins),
                        studentName = mergedName,
                        ownedShopItemIds = com.example.data.model.ShopCatalog.serializeOwnedIds(mergedOwnedSet),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                if (mergedStages.isNotEmpty()) progressDao.upsertCompletedStages(mergedStages.values.toList())
                if (mergedPracticed.isNotEmpty()) progressDao.upsertPracticedItems(mergedPracticed.values.toList())
                if (mergedReviews.isNotEmpty()) progressDao.upsertReviewItems(mergedReviews.values.toList())
                if (mergedAchievements.isNotEmpty()) progressDao.upsertAchievements(mergedAchievements.values.toList())
                if (incomingCustomUnits.isNotEmpty()) progressDao.upsertCustomUnits(incomingCustomUnits)
                if (mergedCustomWords.isNotEmpty()) progressDao.upsertCustomWords(mergedCustomWords)
            }
        }
    }
}
