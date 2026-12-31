package com.example.data.backup

import com.example.data.local.db.JourneyMetaEntity
import com.example.data.model.PracticeInputMode
import com.example.data.model.PracticeItemType
import com.example.data.model.SelfAssessmentStatus
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

enum class BackupRestoreMode {
    OVERWRITE,
    MERGE
}

@JsonClass(generateAdapter = true)
data class BackupCompletedStage(
    val stageId: String,
    val unitId: String,
    val completedAt: Long = System.currentTimeMillis(),
    val starsAwarded: Int = 1
)

@JsonClass(generateAdapter = true)
data class BackupPracticedItem(
    val itemId: String,
    val itemType: String,
    val unitId: String,
    val stageId: String,
    val practicedCount: Int = 1,
    val lastPracticedAt: Long = System.currentTimeMillis(),
    val assessmentStatus: String = SelfAssessmentStatus.MASTERED.name,
    val lastPracticeMode: String = PracticeInputMode.NOTEBOOK.name
)

@JsonClass(generateAdapter = true)
data class BackupReviewItem(
    val itemId: String,
    val itemType: String,
    val addedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupAchievement(
    val achievementId: String,
    val unitId: String,
    val title: String,
    val description: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupCustomWord(
    val wordId: String,
    val word: String,
    val displayWord: String,
    val ruleHint: String? = null,
    val highlightPart: String? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupCustomUnit(
    val unitId: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val words: List<BackupCustomWord> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpellingBackupPayload(
    val appId: String = "",
    val schemaVersion: Int = 0,
    val exportedAt: Long = 0L,
    val totalStars: Int = 0,
    val goldCoins: Int = 0,
    val lastUnitId: String = "U01",
    val lastStageId: String = "U01_S1",
    val studentName: String = "",
    val selectedAvatarId: String = com.example.data.model.ShopCatalog.DEFAULT_AVATAR_ID,
    val selectedThemeId: String = com.example.data.model.ShopCatalog.DEFAULT_THEME_ID,
    val selectedTitleId: String = com.example.data.model.ShopCatalog.DEFAULT_TITLE_ID,
    val ownedShopItemIds: List<String> = emptyList(),
    val completedStages: List<BackupCompletedStage> = emptyList(),
    val practicedItems: List<BackupPracticedItem> = emptyList(),
    val reviewItems: List<BackupReviewItem> = emptyList(),
    val achievements: List<BackupAchievement> = emptyList(),
    val customUnits: List<BackupCustomUnit> = emptyList()
) {
    companion object {
        const val EXPECTED_APP_ID = "rihlat_al_imla"
    }
}

data class BackupPreviewSummary(
    val schemaVersion: Int,
    val totalStars: Int,
    val completedStagesCount: Int,
    val practicedItemsCount: Int,
    val reviewItemsCount: Int,
    val customUnitsCount: Int,
    val customWordsCount: Int
)

sealed class BackupValidationResult {
    data class Valid(
        val payload: SpellingBackupPayload,
        val summary: BackupPreviewSummary
    ) : BackupValidationResult()

    data class Invalid(val arabicMessage: String) : BackupValidationResult()
}

object ProgressBackupSerializer {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(SpellingBackupPayload::class.java).indent("  ")

    private val validItemTypes = PracticeItemType.entries.map { it.name }.toSet()
    private val validStatuses = SelfAssessmentStatus.entries.map { it.name }.toSet()
    private val validPracticeModes = PracticeInputMode.entries.map { it.name }.toSet()

    fun encode(payload: SpellingBackupPayload): String {
        return adapter.toJson(payload)
    }

    fun parseAndValidate(rawJson: String): BackupValidationResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return BackupValidationResult.Invalid("الملف فارغ ولا يحتوي على نسخة احتياطية صالحة.")
        }
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) {
            return BackupValidationResult.Invalid("صيغة الملف غير صحيحة. يرجى اختيار ملف نسخة احتياطية من تطبيق «عبقري الإملاء».")
        }

        val payload = try {
            adapter.fromJson(trimmed)
        } catch (_: Exception) {
            null
        } ?: return BackupValidationResult.Invalid("تعذر قراءة ملف النسخة الاحتياطية لأنه تالف أو غير متوافق.")

        if (payload.appId != SpellingBackupPayload.EXPECTED_APP_ID) {
            return BackupValidationResult.Invalid("هذا الملف لا يخص تطبيق «عبقري الإملاء». لم يتم تغيير أي بيانات.")
        }
        if (payload.schemaVersion < 1 || payload.schemaVersion > JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION) {
            return BackupValidationResult.Invalid("إصدار النسخة الاحتياطية غير مدعوم حالياً. لم يتم تعديل تقدم الطفل.")
        }
        if (payload.totalStars < 0 || payload.goldCoins < 0) {
            return BackupValidationResult.Invalid("بيانات النجوم داخل الملف غير صالحة. لم يتم تغيير أي بيانات.")
        }

        for (stage in payload.completedStages) {
            if (stage.stageId.isBlank() || stage.unitId.isBlank() || stage.starsAwarded < 0) {
                return BackupValidationResult.Invalid("بيانات المراحل المكتملة في الملف غير مكتملة أو تالفة.")
            }
        }
        for (item in payload.practicedItems) {
            if (item.itemId.isBlank() || item.unitId.isBlank() || item.stageId.isBlank() ||
                item.itemType !in validItemTypes || item.assessmentStatus !in validStatuses ||
                item.lastPracticeMode !in validPracticeModes || item.practicedCount < 0
            ) {
                return BackupValidationResult.Invalid("بيانات التقييم والتدريبات في الملف غير صالحة.")
            }
        }
        for (review in payload.reviewItems) {
            if (review.itemId.isBlank() || review.itemType !in validItemTypes) {
                return BackupValidationResult.Invalid("بيانات قائمة المراجعة في الملف غير صالحة.")
            }
        }
        for (achievement in payload.achievements) {
            if (achievement.achievementId.isBlank() || achievement.title.isBlank()) {
                return BackupValidationResult.Invalid("بيانات الأوسمة في الملف غير مكتملة.")
            }
        }
        for (customUnit in payload.customUnits) {
            if (customUnit.unitId.isBlank() || customUnit.title.isBlank()) {
                return BackupValidationResult.Invalid("إحدى الوحدات المخصصة في الملف تفتقد العنوان أو المعرّف.")
            }
            for (word in customUnit.words) {
                if (word.wordId.isBlank() || word.word.isBlank()) {
                    return BackupValidationResult.Invalid("إحدى كلمات الوحدة المخصصة في الملف غير مكتملة.")
                }
            }
        }

        val summary = BackupPreviewSummary(
            schemaVersion = payload.schemaVersion,
            totalStars = payload.totalStars,
            completedStagesCount = payload.completedStages.size,
            practicedItemsCount = payload.practicedItems.size,
            reviewItemsCount = payload.reviewItems.size,
            customUnitsCount = payload.customUnits.size,
            customWordsCount = payload.customUnits.sumOf { it.words.size }
        )
        return BackupValidationResult.Valid(payload = payload, summary = summary)
    }
}
