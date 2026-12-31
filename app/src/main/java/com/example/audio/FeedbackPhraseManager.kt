package com.example.audio

import com.example.data.model.ShopCatalog
import kotlin.random.Random

/**
 * Anti-repetition shuffle-bag manager for warm, child-friendly Modern Standard Arabic
 * spoken and written encouragement phrases, with light natural student-name personalization.
 */
class FeedbackPhraseManager(
    private val random: Random = Random.Default
) {
    private val praiseBag = ArrayDeque<String>()
    private val mistakeBag = ArrayDeque<String>()

    private var lastPraise: String? = null
    private var lastMistake: String? = null
    private var praiseCallCount: Int = 0
    private var mistakeCallCount: Int = 0

    @Synchronized
    fun nextPraise(studentName: String = ""): String {
        if (praiseBag.isEmpty()) {
            refillBag(source = PRAISE_PHRASES, target = praiseBag, lastReturned = lastPraise)
        }
        val phrase = praiseBag.removeFirst()
        lastPraise = phrase
        praiseCallCount += 1

        val cleanName = ShopCatalog.sanitizeStudentName(studentName)
        return if (cleanName.isNotEmpty() && praiseCallCount % 2 == 1) {
            personalizePhrase(phrase = phrase, cleanName = cleanName)
        } else {
            phrase
        }
    }

    @Synchronized
    fun nextMistake(studentName: String = ""): String {
        if (mistakeBag.isEmpty()) {
            refillBag(source = MISTAKE_PHRASES, target = mistakeBag, lastReturned = lastMistake)
        }
        val phrase = mistakeBag.removeFirst()
        lastMistake = phrase
        mistakeCallCount += 1

        val cleanName = ShopCatalog.sanitizeStudentName(studentName)
        return if (cleanName.isNotEmpty() && mistakeCallCount % 3 == 1) {
            personalizePhrase(phrase = phrase, cleanName = cleanName)
        } else {
            phrase
        }
    }

    fun dailyGoalCelebrationSpeech(studentName: String = ""): String {
        val cleanName = ShopCatalog.sanitizeStudentName(studentName)
        return if (cleanName.isNotEmpty()) {
            "أنجزت هدف اليوم يا $cleanName! بارك الله فيك!"
        } else {
            DAILY_GOAL_CELEBRATION_SPEECH
        }
    }

    private fun personalizePhrase(phrase: String, cleanName: String): String {
        return when {
            phrase.contains("يا بطل الإملاء") -> phrase.replaceFirst("يا بطل الإملاء", "يا $cleanName")
            phrase.contains("يا عبقري") -> phrase.replaceFirst("يا عبقري", "يا $cleanName")
            phrase.contains("يا بطل") -> phrase.replaceFirst("يا بطل", "يا $cleanName")
            else -> "يا $cleanName، $phrase"
        }
    }

    private fun refillBag(
        source: List<String>,
        target: ArrayDeque<String>,
        lastReturned: String?
    ) {
        val shuffled = source.toMutableList()
        shuffled.shuffle(random)
        if (lastReturned != null && shuffled.size > 1 && shuffled.first() == lastReturned) {
            val swapIndex = random.nextInt(1, shuffled.size)
            val tmp = shuffled[0]
            shuffled[0] = shuffled[swapIndex]
            shuffled[swapIndex] = tmp
        }
        target.addAll(shuffled)
    }

    companion object {
        val PRAISE_PHRASES: List<String> = listOf(
            "أحسنت يا عبقري!",
            "بارك الله فيك!",
            "ممتاز يا بطل الإملاء!",
            "رائع جداً، كتابتك متقنة!",
            "ما شاء الله، إبداع حقيقي!",
            "عمل رائع، واصل التميز!",
            "أنت نجم الإملاء اليوم!",
            "إجابة صحيحة وجميلة جداً!",
            "تألقت في هذه الكلمة يا بطل!",
            "إملاء متقن ويد ماهرة!",
            "برافو يا عبقري، خطوة ذكية للأمام!",
            "يا لك من كاتب ماهر ومبدع!",
            "أبدعت بحق، إلى الأمام دائماً!",
            "مدهش جداً، أنت تتقن لغة الضاد!"
        )

        val MISTAKE_PHRASES: List<String> = listOf(
            "محاولة جيدة! هيا نجعلها أفضل في المرة القادمة.",
            "لا بأس يا بطل، كل محاولة تقربك من الإتقان!",
            "أنت قريب جداً من الصواب، واصل التدريب!",
            "بداية موفقة، سنتقنها معاً بالتدريب!",
            "لا تقلق يا عبقري، الأخطاء تعلمنا كيف نكتب بشكل أجمل!",
            "شجاعة رائعة في المحاولة! انظر للكتابة الصحيحة وتأملها بهدوء.",
            "كل عبقري يتعلم بالتجربة، وأنت تتقدم بسرعة!",
            "محاولة جميلة جداً! القليل من التدريب وستكتبها بإتقان.",
            "أحسنت لأنك حاولت! هيا نحفظ شكلها الصحيح معاً.",
            "أنت على الطريق الصحيح يا بطل، لا تتوقف عن المحاولة!",
            "خطوة مفيدة في التعلم! ستتألق فيها في المرة القادمة.",
            "جميل أن نتعلم شيئاً جديداً اليوم، أنت تستطيع إتقانها!"
        )

        const val DAILY_GOAL_CELEBRATION_SPEECH = "أنجزت هدف اليوم يا عبقري! بارك الله فيك!"
    }
}
