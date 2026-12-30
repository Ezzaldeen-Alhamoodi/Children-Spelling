package com.example.data.dictation

/**
 * مقارن إملائي عربي صارم لوضع لوحة المفاتيح:
 * - يتجاهل فقط التشكيل والتطويل والمسافات الزائدة وعلامات الترقيم البسيطة.
 * - يحافظ بشكل صارم على الفروق الإملائية الحقيقية (أ/إ/آ/ء/ؤ/ئ/ا، ة/ه/ت، ى/ي) دون أي تطبيع يُخفي الأخطاء.
 */
object ArabicDictationComparator {

    private val simplePunctuationChars = setOf(
        '،', ',', '.', '؟', '?', '!', '؛', ';', ':'
    )

    private val whitespaceRegex = Regex("\\s+")

    fun isArabicDiacritic(ch: Char): Boolean {
        return ch in '\u064B'..'\u065F' || ch == '\u0670'
    }

    fun isTatweel(ch: Char): Boolean {
        return ch == '\u0640'
    }

    fun isSimplePunctuation(ch: Char): Boolean {
        return ch in simplePunctuationChars
    }

    /**
     * يُنظّف النص للمقارنة الإملائية الصارمة:
     * يزيل التشكيل والتطويل وعلامات الترقيم البسيطة ويختصر المسافات المتكررة إلى مسافة واحدة،
     * مع إبقاء جميع الحروف الإملائية (الهمزات، التاء المربوطة/الهاء/التاء، الألف المقصورة/الياء) متمايزة تماماً.
     */
    fun normalizeForStrictComparison(raw: String): String {
        if (raw.isBlank()) return ""
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when {
                isArabicDiacritic(ch) || isTatweel(ch) -> Unit
                isSimplePunctuation(ch) -> sb.append(' ')
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim().replace(whitespaceRegex, " ")
    }

    fun compareWord(expectedText: String, typedText: String): WordComparisonResult {
        val expectedNorm = normalizeForStrictComparison(expectedText)
        val typedNorm = normalizeForStrictComparison(typedText)
        if (expectedNorm == typedNorm) {
            return WordComparisonResult(
                isMatch = true,
                expectedNormalized = expectedNorm,
                typedNormalized = typedNorm,
                expectedDiffBaseRange = null,
                typedDiffBaseRange = null
            )
        }

        val minLen = minOf(expectedNorm.length, typedNorm.length)
        var prefixLen = 0
        while (prefixLen < minLen && expectedNorm[prefixLen] == typedNorm[prefixLen]) {
            prefixLen++
        }

        var suffixLen = 0
        val remainingMin = minLen - prefixLen
        while (
            suffixLen < remainingMin &&
            expectedNorm[expectedNorm.length - 1 - suffixLen] == typedNorm[typedNorm.length - 1 - suffixLen]
        ) {
            suffixLen++
        }

        val expectedDiffStart = prefixLen
        val expectedDiffEndExclusive = expectedNorm.length - suffixLen
        val expectedRange = if (expectedDiffStart < expectedDiffEndExclusive) {
            expectedDiffStart until expectedDiffEndExclusive
        } else if (expectedNorm.isNotEmpty()) {
            val anchor = prefixLen.coerceIn(0, expectedNorm.lastIndex)
            val start = (anchor - 1).coerceAtLeast(0)
            start..anchor
        } else {
            null
        }

        val typedDiffStart = prefixLen
        val typedDiffEndExclusive = typedNorm.length - suffixLen
        val typedRange = if (typedDiffStart < typedDiffEndExclusive) {
            typedDiffStart until typedDiffEndExclusive
        } else if (typedNorm.isNotEmpty()) {
            val anchor = prefixLen.coerceIn(0, typedNorm.lastIndex)
            val start = (anchor - 1).coerceAtLeast(0)
            start..anchor
        } else {
            null
        }

        return WordComparisonResult(
            isMatch = false,
            expectedNormalized = expectedNorm,
            typedNormalized = typedNorm,
            expectedDiffBaseRange = expectedRange,
            typedDiffBaseRange = typedRange
        )
    }

    fun compareSentence(
        expectedPlainOrDisplay: String,
        typedText: String,
        expectedDisplayForLabels: String = expectedPlainOrDisplay
    ): SentenceComparisonResult {
        val expectedNorm = normalizeForStrictComparison(expectedPlainOrDisplay)
        val typedNorm = normalizeForStrictComparison(typedText)

        val expectedTokens = if (expectedNorm.isEmpty()) emptyList() else expectedNorm.split(' ')
        val typedTokens = if (typedNorm.isEmpty()) emptyList() else typedNorm.split(' ')
        val displayTokens = extractDisplayTokens(expectedDisplayForLabels, expectedTokens)

        if (expectedNorm == typedNorm) {
            val allCorrect = expectedTokens.indices.map { i ->
                SentenceTokenDiff(
                    expectedWord = displayTokens.getOrElse(i) { expectedTokens[i] },
                    expectedPlainWord = expectedTokens[i],
                    typedWord = typedTokens.getOrNull(i),
                    status = SentenceTokenStatus.CORRECT
                )
            }
            return SentenceComparisonResult(
                isMatch = true,
                expectedNormalized = expectedNorm,
                typedNormalized = typedNorm,
                tokens = allCorrect
            )
        }

        // Longest Common Subsequence alignment so missing/extra words do not shift subsequent correct words
        val n = expectedTokens.size
        val m = typedTokens.size
        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) {
            for (j in m - 1 downTo 0) {
                dp[i][j] = if (expectedTokens[i] == typedTokens[j]) {
                    dp[i + 1][j + 1] + 1
                } else {
                    maxOf(dp[i + 1][j], dp[i][j + 1])
                }
            }
        }

        // Recover matched index pairs (expectedIndex, typedIndex)
        val anchors = mutableListOf<Pair<Int, Int>>()
        var i = 0
        var j = 0
        while (i < n && j < m) {
            when {
                expectedTokens[i] == typedTokens[j] -> {
                    anchors.add(i to j)
                    i++
                    j++
                }
                dp[i + 1][j] >= dp[i][j + 1] -> i++
                else -> j++
            }
        }
        anchors.add(n to m)

        val resultTokens = mutableListOf<SentenceTokenDiff>()
        var prevE = 0
        var prevT = 0
        for ((anchorE, anchorT) in anchors) {
            val eGap = anchorE - prevE
            val tGap = anchorT - prevT
            val pairedCount = minOf(eGap, tGap)

            for (k in 0 until pairedCount) {
                val eIdx = prevE + k
                val tIdx = prevT + k
                resultTokens.add(
                    SentenceTokenDiff(
                        expectedWord = displayTokens.getOrElse(eIdx) { expectedTokens[eIdx] },
                        expectedPlainWord = expectedTokens[eIdx],
                        typedWord = typedTokens[tIdx],
                        status = SentenceTokenStatus.MISMATCHED
                    )
                )
            }
            for (k in pairedCount until eGap) {
                val eIdx = prevE + k
                resultTokens.add(
                    SentenceTokenDiff(
                        expectedWord = displayTokens.getOrElse(eIdx) { expectedTokens[eIdx] },
                        expectedPlainWord = expectedTokens[eIdx],
                        typedWord = null,
                        status = SentenceTokenStatus.MISSING
                    )
                )
            }
            for (k in pairedCount until tGap) {
                val tIdx = prevT + k
                resultTokens.add(
                    SentenceTokenDiff(
                        expectedWord = null,
                        expectedPlainWord = null,
                        typedWord = typedTokens[tIdx],
                        status = SentenceTokenStatus.EXTRA
                    )
                )
            }

            if (anchorE < n && anchorT < m) {
                resultTokens.add(
                    SentenceTokenDiff(
                        expectedWord = displayTokens.getOrElse(anchorE) { expectedTokens[anchorE] },
                        expectedPlainWord = expectedTokens[anchorE],
                        typedWord = typedTokens[anchorT],
                        status = SentenceTokenStatus.CORRECT
                    )
                )
            }

            prevE = anchorE + 1
            prevT = anchorT + 1
        }

        return SentenceComparisonResult(
            isMatch = false,
            expectedNormalized = expectedNorm,
            typedNormalized = typedNorm,
            tokens = resultTokens
        )
    }

    private fun extractDisplayTokens(displayText: String, fallbackPlainTokens: List<String>): List<String> {
        val cleaned = buildString(displayText.length) {
            for (ch in displayText) {
                if (isSimplePunctuation(ch)) append(' ') else append(ch)
            }
        }.trim().replace(whitespaceRegex, " ")
        val rawTokens = if (cleaned.isEmpty()) emptyList() else cleaned.split(' ')
        return if (rawTokens.size == fallbackPlainTokens.size) rawTokens else fallbackPlainTokens
    }
}

data class WordComparisonResult(
    val isMatch: Boolean,
    val expectedNormalized: String,
    val typedNormalized: String,
    val expectedDiffBaseRange: IntRange?,
    val typedDiffBaseRange: IntRange?
)

enum class SentenceTokenStatus {
    CORRECT,
    MISMATCHED,
    MISSING,
    EXTRA
}

data class SentenceTokenDiff(
    val expectedWord: String?,
    val expectedPlainWord: String?,
    val typedWord: String?,
    val status: SentenceTokenStatus
)

data class SentenceComparisonResult(
    val isMatch: Boolean,
    val expectedNormalized: String,
    val typedNormalized: String,
    val tokens: List<SentenceTokenDiff>
)
