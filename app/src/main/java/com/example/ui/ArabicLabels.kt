package com.example.ui

import com.example.data.model.LevelStatus
import com.example.data.model.PracticeItemType
import com.example.data.model.SelfAssessmentStatus
import com.example.data.model.StageStatus
import com.example.data.model.StageType
import com.example.data.model.UnitStatus

/**
 * فصل واضح بين المعرّفات والحقول التقنية الداخلية وبين التسميات العربية الفصحى المعروضة للطفل.
 */
object ArabicLabels {

    fun difficultyLevelLabel(difficulty: Int): String = when (difficulty) {
        1 -> "الدرجة الأولى"
        2 -> "الدرجة الثانية"
        3 -> "الدرجة الثالثة"
        else -> "الدرجة الأولى"
    }

    fun difficultyWithTitle(difficultyLabel: String, fallbackDifficulty: Int = 1): String {
        val label = difficultyLabel.ifBlank { difficultyLevelLabel(fallbackDifficulty) }
        return "درجة الصعوبة: $label"
    }

    fun categoryWithTitle(category: String): String = "التصنيف: $category"

    fun practiceItemBadge(type: PracticeItemType): String = when (type) {
        PracticeItemType.WORD -> "كلمة للإملاء"
        PracticeItemType.SENTENCE -> "جملة للإملاء"
    }

    fun reviewItemShortType(type: PracticeItemType): String = when (type) {
        PracticeItemType.WORD -> "كلمة"
        PracticeItemType.SENTENCE -> "جملة"
    }

    fun stageTypeLabel(type: StageType): String = when (type) {
        StageType.WORDS -> "إملاء الكلمات المفردة"
        StageType.PHRASES -> "دمج الكلمات في جمل"
        StageType.APPLIED -> "الإملاء التطبيقي"
        StageType.REVIEW -> "المراجعة والتثبيت"
    }

    fun levelStatusLabel(status: LevelStatus): String = when (status) {
        LevelStatus.AVAILABLE -> "متاح"
        LevelStatus.IN_PROGRESS -> "قيد التقدم"
        LevelStatus.COMPLETED -> "مكتمل"
        LevelStatus.LOCKED -> "يُفتح بعد المستوى السابق"
    }

    fun unitStatusLabel(status: UnitStatus): String = when (status) {
        UnitStatus.AVAILABLE -> "متاحة"
        UnitStatus.IN_PROGRESS -> "قيد التقدم"
        UnitStatus.COMPLETED -> "مكتملة"
        UnitStatus.LOCKED -> "تُفتح بعد الوحدة السابقة"
    }

    fun stageStatusLabel(status: StageStatus): String = when (status) {
        StageStatus.AVAILABLE -> "جاهزة للتدريب"
        StageStatus.COMPLETED -> "مكتملة"
        StageStatus.LOCKED -> "مغلقة مؤقتاً"
    }

    fun selfAssessmentFeedback(status: SelfAssessmentStatus): String = when (status) {
        SelfAssessmentStatus.MASTERED -> "أحسنت يا بطل! إجابة رائعة، هيا نواصل التدريب!"
        SelfAssessmentStatus.MISTAKE -> "أحسنت المحاولة! أضفناها للمراجعة لنُتقنها معاً."
        SelfAssessmentStatus.NEEDS_REVIEW -> "اختيار ذكي! أضفناها إلى قائمة المراجعة لتتدرب عليها لاحقاً."
    }

    fun selfAssessmentBadge(status: SelfAssessmentStatus): String = when (status) {
        SelfAssessmentStatus.MASTERED -> "مُتقَنة"
        SelfAssessmentStatus.MISTAKE -> "أُضيفت للمراجعة"
        SelfAssessmentStatus.NEEDS_REVIEW -> "للمراجعة لاحقاً"
    }

    const val GENERIC_LOAD_ERROR = "حدث خطأ بسيط أثناء تحميل المحتوى، يرجى المحاولة مرة أخرى."
    const val GENERIC_SAVE_ERROR = "تعذر حفظ التقدم مؤقتاً، لا تقلق يمكنك المحاولة مجدداً."
    const val LOADING_PRACTICE = "جارٍ تجهيز التدريب…"
    const val RECYCLED_REVIEW_BADGE = "مراجعة وتثبيت"
    const val CUSTOM_REVIEW_COMPLETED_BADGE = "مراجعة رائعة!"
    const val CUSTOM_REVIEW_COMPLETED_SUBTITLE = "أكملت مراجعة قائمتك الخاصة بنجاح! واصل التدريب لتثبت مهاراتك."
    const val NEW_BADGE_PREFIX = "وسام جديد:"
    const val RULE_HINT_TITLE = "تلميح القاعدة الإملائية:"
    const val SELF_ASSESSMENT_PROMPT = "كيف كانت كتابتك في الدفتر؟ اختر لتنتقل للتدريب التالي:"
}
