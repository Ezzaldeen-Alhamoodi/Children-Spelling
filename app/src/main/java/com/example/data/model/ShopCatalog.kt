package com.example.data.model

enum class ShopCategory {
    AVATAR,
    THEME,
    TITLE
}

data class ShopItem(
    val id: String,
    val category: ShopCategory,
    val title: String,
    val description: String,
    val priceCoins: Int,
    val isStarter: Boolean = false
)

sealed class ShopPurchaseResult {
    data class Success(
        val item: ShopItem,
        val remainingCoins: Int
    ) : ShopPurchaseResult()

    data class InsufficientCoins(
        val item: ShopItem,
        val missingCoins: Int
    ) : ShopPurchaseResult()

    data class AlreadyOwned(
        val item: ShopItem
    ) : ShopPurchaseResult()

    data object ItemNotFound : ShopPurchaseResult()
}

sealed class ShopEquipResult {
    data class Success(val item: ShopItem) : ShopEquipResult()
    data class NotOwned(val item: ShopItem) : ShopEquipResult()
    data object ItemNotFound : ShopEquipResult()
}

object ShopCatalog {
    const val DEFAULT_AVATAR_ID = "avatar_little_genius"
    const val DEFAULT_THEME_ID = "theme_bright_morning"
    const val DEFAULT_TITLE_ID = "title_spelling_hero"
    const val STARTER_OWNED_IDS_CSV =
        "$DEFAULT_AVATAR_ID,$DEFAULT_THEME_ID,$DEFAULT_TITLE_ID"

    const val MAX_STUDENT_NAME_LENGTH = 25
    const val FALLBACK_VOCATIVE_NAME = "عبقري"
    const val FALLBACK_DISPLAY_NAME = "بطل الإملاء"

    val avatars: List<ShopItem> = listOf(
        ShopItem(
            id = DEFAULT_AVATAR_ID,
            category = ShopCategory.AVATAR,
            title = "العبقري الصغير",
            description = "شخصية «عبقري الإملاء» المرحة المحبة للكتاب ولغة الضاد.",
            priceCoins = 0,
            isStarter = true
        ),
        ShopItem(
            id = "avatar_smart_explorer",
            category = ShopCategory.AVATAR,
            title = "المستكشف الذكي",
            description = "مستكشف مغامر يبحث عن الكلمات الجميلة والقواعد المدهشة.",
            priceCoins = 40
        ),
        ShopItem(
            id = "avatar_creative_reader",
            category = ShopCategory.AVATAR,
            title = "القارئة المبدعة",
            description = "قارئة متألقة تعشق القصص العربية والكتابة الصحيحة.",
            priceCoins = 50
        ),
        ShopItem(
            id = "avatar_astronaut",
            category = ShopCategory.AVATAR,
            title = "رائد الفضاء",
            description = "ينطلق بين النجوم والكواكب في رحلة إملاء فضائية رائعة.",
            priceCoins = 75
        ),
        ShopItem(
            id = "avatar_wise_owl",
            category = ShopCategory.AVATAR,
            title = "البومة الحكيمة",
            description = "صديقة المعرفة والتركيز التي تتقن الهمزات والتشكيل بدقة.",
            priceCoins = 100
        ),
        ShopItem(
            id = "avatar_brave_lion",
            category = ShopCategory.AVATAR,
            title = "الأسد الشجاع",
            description = "بطل واثق لا يخشى الكلمات الصعبة ويتحدى كل المستويات.",
            priceCoins = 120
        )
    )

    val themes: List<ShopItem> = listOf(
        ShopItem(
            id = DEFAULT_THEME_ID,
            category = ShopCategory.THEME,
            title = "الصباح المشرق",
            description = "ألوان الفيروز الدافئ والورق الكريمي المريح للعين.",
            priceCoins = 0,
            isStarter = true
        ),
        ShopItem(
            id = "theme_spring_garden",
            category = ShopCategory.THEME,
            title = "حديقة الربيع",
            description = "أخضر عشبي مبهج مع لمسات زهرية ربيعية ناعمة.",
            priceCoins = 60
        ),
        ShopItem(
            id = "theme_coral_sea",
            category = ShopCategory.THEME,
            title = "بحر المرجان",
            description = "أزرق بحري صافٍ مع ألوان المرجان المشرقة والحيوية.",
            priceCoins = 80
        ),
        ShopItem(
            id = "theme_golden_desert",
            category = ShopCategory.THEME,
            title = "رمال الصحراء الذهبية",
            description = "دفء الذهب والكهرمان العربي المستوحى من واحاتنا الجميلة.",
            priceCoins = 100
        ),
        ShopItem(
            id = "theme_space_sky",
            category = ShopCategory.THEME,
            title = "سماء الفضاء",
            description = "بنفسجي كوني أنيق مع نجوم ذهبية وتباين عالٍ للقراءة.",
            priceCoins = 120
        )
    )

    val titles: List<ShopItem> = listOf(
        ShopItem(
            id = DEFAULT_TITLE_ID,
            category = ShopCategory.TITLE,
            title = "بطل الإملاء",
            description = "اللقب التأسيسي لكل بطل يبدأ رحلته في إتقان الإملاء.",
            priceCoins = 0,
            isStarter = true
        ),
        ShopItem(
            id = "title_dad_knight",
            category = ShopCategory.TITLE,
            title = "فارس لغة الضاد",
            description = "لقب فخر لمن يعتز باللغة العربية ويكتبها بجمال.",
            priceCoins = 50
        ),
        ShopItem(
            id = "title_rules_star",
            category = ShopCategory.TITLE,
            title = "نجم القواعد",
            description = "وسام التميز لمن يتألق في قواعد الإملاء المتدرجة.",
            priceCoins = 80
        ),
        ShopItem(
            id = "title_word_genius",
            category = ShopCategory.TITLE,
            title = "عبقري الكلمات",
            description = "لقب رفيع للمتفوقين في كتابة الكلمات والجمل الصعبة.",
            priceCoins = 110
        ),
        ShopItem(
            id = "title_spelling_legend",
            category = ShopCategory.TITLE,
            title = "أسطورة الإملاء",
            description = "أعلى أوسمة متجر العبقري للأبطال الذين لا يتوقفون عن التميز!",
            priceCoins = 150
        )
    )

    val allItems: List<ShopItem> = avatars + themes + titles
    val starterItemIds: Set<String> = setOf(DEFAULT_AVATAR_ID, DEFAULT_THEME_ID, DEFAULT_TITLE_ID)

    private val itemsById: Map<String, ShopItem> = allItems.associateBy { it.id }

    fun findById(itemId: String): ShopItem? = itemsById[itemId]

    fun itemsForCategory(category: ShopCategory): List<ShopItem> = when (category) {
        ShopCategory.AVATAR -> avatars
        ShopCategory.THEME -> themes
        ShopCategory.TITLE -> titles
    }

    fun avatarById(id: String): ShopItem =
        avatars.find { it.id == id } ?: avatars.first()

    fun themeById(id: String): ShopItem =
        themes.find { it.id == id } ?: themes.first()

    fun titleById(id: String): ShopItem =
        titles.find { it.id == id } ?: titles.first()

    fun parseOwnedIds(csv: String): Set<String> {
        val parsed = csv.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() && it in itemsById }
            .toMutableSet()
        parsed.addAll(starterItemIds)
        return parsed
    }

    fun serializeOwnedIds(ids: Set<String>): String {
        val valid = ids.filter { it in itemsById }.toMutableSet()
        valid.addAll(starterItemIds)
        return valid.sorted().joinToString(",")
    }

    fun sanitizeStudentName(raw: String): String {
        val collapsed = raw.trim().replace(Regex("\\s+"), " ")
        return collapsed.take(MAX_STUDENT_NAME_LENGTH).trim()
    }

    fun greetingFor(studentName: String): String {
        val clean = sanitizeStudentName(studentName)
        return if (clean.isNotEmpty()) {
            "أهلاً بك يا $clean!"
        } else {
            "أهلاً بك يا $FALLBACK_VOCATIVE_NAME!"
        }
    }

    fun displayNameOrFallback(studentName: String): String {
        val clean = sanitizeStudentName(studentName)
        return clean.ifEmpty { FALLBACK_DISPLAY_NAME }
    }
}
