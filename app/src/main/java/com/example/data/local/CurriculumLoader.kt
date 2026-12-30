package com.example.data.local

import android.content.Context
import com.example.data.model.CurriculumData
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
            val unitsJson = readAssetText("data/units.json")
            val wordsJson = readAssetText("data/words.json")
            val sentencesJson = readAssetText("data/sentences.json")

            val unitsType = Types.newParameterizedType(List::class.java, UnitInfo::class.java)
            val wordsType = Types.newParameterizedType(List::class.java, WordItem::class.java)
            val sentencesType = Types.newParameterizedType(List::class.java, SentenceItem::class.java)

            val units = moshi.adapter<List<UnitInfo>>(unitsType).fromJson(unitsJson)
                ?.sortedBy { it.order } ?: emptyList()
            val words = moshi.adapter<List<WordItem>>(wordsType).fromJson(wordsJson) ?: emptyList()
            val sentences = moshi.adapter<List<SentenceItem>>(sentencesType).fromJson(sentencesJson) ?: emptyList()

            return CurriculumData(
                units = units,
                words = words,
                sentences = sentences
            ).also { cachedCurriculum = it }
        }
    }

    private fun readAssetText(assetPath: String): String {
        return context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}
