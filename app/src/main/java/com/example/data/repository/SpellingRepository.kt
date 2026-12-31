package com.example.data.repository

import com.example.data.backup.BackupRestoreMode
import com.example.data.backup.BackupStorageCoordinator
import com.example.data.backup.SpellingBackupPayload
import com.example.data.local.CurriculumLoader
import com.example.data.local.db.AchievementEntity
import com.example.data.local.db.CompletedStageEntity
import com.example.data.local.db.CustomUnitEntity
import com.example.data.local.db.CustomWordEntity
import com.example.data.local.db.JourneyMetaEntity
import com.example.data.local.db.PracticedItemEntity
import com.example.data.local.db.ProgressDao
import com.example.data.local.db.ReviewItemEntity
import com.example.data.model.CurriculumData
import com.example.data.model.LevelInfo
import com.example.data.model.LevelStatus
import com.example.data.model.PracticeInputMode
import com.example.data.model.PracticeItem
import com.example.data.model.PracticeItemType
import com.example.data.model.SelfAssessmentStatus
import com.example.data.model.SentenceItem
import com.example.data.model.ShopCatalog
import com.example.data.model.ShopEquipResult
import com.example.data.model.ShopItem
import com.example.data.model.ShopPurchaseResult
import com.example.data.model.StageInfo
import com.example.data.model.StageStatus
import com.example.data.model.StageType
import com.example.data.model.SubjectData
import com.example.data.model.SubjectInfo
import com.example.data.model.SubjectTierInfo
import com.example.data.model.UnitInfo
import com.example.data.model.UnitStatus
import com.example.data.model.WordItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar
import java.util.Locale
import java.util.UUID

data class StageProgressUi(
    val stage: StageInfo,
    val status: StageStatus,
    val itemCount: Int,
    val practicedItemCount: Int
)

data class UnitProgressUi(
    val unit: UnitInfo,
    val status: UnitStatus,
    val stages: List<StageProgressUi>,
    val completedStagesCount: Int,
    val totalStagesCount: Int
) {
    val progressFraction: Float
        get() = if (totalStagesCount == 0) 0f else completedStagesCount.toFloat() / totalStagesCount.toFloat()
}

data class LevelProgressUi(
    val level: LevelInfo,
    val status: LevelStatus,
    val units: List<UnitProgressUi>,
    val completedUnitsCount: Int,
    val totalUnitsCount: Int,
    val completedStagesCount: Int,
    val totalStagesCount: Int
) {
    val progressFraction: Float
        get() = if (totalStagesCount == 0) 0f else completedStagesCount.toFloat() / totalStagesCount.toFloat()
}

data class SubjectTierProgressUi(
    val tier: SubjectTierInfo,
    val units: List<UnitProgressUi>,
    val completedUnitsCount: Int,
    val totalUnitsCount: Int,
    val completedStagesCount: Int,
    val totalStagesCount: Int
) {
    val progressFraction: Float
        get() = if (totalStagesCount == 0) 0f else completedStagesCount.toFloat() / totalStagesCount.toFloat()
}

data class SubjectProgressUi(
    val subject: SubjectInfo,
    val tiers: List<SubjectTierProgressUi>,
    val completedUnitsCount: Int,
    val totalUnitsCount: Int,
    val completedStagesCount: Int,
    val totalStagesCount: Int,
    val totalWordsCount: Int,
    val totalSentencesCount: Int
) {
    val allUnits: List<UnitProgressUi>
        get() = tiers.flatMap { it.units }

    val progressFraction: Float
        get() = if (totalStagesCount == 0) 0f else completedStagesCount.toFloat() / totalStagesCount.toFloat()
}

data class CustomWordDraft(
    val wordId: String = "CW_${UUID.randomUUID().toString().take(8)}",
    val word: String = "",
    val displayWord: String = "",
    val ruleHint: String = "",
    val highlightPart: String = "",
    val customAudioPath: String? = null
)

data class CustomUnitUi(
    val unitId: String,
    val title: String,
    val createdAt: Long,
    val words: List<CustomWordEntity>,
    val practicedWordsCount: Int = 0
) {
    val recordedAudioCount: Int
        get() = words.count { !it.customAudioPath.isNullOrBlank() }
}

data class ReviewEntryUi(
    val item: PracticeItem,
    val addedAt: Long
)

data class AchievementUi(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val unitOrder: Int
)

data class JourneyOverviewUi(
    val levels: List<LevelProgressUi> = emptyList(),
    val units: List<UnitProgressUi>,
    val subjects: List<SubjectProgressUi> = emptyList(),
    val customUnits: List<CustomUnitUi> = emptyList(),
    val skillMasteries: List<SkillMasteryUi> = emptyList(),
    val totalStars: Int,
    val completedUnitsCount: Int,
    val totalUnitsCount: Int,
    val completedStagesCount: Int,
    val totalStagesCount: Int,
    val practicedWordsCount: Int,
    val totalWordsCount: Int,
    val practicedSentencesCount: Int,
    val totalSentencesCount: Int,
    val reviewEntries: List<ReviewEntryUi>,
    val reviewItemIds: Set<String>,
    val achievements: List<AchievementUi>,
    val lastUnitId: String,
    val lastStageId: String,
    val hasStartedJourney: Boolean,
    val goldCoins: Int = 0,
    val dailyGoalDate: String = "",
    val dailyLessonsCompleted: Int = 0,
    val dailyGoalTarget: Int = JourneyMetaEntity.DEFAULT_DAILY_GOAL_TARGET,
    val dailyGoalBonusClaimed: Boolean = false,
    val celebrationAudioEnabled: Boolean = true,
    val studentName: String = "",
    val selectedAvatarId: String = ShopCatalog.DEFAULT_AVATAR_ID,
    val selectedThemeId: String = ShopCatalog.DEFAULT_THEME_ID,
    val selectedTitleId: String = ShopCatalog.DEFAULT_TITLE_ID,
    val ownedShopItemIds: Set<String> = ShopCatalog.starterItemIds
) {
    val greetingText: String
        get() = ShopCatalog.greetingFor(studentName)

    val displayName: String
        get() = ShopCatalog.displayNameOrFallback(studentName)

    val equippedAvatar: ShopItem
        get() = ShopCatalog.avatarById(selectedAvatarId)

    val equippedTheme: ShopItem
        get() = ShopCatalog.themeById(selectedThemeId)

    val equippedTitle: ShopItem
        get() = ShopCatalog.titleById(selectedTitleId)

    val isDailyGoalReached: Boolean
        get() = dailyGoalTarget > 0 && dailyLessonsCompleted >= dailyGoalTarget

    val dailyGoalProgressFraction: Float
        get() = if (dailyGoalTarget <= 0) 0f else (dailyLessonsCompleted.toFloat() / dailyGoalTarget.toFloat()).coerceIn(0f, 1f)

    val allUnits: List<UnitProgressUi>
        get() = units + subjects.flatMap { it.allUnits }

    fun findUnitProgress(unitId: String): UnitProgressUi? =
        allUnits.find { it.unit.id == unitId }

    fun findSubjectProgress(subjectId: String): SubjectProgressUi? =
        subjects.find { it.subject.id == subjectId }

    val overallProgressFraction: Float
        get() = if (totalStagesCount == 0) 0f else completedStagesCount.toFloat() / totalStagesCount.toFloat()

    val currentUnit: UnitProgressUi?
        get() = units.find { it.unit.id == lastUnitId } ?: units.firstOrNull()

    val currentLevel: LevelProgressUi?
        get() = levels.find { lv -> lv.units.any { it.unit.id == lastUnitId } } ?: levels.firstOrNull()

    val nextRecommendedTarget: Pair<String, String>
        get() {
            for (unitUi in units) {
                if (unitUi.status != UnitStatus.LOCKED) {
                    val openStage = unitUi.stages.firstOrNull { it.status == StageStatus.AVAILABLE }
                    if (openStage != null) {
                        return unitUi.unit.id to openStage.stage.id
                    }
                }
            }
            val firstUnit = units.firstOrNull()
            return (firstUnit?.unit?.id ?: "U01") to (firstUnit?.stages?.firstOrNull()?.stage?.id ?: "U01_S1")
        }
}

data class SelfAssessmentResult(
    val coinsAwarded: Int = 0
)

data class StageCompletionResult(
    val stageId: String,
    val unitId: String,
    val starAwarded: Boolean,
    val unitCompleted: Boolean,
    val unlockedAchievementTitle: String?,
    val nextStageId: String?,
    val nextUnitId: String?,
    val stageBonusCoins: Int = 0,
    val dailyGoalBonusCoins: Int = 0,
    val dailyGoalReachedNow: Boolean = false,
    val dailyLessonsCompleted: Int = 0,
    val dailyGoalTarget: Int = JourneyMetaEntity.DEFAULT_DAILY_GOAL_TARGET
) {
    val totalCoinsEarned: Int
        get() = stageBonusCoins + dailyGoalBonusCoins
}

private data class CoreProgressSnapshot(
    val completedStages: List<CompletedStageEntity>,
    val practicedItems: List<PracticedItemEntity>,
    val reviewItems: List<ReviewItemEntity>,
    val journeyMeta: JourneyMetaEntity?,
    val unlockedAchievements: List<AchievementEntity>
)

class SpellingRepository(
    private val curriculumLoader: CurriculumLoader,
    private val progressDao: ProgressDao,
    private val currentDateProvider: () -> String = { currentLocalDateIso() }
) {
    private val backupCoordinator = BackupStorageCoordinator(progressDao)

    fun getCurriculum(): CurriculumData = curriculumLoader.loadCurriculum()

    fun buildInitialOverview(): JourneyOverviewUi {
        val curriculum = getCurriculum()
        val unitProgressList = curriculum.units.map { unit ->
            val unitUnlocked = unit.order == 1
            val stages = unit.stages.sortedBy { it.order }.map { stage ->
                val items = buildItemsForStage(curriculum, unit, stage, emptySet())
                StageProgressUi(
                    stage = stage,
                    status = if (unitUnlocked && stage.order == 1) StageStatus.AVAILABLE else StageStatus.LOCKED,
                    itemCount = items.size,
                    practicedItemCount = 0
                )
            }
            UnitProgressUi(
                unit = unit,
                status = if (unitUnlocked) UnitStatus.AVAILABLE else UnitStatus.LOCKED,
                stages = stages,
                completedStagesCount = 0,
                totalStagesCount = stages.size
            )
        }
        val levelProgressList = buildLevelProgressList(curriculum, unitProgressList)
        val subjectProgressList = buildSubjectProgressList(
            curriculum = curriculum,
            completedStageIds = emptySet(),
            practicedItemIds = emptySet(),
            practicedUnitIds = emptySet(),
            reviewIdSet = emptySet()
        )
        val allCombinedUnits = curriculum.allUnits
        val achievements = buildList {
            add(
                AchievementUi(
                    id = ACHIEVEMENT_FIRST_STEP,
                    title = "مستكشف الحروف",
                    description = "أكملت أول مرحلة في عبقري الإملاء!",
                    unlocked = false,
                    unitOrder = 0
                )
            )
            allCombinedUnits.forEachIndexed { idx, unit ->
                add(
                    AchievementUi(
                        id = "ACH_${unit.id}",
                        title = unit.achievementTitle,
                        description = unit.achievementDescription,
                        unlocked = false,
                        unitOrder = idx + 1
                    )
                )
            }
        }
        val initialMasteries = SkillMasteryCalculator.calculate(
            curriculum = curriculum,
            practicedItems = emptyList(),
            reviewItemIds = emptySet()
        )
        return JourneyOverviewUi(
            levels = levelProgressList,
            units = unitProgressList,
            subjects = subjectProgressList,
            customUnits = emptyList(),
            skillMasteries = initialMasteries,
            totalStars = 0,
            completedUnitsCount = 0,
            totalUnitsCount = allCombinedUnits.size,
            completedStagesCount = 0,
            totalStagesCount = allCombinedUnits.sumOf { it.stages.size },
            practicedWordsCount = 0,
            totalWordsCount = curriculum.allWords.size,
            practicedSentencesCount = 0,
            totalSentencesCount = curriculum.allSentences.size,
            reviewEntries = emptyList(),
            reviewItemIds = emptySet(),
            achievements = achievements,
            lastUnitId = curriculum.units.firstOrNull()?.id ?: "U01",
            lastStageId = curriculum.units.firstOrNull()?.stages?.firstOrNull()?.id ?: "U01_S1",
            hasStartedJourney = false,
            goldCoins = 0,
            dailyGoalDate = currentDateProvider(),
            dailyLessonsCompleted = 0,
            dailyGoalTarget = JourneyMetaEntity.DEFAULT_DAILY_GOAL_TARGET,
            dailyGoalBonusClaimed = false,
            celebrationAudioEnabled = true,
            studentName = "",
            selectedAvatarId = ShopCatalog.DEFAULT_AVATAR_ID,
            selectedThemeId = ShopCatalog.DEFAULT_THEME_ID,
            selectedTitleId = ShopCatalog.DEFAULT_TITLE_ID,
            ownedShopItemIds = ShopCatalog.starterItemIds
        )
    }

    fun observeJourneyOverview(): Flow<JourneyOverviewUi> {
        val curriculum = getCurriculum()
        val wordsById = curriculum.allWords.associateBy { it.id }
        val sentencesById = curriculum.allSentences.associateBy { it.id }
        val curriculumWordIds = wordsById.keys
        val curriculumSentenceIds = sentencesById.keys

        val coreFlow = combine(
            progressDao.observeCompletedStages(),
            progressDao.observePracticedItems(),
            progressDao.observeReviewItems(),
            progressDao.observeJourneyMeta(),
            progressDao.observeAchievements()
        ) { completedStages, practicedItems, reviewItems, journeyMeta, unlockedAchievements ->
            CoreProgressSnapshot(
                completedStages = completedStages,
                practicedItems = practicedItems,
                reviewItems = reviewItems,
                journeyMeta = journeyMeta,
                unlockedAchievements = unlockedAchievements
            )
        }

        return combine(
            coreFlow,
            progressDao.observeCustomUnits(),
            progressDao.observeAllCustomWords()
        ) { core, customUnitEntities, customWordEntities ->
            val completedStages = core.completedStages
            val practicedItems = core.practicedItems
            val reviewItems = core.reviewItems
            val journeyMeta = core.journeyMeta
            val unlockedAchievements = core.unlockedAchievements

            val completedStageIds = completedStages.map { it.stageId }.toSet()
            val practicedItemIds = practicedItems.map { it.itemId }.toSet()
            val practicedUnitIds = practicedItems.map { it.unitId }.toSet()
            val reviewIdSet = reviewItems.map { it.itemId }.toSet()
            val unlockedAchievementIds = unlockedAchievements.map { it.achievementId }.toSet()

            val unitProgressList = mutableListOf<UnitProgressUi>()
            var previousUnitCompleted = true

            for (unit in curriculum.units) {
                val sortedStages = unit.stages.sortedBy { it.order }
                val hasCompletedStageInUnit = sortedStages.any { it.id in completedStageIds }
                val unitUnlocked = unit.order == 1 || previousUnitCompleted || hasCompletedStageInUnit
                val stageProgressList = mutableListOf<StageProgressUi>()
                var previousStageCompleted = true

                for (stage in sortedStages) {
                    val isCompleted = stage.id in completedStageIds
                    val status = when {
                        isCompleted -> StageStatus.COMPLETED
                        !unitUnlocked -> StageStatus.LOCKED
                        stage.order == 1 || previousStageCompleted -> StageStatus.AVAILABLE
                        else -> StageStatus.LOCKED
                    }
                    val stageItems = buildItemsForStage(
                        curriculum = curriculum,
                        unit = unit,
                        stage = stage,
                        flaggedReviewIds = reviewIdSet
                    )
                    val practicedCount = stageItems.count { item ->
                        item.id in practicedItemIds && (item.unitId == unit.id || isCompleted)
                    }
                    stageProgressList.add(
                        StageProgressUi(
                            stage = stage,
                            status = status,
                            itemCount = stageItems.size,
                            practicedItemCount = practicedCount
                        )
                    )
                    previousStageCompleted = isCompleted
                }

                val completedInUnit = stageProgressList.count { it.status == StageStatus.COMPLETED }
                val totalInUnit = stageProgressList.size
                val isUnitCompleted = totalInUnit > 0 && completedInUnit == totalInUnit
                val hasUnitOwnActivity = completedInUnit > 0 || unit.id in practicedUnitIds

                val unitStatus = when {
                    isUnitCompleted -> UnitStatus.COMPLETED
                    hasUnitOwnActivity -> UnitStatus.IN_PROGRESS
                    unitUnlocked -> UnitStatus.AVAILABLE
                    else -> UnitStatus.LOCKED
                }

                unitProgressList.add(
                    UnitProgressUi(
                        unit = unit,
                        status = unitStatus,
                        stages = stageProgressList,
                        completedStagesCount = completedInUnit,
                        totalStagesCount = totalInUnit
                    )
                )
                previousUnitCompleted = isUnitCompleted
            }

            val levelProgressList = buildLevelProgressList(curriculum, unitProgressList)
            val subjectProgressList = buildSubjectProgressList(
                curriculum = curriculum,
                completedStageIds = completedStageIds,
                practicedItemIds = practicedItemIds,
                practicedUnitIds = practicedUnitIds,
                reviewIdSet = reviewIdSet
            )
            val allUnitProgressList = unitProgressList + subjectProgressList.flatMap { it.allUnits }
            val unitProgressById = allUnitProgressList.associateBy { it.unit.id }

            val customWordsByUnit = customWordEntities.groupBy { it.unitId }
            val customWordsById = customWordEntities.associateBy { it.wordId }
            val customUnitsUi = customUnitEntities.map { entity ->
                val unitWords = customWordsByUnit[entity.unitId].orEmpty()
                CustomUnitUi(
                    unitId = entity.unitId,
                    title = entity.title,
                    createdAt = entity.createdAt,
                    words = unitWords,
                    practicedWordsCount = unitWords.count { it.wordId in practicedItemIds }
                )
            }

            val reviewEntries = reviewItems.mapNotNull { entity ->
                val practiceItem = when (entity.itemType) {
                    PracticeItemType.WORD.name ->
                        wordsById[entity.itemId]?.toPracticeItem()
                            ?: customWordsById[entity.itemId]?.toPracticeItem()
                    PracticeItemType.SENTENCE.name -> sentencesById[entity.itemId]?.toPracticeItem()
                    else -> null
                }
                practiceItem?.let { ReviewEntryUi(item = it, addedAt = entity.addedAt) }
            }

            val allCombinedUnits = curriculum.allUnits
            val achievements = buildList {
                add(
                    AchievementUi(
                        id = ACHIEVEMENT_FIRST_STEP,
                        title = "مستكشف الحروف",
                        description = "أكملت أول مرحلة في عبقري الإملاء!",
                        unlocked = ACHIEVEMENT_FIRST_STEP in unlockedAchievementIds || completedStageIds.isNotEmpty(),
                        unitOrder = 0
                    )
                )
                allCombinedUnits.forEachIndexed { idx, unit ->
                    val achId = "ACH_${unit.id}"
                    val unitCompleted = unitProgressById[unit.id]?.status == UnitStatus.COMPLETED
                    add(
                        AchievementUi(
                            id = achId,
                            title = unit.achievementTitle,
                            description = unit.achievementDescription,
                            unlocked = achId in unlockedAchievementIds || unitCompleted,
                            unitOrder = idx + 1
                        )
                    )
                }
            }

            val skillMasteries = SkillMasteryCalculator.calculate(
                curriculum = curriculum,
                practicedItems = practicedItems,
                reviewItemIds = reviewIdSet
            )

            val practicedWordsCount = practicedItems.count { it.itemId in curriculumWordIds }
            val practicedSentencesCount = practicedItems.count { it.itemId in curriculumSentenceIds }
            val totalStages = allCombinedUnits.sumOf { it.stages.size }

            val todayDate = currentDateProvider()
            val isSameDay = journeyMeta != null && journeyMeta.dailyGoalDate == todayDate
            val effectiveDailyLessons = if (isSameDay) journeyMeta.dailyLessonsCompleted else 0
            val effectiveDailyTarget = (journeyMeta?.dailyGoalTarget ?: JourneyMetaEntity.DEFAULT_DAILY_GOAL_TARGET)
                .coerceAtLeast(1)
            val effectiveDailyBonusClaimed = if (isSameDay) journeyMeta.dailyGoalBonusClaimed else false

            val ownedShopIds = ShopCatalog.parseOwnedIds(
                journeyMeta?.ownedShopItemIds ?: ShopCatalog.STARTER_OWNED_IDS_CSV
            )
            val safeAvatarId = journeyMeta?.selectedAvatarId
                ?.takeIf { it in ownedShopIds && ShopCatalog.findById(it)?.id == it }
                ?: ShopCatalog.DEFAULT_AVATAR_ID
            val safeThemeId = journeyMeta?.selectedThemeId
                ?.takeIf { it in ownedShopIds && ShopCatalog.findById(it)?.id == it }
                ?: ShopCatalog.DEFAULT_THEME_ID
            val safeTitleId = journeyMeta?.selectedTitleId
                ?.takeIf { it in ownedShopIds && ShopCatalog.findById(it)?.id == it }
                ?: ShopCatalog.DEFAULT_TITLE_ID
            val cleanStudentName = ShopCatalog.sanitizeStudentName(journeyMeta?.studentName.orEmpty())

            JourneyOverviewUi(
                levels = levelProgressList,
                units = unitProgressList,
                subjects = subjectProgressList,
                customUnits = customUnitsUi,
                skillMasteries = skillMasteries,
                totalStars = journeyMeta?.totalStars ?: completedStages.sumOf { it.starsAwarded },
                completedUnitsCount = allUnitProgressList.count { it.status == UnitStatus.COMPLETED },
                totalUnitsCount = allCombinedUnits.size,
                completedStagesCount = completedStageIds.size,
                totalStagesCount = totalStages,
                practicedWordsCount = practicedWordsCount,
                totalWordsCount = curriculum.allWords.size,
                practicedSentencesCount = practicedSentencesCount,
                totalSentencesCount = curriculum.allSentences.size,
                reviewEntries = reviewEntries,
                reviewItemIds = reviewIdSet,
                achievements = achievements,
                lastUnitId = journeyMeta?.lastUnitId ?: (curriculum.units.firstOrNull()?.id ?: "U01"),
                lastStageId = journeyMeta?.lastStageId ?: (curriculum.units.firstOrNull()?.stages?.firstOrNull()?.id ?: "U01_S1"),
                hasStartedJourney = practicedItems.isNotEmpty() || completedStages.isNotEmpty(),
                goldCoins = journeyMeta?.goldCoins ?: 0,
                dailyGoalDate = todayDate,
                dailyLessonsCompleted = effectiveDailyLessons,
                dailyGoalTarget = effectiveDailyTarget,
                dailyGoalBonusClaimed = effectiveDailyBonusClaimed,
                celebrationAudioEnabled = journeyMeta?.celebrationAudioEnabled ?: true,
                studentName = cleanStudentName,
                selectedAvatarId = safeAvatarId,
                selectedThemeId = safeThemeId,
                selectedTitleId = safeTitleId,
                ownedShopItemIds = ownedShopIds
            )
        }
    }

    private fun buildSubjectProgressList(
        curriculum: CurriculumData,
        completedStageIds: Set<String>,
        practicedItemIds: Set<String>,
        practicedUnitIds: Set<String>,
        reviewIdSet: Set<String>
    ): List<SubjectProgressUi> {
        return curriculum.subjects.map { subjectData ->
            buildSingleSubjectProgress(
                curriculum = curriculum,
                subjectData = subjectData,
                completedStageIds = completedStageIds,
                practicedItemIds = practicedItemIds,
                practicedUnitIds = practicedUnitIds,
                reviewIdSet = reviewIdSet
            )
        }
    }

    /**
     * Open-entry unlocking rule for School Subjects:
     * - Every subject is unlocked immediately.
     * - Inside every subject, the first unit of EVERY grade tier (الابتدائي، الإعدادي، الثانوي)
     *   is unlocked immediately from the start.
     * - Within the same tier, Unit 2+ unlocks sequentially after completing the prior unit of that tier.
     */
    private fun buildSingleSubjectProgress(
        curriculum: CurriculumData,
        subjectData: SubjectData,
        completedStageIds: Set<String>,
        practicedItemIds: Set<String>,
        practicedUnitIds: Set<String>,
        reviewIdSet: Set<String>
    ): SubjectProgressUi {
        val tierProgressList = subjectData.tiers.sortedBy { it.order }.map { tier ->
            val tierUnits = subjectData.units
                .filter { (it.tierId ?: it.levelId) == tier.id }
                .sortedWith(compareBy({ it.tierOrder }, { it.order }))

            val tierUnitProgressList = mutableListOf<UnitProgressUi>()
            var previousUnitInTierCompleted = true

            tierUnits.forEachIndexed { index, unit ->
                val sortedStages = unit.stages.sortedBy { it.order }
                val hasCompletedStageInUnit = sortedStages.any { it.id in completedStageIds }
                val unitUnlocked = (index == 0) || previousUnitInTierCompleted || hasCompletedStageInUnit

                val stageProgressList = mutableListOf<StageProgressUi>()
                var previousStageCompleted = true

                for (stage in sortedStages) {
                    val isCompleted = stage.id in completedStageIds
                    val status = when {
                        isCompleted -> StageStatus.COMPLETED
                        !unitUnlocked -> StageStatus.LOCKED
                        stage.order == 1 || previousStageCompleted -> StageStatus.AVAILABLE
                        else -> StageStatus.LOCKED
                    }
                    val stageItems = buildItemsForStage(
                        curriculum = curriculum,
                        unit = unit,
                        stage = stage,
                        flaggedReviewIds = reviewIdSet
                    )
                    val practicedCount = stageItems.count { item ->
                        item.id in practicedItemIds && (item.unitId == unit.id || isCompleted)
                    }
                    stageProgressList.add(
                        StageProgressUi(
                            stage = stage,
                            status = status,
                            itemCount = stageItems.size,
                            practicedItemCount = practicedCount
                        )
                    )
                    previousStageCompleted = isCompleted
                }

                val completedInUnit = stageProgressList.count { it.status == StageStatus.COMPLETED }
                val totalInUnit = stageProgressList.size
                val isUnitCompleted = totalInUnit > 0 && completedInUnit == totalInUnit
                val hasUnitOwnActivity = completedInUnit > 0 || unit.id in practicedUnitIds

                val unitStatus = when {
                    isUnitCompleted -> UnitStatus.COMPLETED
                    hasUnitOwnActivity -> UnitStatus.IN_PROGRESS
                    unitUnlocked -> UnitStatus.AVAILABLE
                    else -> UnitStatus.LOCKED
                }

                tierUnitProgressList.add(
                    UnitProgressUi(
                        unit = unit,
                        status = unitStatus,
                        stages = stageProgressList,
                        completedStagesCount = completedInUnit,
                        totalStagesCount = totalInUnit
                    )
                )
                previousUnitInTierCompleted = isUnitCompleted
            }

            SubjectTierProgressUi(
                tier = tier,
                units = tierUnitProgressList,
                completedUnitsCount = tierUnitProgressList.count { it.status == UnitStatus.COMPLETED },
                totalUnitsCount = tierUnitProgressList.size,
                completedStagesCount = tierUnitProgressList.sumOf { it.completedStagesCount },
                totalStagesCount = tierUnitProgressList.sumOf { it.totalStagesCount }
            )
        }

        return SubjectProgressUi(
            subject = subjectData.subject,
            tiers = tierProgressList,
            completedUnitsCount = tierProgressList.sumOf { it.completedUnitsCount },
            totalUnitsCount = tierProgressList.sumOf { it.totalUnitsCount },
            completedStagesCount = tierProgressList.sumOf { it.completedStagesCount },
            totalStagesCount = tierProgressList.sumOf { it.totalStagesCount },
            totalWordsCount = subjectData.words.size,
            totalSentencesCount = subjectData.sentences.size
        )
    }

    private fun buildLevelProgressList(
        curriculum: CurriculumData,
        unitProgressList: List<UnitProgressUi>
    ): List<LevelProgressUi> {
        val unitsByLevelId = unitProgressList.groupBy { it.unit.levelId }
        val result = mutableListOf<LevelProgressUi>()
        var previousLevelCompleted = true

        for (level in curriculum.levels.sortedBy { it.order }) {
            val levelUnits = unitsByLevelId[level.id].orEmpty().sortedBy { it.unit.order }
            val completedUnits = levelUnits.count { it.status == UnitStatus.COMPLETED }
            val totalUnits = levelUnits.size
            val completedStages = levelUnits.sumOf { it.completedStagesCount }
            val totalStages = levelUnits.sumOf { it.totalStagesCount }
            val isLevelCompleted = totalUnits > 0 && completedUnits == totalUnits
            val hasActivity = completedStages > 0 ||
                levelUnits.any { it.status == UnitStatus.IN_PROGRESS || it.status == UnitStatus.COMPLETED }
            val levelUnlocked = level.order == 1 || previousLevelCompleted

            val status = when {
                isLevelCompleted -> LevelStatus.COMPLETED
                hasActivity -> LevelStatus.IN_PROGRESS
                levelUnlocked -> LevelStatus.AVAILABLE
                else -> LevelStatus.LOCKED
            }

            result.add(
                LevelProgressUi(
                    level = level,
                    status = status,
                    units = levelUnits,
                    completedUnitsCount = completedUnits,
                    totalUnitsCount = totalUnits,
                    completedStagesCount = completedStages,
                    totalStagesCount = totalStages
                )
            )
            previousLevelCompleted = isLevelCompleted
        }
        return result
    }

    private suspend fun isUnitSequentiallyUnlocked(curriculum: CurriculumData, unitId: String): Boolean {
        val targetUnit = curriculum.units.find { it.id == unitId } ?: return false
        if (targetUnit.order <= 1) return true
        val completedIds = progressDao.getCompletedStagesSnapshot().map { it.stageId }.toSet()
        return curriculum.units
            .filter { it.order < targetUnit.order }
            .all { prior -> prior.stages.all { st -> st.id in completedIds } }
    }

    suspend fun getPracticeItemsForStage(unitId: String, stageId: String): List<PracticeItem> {
        val curriculum = getCurriculum()
        val unit = curriculum.allUnits.find { it.id == unitId } ?: return emptyList()
        val stage = unit.stages.find { it.id == stageId } ?: return emptyList()
        val reviewIds = progressDao.getReviewItemsSnapshot().map { it.itemId }.toSet()
        return buildItemsForStage(curriculum, unit, stage, reviewIds)
    }

    suspend fun getPracticeItemsForCustomUnit(unitId: String): Pair<CustomUnitEntity, List<PracticeItem>>? {
        val unit = progressDao.getCustomUnit(unitId) ?: return null
        val words = progressDao.getCustomWordsForUnit(unitId)
        return unit to words.map { it.toPracticeItem() }
    }

    suspend fun getPracticeItemsForSkill(skillKey: String): Pair<String, List<PracticeItem>>? {
        val curriculum = getCurriculum()
        val practiced = progressDao.getPracticedItemsSnapshot()
        val reviewIds = progressDao.getReviewItemsSnapshot().map { it.itemId }.toSet()
        val mastery = SkillMasteryCalculator.calculate(curriculum, practiced, reviewIds)
            .find { it.skillKey == skillKey } ?: return null
        val items = resolveItemsByIds(curriculum, mastery.practiceItemIds)
        return mastery.arabicTitle to items
    }

    suspend fun getWeakSkillsPracticeItems(): List<PracticeItem> {
        val curriculum = getCurriculum()
        val practiced = progressDao.getPracticedItemsSnapshot()
        val reviewIds = progressDao.getReviewItemsSnapshot().map { it.itemId }.toSet()
        val masteries = SkillMasteryCalculator.calculate(curriculum, practiced, reviewIds)
        val weakIds = masteries
            .filter { it.isWeak }
            .flatMap { it.practiceItemIds }
            .distinct()
            .ifEmpty { masteries.flatMap { it.practiceItemIds }.distinct() }
            .take(10)
        return resolveItemsByIds(curriculum, weakIds)
    }

    suspend fun saveCustomUnit(
        existingUnitId: String?,
        title: String,
        drafts: List<CustomWordDraft>
    ): String {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "عنوان الوحدة المخصصة مطلوب" }
        val validDrafts = drafts.filter { it.word.trim().isNotEmpty() }
        require(validDrafts.isNotEmpty()) { "يجب إضافة كلمة واحدة على الأقل" }

        val unitId = existingUnitId?.takeIf { it.isNotBlank() }
            ?: "CU_${UUID.randomUUID().toString().take(8)}"
        val existingCreatedAt = existingUnitId?.let { progressDao.getCustomUnit(it)?.createdAt }
        val now = System.currentTimeMillis()
        val unitEntity = CustomUnitEntity(
            unitId = unitId,
            title = cleanTitle,
            createdAt = existingCreatedAt ?: now
        )
        val wordEntities = validDrafts.mapIndexed { index, draft ->
            val plainWord = draft.word.trim()
            val vocalizedWord = draft.displayWord.trim().ifBlank { plainWord }
            CustomWordEntity(
                wordId = draft.wordId.ifBlank { "CW_${UUID.randomUUID().toString().take(8)}" },
                unitId = unitId,
                word = plainWord,
                displayWord = vocalizedWord,
                ruleHint = draft.ruleHint.trim().takeIf { it.isNotBlank() },
                highlightPart = draft.highlightPart.trim().takeIf { it.isNotBlank() },
                customAudioPath = draft.customAudioPath?.takeIf { it.isNotBlank() },
                sortOrder = index,
                createdAt = now + index
            )
        }
        progressDao.saveCustomUnitWithWords(unitEntity, wordEntities)
        return unitId
    }

    suspend fun deleteCustomUnit(unitId: String): List<String> {
        val audioPaths = progressDao.getCustomWordsForUnit(unitId)
            .mapNotNull { it.customAudioPath }
            .filter { it.isNotBlank() }
        progressDao.deleteCustomUnitCascade(unitId)
        return audioPaths
    }

    suspend fun getReviewPracticeItems(filterType: PracticeItemType? = null): List<PracticeItem> {
        val curriculum = getCurriculum()
        val wordsById = curriculum.allWords.associateBy { it.id }
        val sentencesById = curriculum.allSentences.associateBy { it.id }
        val customWordsById = progressDao.getAllCustomWordsSnapshot().associateBy { it.wordId }
        val reviewItems = progressDao.getReviewItemsSnapshot()
        return reviewItems.mapNotNull { entity ->
            if (filterType != null && entity.itemType != filterType.name) return@mapNotNull null
            when (entity.itemType) {
                PracticeItemType.WORD.name ->
                    wordsById[entity.itemId]?.toPracticeItem(isRecycledReview = true)
                        ?: customWordsById[entity.itemId]?.toPracticeItem(isRecycledReview = true)
                PracticeItemType.SENTENCE.name -> sentencesById[entity.itemId]?.toPracticeItem(isRecycledReview = true)
                else -> null
            }
        }
    }

    suspend fun markItemPracticed(
        item: PracticeItem,
        assessmentStatus: SelfAssessmentStatus = SelfAssessmentStatus.MASTERED,
        practiceMode: PracticeInputMode = PracticeInputMode.NOTEBOOK,
        awardMasteryCoins: Boolean = false
    ): Int {
        val existing = progressDao.getPracticedItem(item.id)
        val shouldAwardCoins = awardMasteryCoins &&
            assessmentStatus == SelfAssessmentStatus.MASTERED &&
            (existing == null || existing.assessmentStatus != SelfAssessmentStatus.MASTERED.name)
        val coinsDelta = if (shouldAwardCoins) JourneyMetaEntity.COINS_PER_CORRECT_ANSWER else 0

        progressDao.upsertPracticedItem(
            PracticedItemEntity(
                itemId = item.id,
                itemType = item.type.name,
                unitId = item.unitId,
                stageId = item.stageId,
                practicedCount = (existing?.practicedCount ?: 0) + 1,
                lastPracticedAt = System.currentTimeMillis(),
                assessmentStatus = assessmentStatus.name,
                lastPracticeMode = practiceMode.name
            )
        )
        val currentMeta = progressDao.getJourneyMeta() ?: JourneyMetaEntity()
        val curriculum = getCurriculum()
        val isCoreUnit = curriculum.units.any { it.id == item.unitId }
        val updatePointer = isCoreUnit && isUnitSequentiallyUnlocked(curriculum, item.unitId)
        progressDao.upsertJourneyMeta(
            currentMeta.copy(
                schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
                lastUnitId = if (updatePointer) item.unitId else currentMeta.lastUnitId,
                lastStageId = if (updatePointer) item.stageId else currentMeta.lastStageId,
                goldCoins = (currentMeta.goldCoins + coinsDelta).coerceAtLeast(0),
                updatedAt = System.currentTimeMillis()
            )
        )
        return coinsDelta
    }

    suspend fun recordSelfAssessment(
        item: PracticeItem,
        status: SelfAssessmentStatus,
        practiceMode: PracticeInputMode = PracticeInputMode.NOTEBOOK
    ): SelfAssessmentResult {
        val coinsAwarded = markItemPracticed(
            item = item,
            assessmentStatus = status,
            practiceMode = practiceMode,
            awardMasteryCoins = (status == SelfAssessmentStatus.MASTERED)
        )
        if (status == SelfAssessmentStatus.MISTAKE || status == SelfAssessmentStatus.NEEDS_REVIEW) {
            progressDao.upsertReviewItem(
                ReviewItemEntity(
                    itemId = item.id,
                    itemType = item.type.name
                )
            )
        }
        return SelfAssessmentResult(coinsAwarded = coinsAwarded)
    }

    suspend fun setCelebrationAudioEnabled(enabled: Boolean) {
        val currentMeta = progressDao.getJourneyMeta() ?: JourneyMetaEntity()
        progressDao.upsertJourneyMeta(
            currentMeta.copy(
                schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
                celebrationAudioEnabled = enabled,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveStudentName(rawName: String): String {
        val cleanName = ShopCatalog.sanitizeStudentName(rawName)
        progressDao.updateStudentNameAtomic(cleanName = cleanName)
        return cleanName
    }

    suspend fun purchaseShopItem(itemId: String): ShopPurchaseResult {
        val item = ShopCatalog.findById(itemId) ?: return ShopPurchaseResult.ItemNotFound
        return progressDao.purchaseShopItemAtomic(item = item)
    }

    suspend fun equipShopItem(itemId: String): ShopEquipResult {
        val item = ShopCatalog.findById(itemId) ?: return ShopEquipResult.ItemNotFound
        return progressDao.equipShopItemAtomic(item = item)
    }

    suspend fun toggleReviewItem(item: PracticeItem): Boolean {
        val current = progressDao.getReviewItemsSnapshot().any { it.itemId == item.id }
        return if (current) {
            progressDao.deleteReviewItem(item.id)
            false
        } else {
            progressDao.upsertReviewItem(
                ReviewItemEntity(
                    itemId = item.id,
                    itemType = item.type.name
                )
            )
            true
        }
    }

    suspend fun removeReviewItem(itemId: String) {
        progressDao.deleteReviewItem(itemId)
    }

    suspend fun completeStage(unitId: String, stageId: String): StageCompletionResult {
        val curriculum = getCurriculum()
        val unit = curriculum.allUnits.find { it.id == unitId }
        val sortedStages = unit?.stages?.sortedBy { it.order } ?: emptyList()
        val currentStage = sortedStages.find { it.id == stageId }

        val alreadyCompleted = progressDao.getCompletedStage(stageId) != null
        val starAwarded = !alreadyCompleted

        if (!alreadyCompleted) {
            progressDao.upsertCompletedStage(
                CompletedStageEntity(
                    stageId = stageId,
                    unitId = unitId,
                    starsAwarded = 1
                )
            )
        }

        val currentMeta = progressDao.getJourneyMeta() ?: JourneyMetaEntity()
        val newTotalStars = currentMeta.totalStars + if (starAwarded) 1 else 0

        if (progressDao.getAchievement(ACHIEVEMENT_FIRST_STEP) == null) {
            progressDao.upsertAchievement(
                AchievementEntity(
                    achievementId = ACHIEVEMENT_FIRST_STEP,
                    unitId = unitId,
                    title = "مستكشف الحروف",
                    description = "أكملت أول مرحلة في عبقري الإملاء!"
                )
            )
        }

        val nextStage = currentStage?.let { cs ->
            sortedStages.firstOrNull { it.order == cs.order + 1 }
        }
        val nextUnit = if (nextStage == null && unit != null) {
            if (unit.isSubjectUnit) {
                val subjectData = curriculum.subjects.find { it.subject.id == unit.subjectId }
                val tierId = unit.tierId ?: unit.levelId
                val sameTierUnits = subjectData?.units
                    ?.filter { (it.tierId ?: it.levelId) == tierId }
                    ?.sortedWith(compareBy({ it.tierOrder }, { it.order }))
                    .orEmpty()
                val currentIdx = sameTierUnits.indexOfFirst { it.id == unit.id }
                if (currentIdx >= 0 && currentIdx + 1 < sameTierUnits.size) {
                    sameTierUnits[currentIdx + 1]
                } else {
                    null
                }
            } else {
                curriculum.units.firstOrNull { it.order == unit.order + 1 }
            }
        } else {
            null
        }

        var unitCompleted = false
        var unlockedAchievementTitle: String? = null
        if (unit != null) {
            val allStagesDone = sortedStages.all { st ->
                st.id == stageId || progressDao.getCompletedStage(st.id) != null
            }
            if (allStagesDone) {
                unitCompleted = true
                val achId = "ACH_${unit.id}"
                if (progressDao.getAchievement(achId) == null) {
                    progressDao.upsertAchievement(
                        AchievementEntity(
                            achievementId = achId,
                            unitId = unit.id,
                            title = unit.achievementTitle,
                            description = unit.achievementDescription
                        )
                    )
                    unlockedAchievementTitle = unit.achievementTitle
                }
            }
        }

        val isCoreTrackUnit = unit != null && !unit.isSubjectUnit
        val sequentiallyUnlocked = isCoreTrackUnit && isUnitSequentiallyUnlocked(curriculum, unitId)
        val updatedUnitId = if (sequentiallyUnlocked) (nextUnit?.id ?: unitId) else currentMeta.lastUnitId
        val updatedStageId = if (sequentiallyUnlocked) {
            nextStage?.id ?: nextUnit?.stages?.minByOrNull { it.order }?.id ?: stageId
        } else {
            currentMeta.lastStageId
        }

        val todayDate = currentDateProvider()
        val dailyTarget = currentMeta.dailyGoalTarget.coerceAtLeast(1)
        val isSameDay = currentMeta.dailyGoalDate == todayDate
        val priorDailyLessons = if (isSameDay) currentMeta.dailyLessonsCompleted else 0
        val priorBonusClaimed = if (isSameDay) currentMeta.dailyGoalBonusClaimed else false
        val newDailyLessons = priorDailyLessons + 1
        val dailyGoalReachedNow = !priorBonusClaimed && newDailyLessons >= dailyTarget
        val newDailyBonusClaimed = priorBonusClaimed || dailyGoalReachedNow

        val stageBonusCoins = JourneyMetaEntity.COINS_PER_STAGE_COMPLETION
        val dailyGoalBonusCoins = if (dailyGoalReachedNow) JourneyMetaEntity.COINS_PER_DAILY_GOAL_BONUS else 0
        val newGoldCoins = currentMeta.goldCoins + stageBonusCoins + dailyGoalBonusCoins

        progressDao.upsertJourneyMeta(
            currentMeta.copy(
                schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION,
                lastUnitId = updatedUnitId,
                lastStageId = updatedStageId,
                totalStars = newTotalStars,
                goldCoins = newGoldCoins,
                dailyGoalDate = todayDate,
                dailyLessonsCompleted = newDailyLessons,
                dailyGoalTarget = dailyTarget,
                dailyGoalBonusClaimed = newDailyBonusClaimed,
                updatedAt = System.currentTimeMillis()
            )
        )

        return StageCompletionResult(
            stageId = stageId,
            unitId = unitId,
            starAwarded = starAwarded,
            unitCompleted = unitCompleted,
            unlockedAchievementTitle = unlockedAchievementTitle,
            nextStageId = nextStage?.id,
            nextUnitId = nextUnit?.id,
            stageBonusCoins = stageBonusCoins,
            dailyGoalBonusCoins = dailyGoalBonusCoins,
            dailyGoalReachedNow = dailyGoalReachedNow,
            dailyLessonsCompleted = newDailyLessons,
            dailyGoalTarget = dailyTarget
        )
    }

    suspend fun exportBackupPayload(): SpellingBackupPayload = backupCoordinator.exportPayload()

    suspend fun restoreBackupPayload(payload: SpellingBackupPayload, mode: BackupRestoreMode) {
        backupCoordinator.restorePayload(payload, mode)
    }

    suspend fun resetAllProgress() {
        progressDao.resetAllProgress()
        progressDao.upsertJourneyMeta(
            JourneyMetaEntity(
                schemaVersion = JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION
            )
        )
    }

    private fun resolveItemsByIds(curriculum: CurriculumData, ids: List<String>): List<PracticeItem> {
        val wordsById = curriculum.allWords.associateBy { it.id }
        val sentencesById = curriculum.allSentences.associateBy { it.id }
        return ids.mapNotNull { id ->
            wordsById[id]?.toPracticeItem(isRecycledReview = true)
                ?: sentencesById[id]?.toPracticeItem(isRecycledReview = true)
        }
    }

    private fun buildItemsForStage(
        curriculum: CurriculumData,
        unit: UnitInfo,
        stage: StageInfo,
        flaggedReviewIds: Set<String>
    ): List<PracticeItem> {
        val wordsPool = if (unit.isSubjectUnit) {
            curriculum.subjects.find { it.subject.id == unit.subjectId }?.words.orEmpty()
        } else {
            curriculum.words
        }
        val sentencesPool = if (unit.isSubjectUnit) {
            curriculum.subjects.find { it.subject.id == unit.subjectId }?.sentences.orEmpty()
        } else {
            curriculum.sentences
        }

        return when (stage.stageType) {
            StageType.WORDS -> {
                wordsPool
                    .filter { it.unitId == unit.id && it.stageId == stage.id }
                    .map { it.toPracticeItem() }
            }

            StageType.PHRASES, StageType.APPLIED -> {
                sentencesPool
                    .filter { it.unitId == unit.id && it.stageId == stage.id }
                    .map { it.toPracticeItem() }
            }

            StageType.REVIEW -> {
                val items = mutableListOf<PracticeItem>()
                val addedIds = mutableSetOf<String>()
                val wordsById = wordsPool.associateBy { it.id }

                val eligibleUnits = if (unit.isSubjectUnit) {
                    val subjectUnits = curriculum.subjects
                        .find { it.subject.id == unit.subjectId }
                        ?.units.orEmpty()
                    subjectUnits.filter { it.order <= unit.order }.map { it.id }.toSet()
                } else {
                    curriculum.units.filter { it.order <= unit.order }.map { it.id }.toSet()
                }
                val flaggedWords = wordsPool
                    .filter { it.id in flaggedReviewIds && it.unitId in eligibleUnits }
                    .take(3)
                for (w in flaggedWords) {
                    if (addedIds.add(w.id)) {
                        items.add(w.toPracticeItem(isRecycledReview = true))
                    }
                }

                for (wordId in stage.recycledWordIds) {
                    val word = wordsById[wordId] ?: continue
                    if (addedIds.add(word.id)) {
                        items.add(word.toPracticeItem(isRecycledReview = true))
                    }
                }

                val reviewSentences = sentencesPool
                    .filter { it.unitId == unit.id && it.stageId == stage.id }
                for (s in reviewSentences) {
                    if (addedIds.add(s.id)) {
                        items.add(s.toPracticeItem(isRecycledReview = true))
                    }
                }

                items
            }
        }
    }

    private fun WordItem.toPracticeItem(isRecycledReview: Boolean = false): PracticeItem = PracticeItem(
        id = id,
        type = PracticeItemType.WORD,
        plainText = word,
        displayText = displayWord,
        unitId = unitId,
        stageId = stageId,
        audioPath = audio,
        spellingSkills = spellingSkills,
        difficultyLabel = difficultyLabel,
        category = category,
        isRecycledReview = isRecycledReview,
        ruleHint = ruleHint,
        highlightPart = highlightPart
    )

    private fun SentenceItem.toPracticeItem(isRecycledReview: Boolean = false): PracticeItem = PracticeItem(
        id = id,
        type = PracticeItemType.SENTENCE,
        plainText = sentence,
        displayText = displaySentence,
        unitId = unitId,
        stageId = stageId,
        audioPath = audio,
        spellingSkills = spellingSkills,
        knownWords = knownWords,
        newWords = newWords,
        isRecycledReview = isRecycledReview,
        ruleHint = ruleHint,
        highlightPart = highlightPart
    )

    private fun CustomWordEntity.toPracticeItem(isRecycledReview: Boolean = false): PracticeItem = PracticeItem(
        id = wordId,
        type = PracticeItemType.WORD,
        plainText = word,
        displayText = displayWord.ifBlank { word },
        unitId = unitId,
        stageId = "${unitId}_CUSTOM",
        audioPath = customAudioPath.orEmpty(),
        spellingSkills = emptyList(),
        difficultyLabel = "",
        category = "وحدة مخصصة",
        isRecycledReview = isRecycledReview,
        ruleHint = ruleHint,
        highlightPart = highlightPart
    )

    companion object {
        const val ACHIEVEMENT_FIRST_STEP = "ACH_FIRST_STEP"
        const val CUSTOM_UNIT_PREFIX = "CU_"

        fun currentLocalDateIso(): String {
            val cal = Calendar.getInstance()
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            val day = cal.get(Calendar.DAY_OF_MONTH)
            return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        }
    }
}
