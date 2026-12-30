package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

private fun isArabicCombiningMark(ch: Char): Boolean {
    return ch in '\u064B'..'\u065F' || ch == '\u0670'
}

private fun isArabicIgnorableForMatch(ch: Char): Boolean {
    return isArabicCombiningMark(ch) || ch == '\u0640'
}

/**
 * يعثر على نطاق الجزء المراد إبرازه داخل الكلمة أو الجملة العربية سواء كانت مشكّلة أم غير مشكّلة.
 * يُعيد null بأمان إذا كان الجزء فارغاً أو غير مطابق دون حدوث أي خطأ.
 */
fun findArabicHighlightRange(text: String, highlightPart: String?): IntRange? {
    if (text.isBlank() || highlightPart.isNullOrBlank()) return null
    val trimmedPart = highlightPart.trim()
    if (trimmedPart.isEmpty()) return null

    // 1) Try exact match first (e.g., when highlightPart already matches text verbatim)
    val directIndex = text.indexOf(trimmedPart)
    if (directIndex >= 0) {
        var endExclusive = directIndex + trimmedPart.length
        while (endExclusive < text.length && isArabicCombiningMark(text[endExclusive])) {
            endExclusive++
        }
        return directIndex until endExclusive
    }

    // 2) Diacritic-insensitive base-letter match so highlightPart ("ؤو", "أ", "اء", ...)
    // matches cleanly inside fully vocalized words ("مَسْؤُول", "مُفَاجَأَة", "قِرَاءَة").
    val baseTextBuilder = StringBuilder(text.length)
    val baseToOriginalIndex = ArrayList<Int>(text.length)
    for (i in text.indices) {
        val ch = text[i]
        if (!isArabicIgnorableForMatch(ch)) {
            baseTextBuilder.append(ch)
            baseToOriginalIndex.add(i)
        }
    }

    val basePartBuilder = StringBuilder(trimmedPart.length)
    for (ch in trimmedPart) {
        if (!isArabicIgnorableForMatch(ch)) {
            basePartBuilder.append(ch)
        }
    }

    val basePart = basePartBuilder.toString()
    if (basePart.isEmpty()) return null

    val matchStartBase = baseTextBuilder.indexOf(basePart)
    if (matchStartBase < 0) return null

    val matchEndBaseInclusive = matchStartBase + basePart.length - 1
    if (matchEndBaseInclusive >= baseToOriginalIndex.size) return null

    val origStart = baseToOriginalIndex[matchStartBase]
    var origEndExclusive = baseToOriginalIndex[matchEndBaseInclusive] + 1
    while (origEndExclusive < text.length && isArabicCombiningMark(text[origEndExclusive])) {
        origEndExclusive++
    }

    return origStart until origEndExclusive
}

/**
 * يبني نصاً عربياً منسّقاً يُبرز الجزء الإملائي المستهدف بلون دافئ وواضح مناسب للأطفال.
 */
fun buildHighlightedArabicText(
    text: String,
    highlightPart: String?,
    highlightColor: Color = Color(0xFFC84B00),
    highlightBackground: Color = Color(0xFFFFE0B2)
): AnnotatedString {
    val range = findArabicHighlightRange(text, highlightPart) ?: return AnnotatedString(text)
    val safeStart = range.first.coerceIn(0, text.length)
    val safeEndExclusive = (range.last + 1).coerceIn(safeStart, text.length)
    if (safeStart >= safeEndExclusive) return AnnotatedString(text)

    return buildAnnotatedString {
        append(text)
        // Only vary color/background (never fontWeight/fontFamily) so Android's HarfBuzz shaper
        // keeps a single glyph run and preserves connected Arabic letter shaping and ligatures.
        addStyle(
            style = SpanStyle(
                color = highlightColor,
                background = highlightBackground
            ),
            start = safeStart,
            end = safeEndExclusive
        )
    }
}

/**
 * يُبرز نطاق حروف أساسية مختلف (بدون التشكيل أو التطويل) داخل كلمة عربية مشكّلة أو غير مشكّلة،
 * مع الحفاظ الكامل على اتصال الحروف والتراكيب العربية (دون تغيير fontWeight أو fontFamily).
 */
fun buildDiffHighlightedArabicText(
    text: String,
    diffBaseRange: IntRange?,
    highlightColor: Color = Color(0xFFC84B00),
    highlightBackground: Color = Color(0xFFFFE0B2)
): AnnotatedString {
    if (text.isBlank() || diffBaseRange == null || diffBaseRange.isEmpty()) {
        return AnnotatedString(text)
    }

    val baseToOriginalIndex = ArrayList<Int>(text.length)
    for (i in text.indices) {
        val ch = text[i]
        if (!isArabicIgnorableForMatch(ch)) {
            baseToOriginalIndex.add(i)
        }
    }
    if (baseToOriginalIndex.isEmpty()) return AnnotatedString(text)

    val safeStartBase = diffBaseRange.first.coerceIn(0, baseToOriginalIndex.lastIndex)
    val safeEndBase = diffBaseRange.last.coerceIn(safeStartBase, baseToOriginalIndex.lastIndex)

    val origStart = baseToOriginalIndex[safeStartBase]
    var origEndExclusive = baseToOriginalIndex[safeEndBase] + 1
    while (origEndExclusive < text.length && isArabicCombiningMark(text[origEndExclusive])) {
        origEndExclusive++
    }
    if (origStart >= origEndExclusive) return AnnotatedString(text)

    return buildAnnotatedString {
        append(text)
        addStyle(
            style = SpanStyle(
                color = highlightColor,
                background = highlightBackground
            ),
            start = origStart,
            end = origEndExclusive
        )
    }
}
