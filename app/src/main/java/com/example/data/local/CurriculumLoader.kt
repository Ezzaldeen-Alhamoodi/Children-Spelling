package com.example.data.local

import android.content.Context
import com.example.data.model.CurriculumData
import com.example.data.model.LevelInfo
import com.example.data.model.SentenceItem
import com.example.data.model.SubjectContentFile
import com.example.data.model.SubjectData
import com.example.data.model.SubjectInfo
import com.example.data.model.UnitInfo
import com.example.data.model.WordItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class CurriculumLoader(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var cachedCurriculum: CurriculumData? = null

    fun loadCurriculum(): CurriculumData {
        cachedCurriculum?.let { return it }
        synchronized(this) {
            cachedCurriculum?.let { return it }

            val levelsType = Types.newParameterizedType(List::class.java, LevelInfo::class.java)
            val unitsType = Types.newParameterizedType(List::class.java, UnitInfo::class.java)
            val wordsType = Types.newParameterizedType(List::class.java, WordItem::class.java)
            val sentencesType = Types.newParameterizedType(List::class.java, SentenceItem::class.java)

            val levelsAdapter = moshi.adapter<List<LevelInfo>>(levelsType)
            val unitsAdapter = moshi.adapter<List<UnitInfo>>(unitsType)
            val wordsAdapter = moshi.adapter<List<WordItem>>(wordsType)
            val sentencesAdapter = moshi.adapter<List<SentenceItem>>(sentencesType)

            val levels = loadLevelsManifest(levelsAdapter)

            val allUnits = mutableListOf<UnitInfo>()
            val allWords = mutableListOf<WordItem>()
            val allSentences = mutableListOf<SentenceItem>()

            for (level in levels) {
                val levelUnits = unitsAdapter.fromJson(readAssetText(level.unitsFile))
                    ?.map { unit -> unit.copy(levelId = level.id, subjectId = null) }
                    .orEmpty()
                val levelWords = wordsAdapter.fromJson(readAssetText(level.wordsFile)).orEmpty()
                val levelSentences = sentencesAdapter.fromJson(readAssetText(level.sentencesFile)).orEmpty()

                allUnits.addAll(levelUnits)
                allWords.addAll(levelWords)
                allSentences.addAll(levelSentences)
            }

            val subjects = loadSchoolSubjects()

            return CurriculumData(
                levels = levels.sortedBy { it.order },
                units = allUnits.sortedBy { it.order },
                words = allWords,
                sentences = allSentences,
                subjects = subjects
            ).also { cachedCurriculum = it }
        }
    }

    private fun loadSchoolSubjects(): List<SubjectData> {
        val subjectsType = Types.newParameterizedType(List::class.java, SubjectInfo::class.java)
        val subjectsAdapter = moshi.adapter<List<SubjectInfo>>(subjectsType)
        val contentAdapter = moshi.adapter(SubjectContentFile::class.java)

        val manifestText = runCatching { readAssetText(SUBJECTS_MANIFEST_PATH) }.getOrNull()
        if (manifestText.isNullOrBlank()) return emptyList()

        val manifestEntries = subjectsAdapter.fromJson(manifestText).orEmpty().sortedBy { it.order }
        return manifestEntries.mapNotNull { subjectInfo ->
            val contentText = runCatching { readAssetText(subjectInfo.contentFile) }.getOrNull()
                ?: return@mapNotNull null
            val content = contentAdapter.fromJson(contentText) ?: return@mapNotNull null
            val normalizedUnits = content.units.map { unit ->
                val resolvedTierId = unit.tierId?.takeIf { it.isNotBlank() } ?: unit.levelId
                unit.copy(
                    subjectId = subjectInfo.id,
                    tierId = resolvedTierId,
                    levelId = resolvedTierId
                )
            }.sortedBy { it.order }

            SubjectData(
                subject = subjectInfo,
                tiers = content.tiers.sortedBy { it.order },
                units = normalizedUnits,
                words = content.words,
                sentences = content.sentences
            )
        }
    }

    private fun loadLevelsManifest(
        levelsAdapter: com.squareup.moshi.JsonAdapter<List<LevelInfo>>
    ): List<LevelInfo> {
        val manifestText = runCatching { readAssetText(LEVELS_MANIFEST_PATH) }.getOrNull()
        if (!manifestText.isNullOrBlank()) {
            val parsed = levelsAdapter.fromJson(manifestText).orEmpty()
            if (parsed.isNotEmpty()) {
                return parsed.sortedBy { it.order }
            }
        }
        // Safe fallback if a future build only bundles legacy flat files
        return listOf(
            LevelInfo(
                id = "L01",
                order = 1,
                title = "المستوى الأول: الانطلاقة المتينة",
                topicSummary = "الوحدات التأسيسية للإملاء العربي",
                accentKey = "teal",
                unitsFile = "data/units.json",
                wordsFile = "data/words.json",
                sentencesFile = "data/sentences.json"
            )
        )
    }

    private fun readAssetText(assetPath: String): String {
        return context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    companion object {
        const val LEVELS_MANIFEST_PATH = "data/levels.json"
        const val SUBJECTS_MANIFEST_PATH = "data/subjects/subjects.json"
    }
}
