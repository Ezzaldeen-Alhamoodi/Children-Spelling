package com.example.data.repository

import com.example.data.local.db.PracticedItemEntity
import com.example.data.model.CurriculumData
import com.example.data.model.SelfAssessmentStatus

data class SkillMasteryUi(
    val skillKey: String,
    val arabicTitle: String,
    val totalItemsCount: Int,
    val practicedCount: Int,
    val masteredCount: Int,
    val needsPracticeCount: Int,
    val masteryFraction: Float,
    val isWeak: Boolean,
    val supportiveMessage: String,
    val practiceItemIds: List<String>
)

private data class SkillBucketSpec(
    val key: String,
    val arabicTitle: String,
    val matcher: (String) -> Boolean
)

object SkillMasteryCalculator {

    private val skillBuckets = listOf(
        SkillBucketSpec(
            key = "HAMZA",
            arabicTitle = "الهمزة",
            matcher = { skill -> skill.contains("همزة") || skill.contains("الهمزة") }
        ),
        SkillBucketSpec(
            key = "TAA_MARBUTA",
            arabicTitle = "التاء المربوطة",
            matcher = { skill -> skill.contains("التاء المربوطة") }
        ),
        SkillBucketSpec(
            key = "TAA_MAFTUHA",
            arabicTitle = "التاء المفتوحة",
            matcher = { skill -> skill.contains("التاء المفتوحة") }
        ),
        SkillBucketSpec(
            key = "SHADDA",
            arabicTitle = "الشدة",
            matcher = { skill -> skill.contains("الشدة") }
        ),
        SkillBucketSpec(
            key = "MUDOOD",
            arabicTitle = "المدود",
            matcher = { skill -> skill.contains("المد") || skill.contains("ألف المد") }
        ),
        SkillBucketSpec(
            key = "TANWEEN",
            arabicTitle = "التنوين",
            matcher = { skill -> skill.contains("التنوين") || skill.contains("تنوين") }
        )
    )

    fun calculate(
        curriculum: CurriculumData,
        practicedItems: List<PracticedItemEntity>,
        reviewItemIds: Set<String>
    ): List<SkillMasteryUi> {
        val practicedById = practicedItems.associateBy { it.itemId }

        val allItemsWithSkills: List<Pair<String, List<String>>> = buildList {
            curriculum.allWords.forEach { add(it.id to it.spellingSkills) }
            curriculum.allSentences.forEach { add(it.id to it.spellingSkills) }
        }

        return skillBuckets.map { bucket ->
            val matchingItemIds = allItemsWithSkills
                .filter { (_, skills) -> skills.any(bucket.matcher) }
                .map { it.first }
                .distinct()

            var practicedCount = 0
            var masteredCount = 0
            var needsPracticeCount = 0
            val weakIds = mutableListOf<String>()
            val unpracticedIds = mutableListOf<String>()

            for (itemId in matchingItemIds) {
                val record = practicedById[itemId]
                val inReview = itemId in reviewItemIds
                if (record != null) {
                    practicedCount++
                    val isMastered = record.assessmentStatus == SelfAssessmentStatus.MASTERED.name && !inReview
                    if (isMastered) {
                        masteredCount++
                    } else {
                        needsPracticeCount++
                        weakIds.add(itemId)
                    }
                } else if (inReview) {
                    needsPracticeCount++
                    weakIds.add(itemId)
                } else {
                    unpracticedIds.add(itemId)
                }
            }

            val masteryFraction = if (practicedCount == 0) {
                0f
            } else {
                (masteredCount.toFloat() / practicedCount.toFloat()).coerceIn(0f, 1f)
            }

            val isWeak = needsPracticeCount > 0 || (practicedCount > 0 && masteryFraction < 0.75f)

            val supportiveMessage = when {
                practicedCount == 0 && needsPracticeCount == 0 ->
                    "لم يبدأ التدريب على هذه المهارة بعد؛ بداية لطيفة تنتظره!"
                needsPracticeCount == 0 && masteryFraction >= 0.85f ->
                    "إتقان رائع! ثقة واضحة في كتابة هذه المهارة."
                masteryFraction >= 0.65f ->
                    "تقدّم جميل ومشجّع؛ القليل من المراجعة يثبّت الإتقان."
                else ->
                    "تحتاج مزيداً من التدريب الهادئ، وبالتكرار سيُتقنها بثقة."
            }

            // Prioritize weak/review items first, then unpracticed items, then all matching items
            val recommendedIds = buildList {
                addAll(weakIds)
                addAll(unpracticedIds)
                if (isEmpty()) addAll(matchingItemIds)
            }.distinct()

            SkillMasteryUi(
                skillKey = bucket.key,
                arabicTitle = bucket.arabicTitle,
                totalItemsCount = matchingItemIds.size,
                practicedCount = practicedCount,
                masteredCount = masteredCount,
                needsPracticeCount = needsPracticeCount,
                masteryFraction = masteryFraction,
                isWeak = isWeak,
                supportiveMessage = supportiveMessage,
                practiceItemIds = recommendedIds
            )
        }
    }
}
