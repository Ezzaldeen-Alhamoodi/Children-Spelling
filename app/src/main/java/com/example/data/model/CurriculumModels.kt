package com.example.data.model

import com.squareup.moshi.JsonClass

enum class StageType {
    WORDS,
    PHRASES,
    APPLIED,
    REVIEW
}

enum class PracticeItemType {
    WORD,
    SENTENCE
}

enum class SelfAssessmentStatus {
    MASTERED,
    MISTAKE,
    NEEDS_REVIEW
}

enum class PracticeInputMode {
    NOTEBOOK,
    KEYBOARD
}

enum class LevelStatus {
    LOCKED,
    AVAILABLE,
    IN_PROGRESS,
    COMPLETED
}

enum class UnitStatus {
    LOCKED,
    AVAILABLE,
    IN_PROGRESS,
    COMPLETED
}

enum class StageStatus {
    LOCKED,
    AVAILABLE,
    COMPLETED
}

enum class SchoolTier {
    ELEMENTARY,
    PREPARATORY,
    SECONDARY
}

@JsonClass(generateAdapter = true)
data class LevelInfo(
    val id: String,
    val order: Int,
    val title: String,
    val topicSummary: String,
    val accentKey: String = "teal",
    val unitsFile: String,
    val wordsFile: String,
    val sentencesFile: String,
    val schemaVersion: Int = 1
)

@JsonClass(generateAdapter = true)
data class SubjectInfo(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val accentKey: String = "indigo",
    val iconKey: String = "math",
    val contentFile: String,
    val schemaVersion: Int = 1
)

@JsonClass(generateAdapter = true)
data class SubjectTierInfo(
    val id: String,
    val order: Int,
    val tierKey: String,
    val title: String,
    val subtitle: String,
    val accentKey: String = "teal"
) {
    val schoolTier: SchoolTier
        get() = when (tierKey) {
            "ELEMENTARY" -> SchoolTier.ELEMENTARY
            "PREPARATORY" -> SchoolTier.PREPARATORY
            "SECONDARY" -> SchoolTier.SECONDARY
            else -> SchoolTier.ELEMENTARY
        }
}

@JsonClass(generateAdapter = true)
data class StageInfo(
    val id: String,
    val unitId: String,
    val order: Int,
    val type: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val recycledWordIds: List<String> = emptyList(),
    val ruleHint: String? = null
) {
    val stageType: StageType
        get() = when (type) {
            "WORDS" -> StageType.WORDS
            "PHRASES" -> StageType.PHRASES
            "APPLIED" -> StageType.APPLIED
            "REVIEW" -> StageType.REVIEW
            else -> StageType.WORDS
        }
}

@JsonClass(generateAdapter = true)
data class UnitInfo(
    val id: String,
    val levelId: String = "L01",
    val order: Int,
    val title: String,
    val topic: String,
    val description: String,
    val difficultyLevel: Int,
    val difficultyLabel: String,
    val accentKey: String,
    val achievementTitle: String,
    val achievementDescription: String,
    val stages: List<StageInfo>,
    val subjectId: String? = null,
    val tierId: String? = null,
    val tierOrder: Int = 1,
    val schemaVersion: Int = 1
) {
    val isSubjectUnit: Boolean
        get() = !subjectId.isNullOrBlank()
}

@JsonClass(generateAdapter = true)
data class WordItem(
    val id: String,
    val word: String,
    val displayWord: String,
    val unitId: String,
    val stageId: String,
    val difficulty: Int,
    val difficultyLabel: String,
    val category: String,
    val spellingSkills: List<String> = emptyList(),
    val audio: String,
    val reviewEligible: Boolean = true,
    val ruleHint: String? = null,
    val highlightPart: String? = null,
    val schemaVersion: Int = 1
)

@JsonClass(generateAdapter = true)
data class SentenceItem(
    val id: String,
    val sentence: String,
    val displaySentence: String,
    val unitId: String,
    val stageId: String,
    val knownWords: List<String> = emptyList(),
    val newWords: List<String> = emptyList(),
    val wordCount: Int = 0,
    val spellingSkills: List<String> = emptyList(),
    val audio: String,
    val ruleHint: String? = null,
    val highlightPart: String? = null,
    val schemaVersion: Int = 1
)

@JsonClass(generateAdapter = true)
data class SubjectContentFile(
    val subjectId: String,
    val tiers: List<SubjectTierInfo>,
    val units: List<UnitInfo>,
    val words: List<WordItem>,
    val sentences: List<SentenceItem>,
    val schemaVersion: Int = 1
)

data class SubjectData(
    val subject: SubjectInfo,
    val tiers: List<SubjectTierInfo>,
    val units: List<UnitInfo>,
    val words: List<WordItem>,
    val sentences: List<SentenceItem>
)

data class PracticeItem(
    val id: String,
    val type: PracticeItemType,
    val plainText: String,
    val displayText: String,
    val unitId: String,
    val stageId: String,
    val audioPath: String,
    val spellingSkills: List<String>,
    val knownWords: List<String> = emptyList(),
    val newWords: List<String> = emptyList(),
    val difficultyLabel: String = "",
    val category: String = "",
    val isRecycledReview: Boolean = false,
    val ruleHint: String? = null,
    val highlightPart: String? = null
)

data class CurriculumData(
    val levels: List<LevelInfo> = emptyList(),
    val units: List<UnitInfo>,
    val words: List<WordItem>,
    val sentences: List<SentenceItem>,
    val subjects: List<SubjectData> = emptyList()
) {
    val subjectUnits: List<UnitInfo>
        get() = subjects.flatMap { it.units }

    val subjectWords: List<WordItem>
        get() = subjects.flatMap { it.words }

    val subjectSentences: List<SentenceItem>
        get() = subjects.flatMap { it.sentences }

    val allUnits: List<UnitInfo>
        get() = units + subjectUnits

    val allWords: List<WordItem>
        get() = words + subjectWords

    val allSentences: List<SentenceItem>
        get() = sentences + subjectSentences
}

object ArabicNumberFormatter {
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun format(value: Int): String {
        val raw = value.toString()
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') {
                sb.append(arabicDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatPercent(fraction: Float): String {
        val clamped = (fraction.coerceIn(0f, 1f) * 100f).toInt()
        return "${format(clamped)}٪"
    }
}
