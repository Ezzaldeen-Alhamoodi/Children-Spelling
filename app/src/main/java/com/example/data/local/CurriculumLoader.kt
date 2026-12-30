package com.example.data.local

import android.content.Context
import com.example.data.model.CurriculumData
import com.example.data.model.LevelInfo
import com.example.data.model.SentenceItem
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
                    ?.map { unit -> if (unit.levelId.isBlank()) unit.copy(levelId = level.id) else unit.copy(levelId = level.id) }
                    .orEmpty()
                val levelWords = wordsAdapter.fromJson(readAssetText(level.wordsFile)).orEmpty()
                val levelSentences = sentencesAdapter.fromJson(readAssetText(level.sentencesFile)).orEmpty()

                allUnits.addAll(levelUnits)
                allWords.addAll(levelWords)
                allSentences.addAll(levelSentences)
            }

            return CurriculumData(
                levels = levels.sortedBy { it.order },
                units = allUnits.sortedBy { it.order },
                words = allWords,
                sentences = allSentences
            ).also { cachedCurriculum = it }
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
    }
}
