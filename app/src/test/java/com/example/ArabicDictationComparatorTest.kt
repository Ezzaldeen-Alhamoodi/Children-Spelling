package com.example

import com.example.data.dictation.ArabicDictationComparator
import com.example.data.dictation.SentenceTokenStatus
import com.example.ui.components.buildDiffHighlightedArabicText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicDictationComparatorTest {

    @Test
    fun normalizesTashkeelTatweelSpacesAndSimplePunctuationOnly() {
        assertEquals("مدرسة", ArabicDictationComparator.normalizeForStrictComparison("مَدْرَسَة"))
        assertEquals("قصة", ArabicDictationComparator.normalizeForStrictComparison("قِصَّةٌ"))
        assertEquals("مدرسة", ArabicDictationComparator.normalizeForStrictComparison("مـدرسـة"))
        assertEquals(
            "أكل أحمد تفاحة",
            ArabicDictationComparator.normalizeForStrictComparison("  أَكَلَ   أَحْمَدُ  تُفَّاحَةً. ")
        )
        assertEquals(
            "هل قرأت القصة",
            ArabicDictationComparator.normalizeForStrictComparison("هَلْ قَرَأْتَ القِصَّةَ؟")
        )
        assertEquals(
            "قالت سلمى أحب القراءة",
            ArabicDictationComparator.normalizeForStrictComparison("قَالَتْ سَلْمَى: أُحِبُّ القِرَاءَةَ!")
        )
        assertEquals(
            "ذهبت إلى المدرسة ثم المكتبة",
            ArabicDictationComparator.normalizeForStrictComparison("ذَهَبْتُ إِلَى المَدْرَسَةِ، ثُمَّ المَكْتَبَةِ؛")
        )
    }

    @Test
    fun wordComparisonAcceptsDiacriticsTatweelAndExtraSpaces() {
        assertTrue(ArabicDictationComparator.compareWord("مدرسة", "مَدْرَسَة").isMatch)
        assertTrue(ArabicDictationComparator.compareWord("مَدْرَسَة", "  مدرسة  ").isMatch)
        assertTrue(ArabicDictationComparator.compareWord("مسؤول", "مـسـؤول").isMatch)
        assertTrue(ArabicDictationComparator.compareWord("استئذان", "اسْتِئْذَان").isMatch)
    }

    @Test
    fun wordComparisonStrictlyRejectsRealArabicSpellingMistakes() {
        val strictMismatchPairs = listOf(
            "مدرسة" to "مدرسه",
            "مسؤول" to "مسؤل",
            "مستشفى" to "مستشفي",
            "استئذان" to "استاذان",
            "أحمد" to "احمد",
            "إسلام" to "أسلام",
            "آمال" to "امال",
            "قراءة" to "قراءه",
            "عائلة" to "عائله",
            "كتبت" to "كتبة",
            "شاطئ" to "شاطي",
            "مساء" to "مسا"
        )

        for ((expected, typed) in strictMismatchPairs) {
            val result = ArabicDictationComparator.compareWord(expected, typed)
            assertFalse("Expected mismatch for '$expected' vs '$typed'", result.isMatch)
            assertNotNull("Expected diff range on expected word '$expected'", result.expectedDiffBaseRange)
            assertNotNull("Expected diff range on typed word '$typed'", result.typedDiffBaseRange)

            // Verify diff highlight span preserves Arabic cursive ligatures (no fontWeight/fontFamily)
            val styledTyped = buildDiffHighlightedArabicText(typed, result.typedDiffBaseRange)
            assertEquals(1, styledTyped.spanStyles.size)
            assertNull(styledTyped.spanStyles.first().item.fontWeight)
            assertNull(styledTyped.spanStyles.first().item.fontFamily)

            val styledExpected = buildDiffHighlightedArabicText(expected, result.expectedDiffBaseRange)
            assertEquals(1, styledExpected.spanStyles.size)
            assertNull(styledExpected.spanStyles.first().item.fontWeight)
            assertNull(styledExpected.spanStyles.first().item.fontFamily)
        }
    }

    @Test
    fun levelThreeHamzaMistakesAreStrictlyCaughtAndCorrectlyMatched() {
        val hamzaMismatchPairs = listOf(
            "مسألة" to "مساله",
            "مسألة" to "مسالة",
            "سؤال" to "سوال",
            "مؤتمر" to "موتمر",
            "مؤمن" to "مومن",
            "تفاؤل" to "تفاول",
            "طائرة" to "طايرة",
            "حدائق" to "حدايق",
            "شاطئ" to "شاطي",
            "قارئ" to "قاري",
            "شيء" to "شي",
            "هدوء" to "هدو",
            "صحراء" to "صحرا",
            "تباطؤ" to "تباطو",
            "مبدأ" to "مبدا",
            "خطأ" to "خطا"
        )

        for ((expected, typed) in hamzaMismatchPairs) {
            val result = ArabicDictationComparator.compareWord(expected, typed)
            assertFalse("Expected strict Hamza mismatch for '$expected' vs '$typed'", result.isMatch)
            assertNotNull("Expected diff range on '$expected'", result.expectedDiffBaseRange)
            assertNotNull("Expected diff range on '$typed'", result.typedDiffBaseRange)
        }

        val validHamzaMatches = listOf(
            "مسألة" to "مَسْأَلَة",
            "سؤال" to "سُؤَال",
            "مؤتمر" to "مُؤْتَمَر",
            "تفاؤل" to "تَفَاؤُل",
            "طائرة" to "طَائِرَة",
            "شاطئ" to "شَاطِئ",
            "شيء" to "شَيْء",
            "تباطؤ" to "تَبَاطُؤ",
            "مبدأ" to "مَبْدَأ",
            "صحراء" to "صَحْرَاء"
        )
        for ((plain, vocalized) in validHamzaMatches) {
            assertTrue("Expected match for '$plain' and '$vocalized'", ArabicDictationComparator.compareWord(plain, vocalized).isMatch)
            assertTrue("Expected match for '$plain' and '$plain'", ArabicDictationComparator.compareWord(plain, plain).isMatch)
        }
    }

    @Test
    fun levelFourChampionChallengesAreStrictlyCaughtAndCorrectlyMatched() {
        val level4MismatchPairs = listOf(
            "تعاونوا" to "تعاونو",
            "اجتهدوا" to "اجتهدو",
            "يدعو" to "يدعوا",
            "ينمو" to "ينموا",
            "هذا" to "هاذا",
            "هذه" to "هاذه",
            "ذلك" to "ذالك",
            "هؤلاء" to "هاؤلاء",
            "لكن" to "لاكن",
            "أولئك" to "الئك",
            "الرحمن" to "الرحمان",
            "مرآة" to "مرأة",
            "قرآن" to "قرأن",
            "سماء" to "سماءا",
            "مخبأ" to "مخبأا",
            "جزءا" to "جزء",
            "شيئا" to "شيءا",
            "تفاؤل" to "تفاول",
            "تساؤلات" to "تساولات",
            "أصدقاؤنا" to "أصدقائنا",
            "مستشفيات" to "مستشفات"
        )

        for ((expected, typed) in level4MismatchPairs) {
            val result = ArabicDictationComparator.compareWord(expected, typed)
            assertFalse("Expected strict Level 4 mismatch for '$expected' vs '$typed'", result.isMatch)
            assertNotNull("Expected diff range on '$expected'", result.expectedDiffBaseRange)
            assertNotNull("Expected diff range on '$typed'", result.typedDiffBaseRange)
        }

        val validLevel4Matches = listOf(
            "تعاونوا" to "تَعَاوَنُوا",
            "يدعو" to "يَدْعُو",
            "هذا" to "هَذَا",
            "لكن" to "لَكِنْ",
            "الرحمن" to "الرَّحْمَنُ",
            "مرآة" to "مِرْآة",
            "جزءا" to "جُزْءًا",
            "شيئا" to "شَيْئًا",
            "سماء" to "سَمَاءً",
            "مخبأ" to "مَخْبَأً",
            "تساؤلات" to "تَسَاؤُلَات",
            "أصدقاؤنا" to "أَصْدِقَاؤُنَا",
            "مستشفيات" to "مُسْتَشْفَيَات"
        )
        for ((plain, vocalized) in validLevel4Matches) {
            assertTrue("Expected match for '$plain' and '$vocalized'", ArabicDictationComparator.compareWord(plain, vocalized).isMatch)
            assertTrue("Expected match for '$plain' and '$plain'", ArabicDictationComparator.compareWord(plain, plain).isMatch)
        }
    }

    @Test
    fun sentenceComparisonMatchesWordByWordWithPunctuationAndTashkeelTolerance() {
        val exact = ArabicDictationComparator.compareSentence(
            expectedPlainOrDisplay = "قرأ أحمد قصة مفيدة.",
            typedText = "  قرأ   أحمد  قصة   مفيدة ",
            expectedDisplayForLabels = "قَرَأَ أَحْمَدُ قِصَّةً مُفِيدَةً."
        )
        assertTrue(exact.isMatch)
        assertEquals(4, exact.tokens.size)
        assertTrue(exact.tokens.all { it.status == SentenceTokenStatus.CORRECT })
    }

    @Test
    fun sentenceComparisonDetectsMismatchedMissingAndExtraWordsAccurately() {
        // 1) Misspelled word in sentence (hamza & taa marbuta)
        val misspelled = ArabicDictationComparator.compareSentence(
            expectedPlainOrDisplay = "قرأ أحمد قصة مفيدة.",
            typedText = "قرأ احمد قصة مفيده",
            expectedDisplayForLabels = "قَرَأَ أَحْمَدُ قِصَّةً مُفِيدَةً."
        )
        assertFalse(misspelled.isMatch)
        assertEquals(SentenceTokenStatus.CORRECT, misspelled.tokens[0].status)
        assertEquals(SentenceTokenStatus.MISMATCHED, misspelled.tokens[1].status)
        assertEquals("احمد", misspelled.tokens[1].typedWord)
        assertEquals(SentenceTokenStatus.CORRECT, misspelled.tokens[2].status)
        assertEquals(SentenceTokenStatus.MISMATCHED, misspelled.tokens[3].status)
        assertEquals("مفيده", misspelled.tokens[3].typedWord)

        // 2) Missing word in middle does not shift remaining correct words
        val missing = ArabicDictationComparator.compareSentence(
            expectedPlainOrDisplay = "قرأ أحمد قصة مفيدة.",
            typedText = "قرأ قصة مفيدة",
            expectedDisplayForLabels = "قَرَأَ أَحْمَدُ قِصَّةً مُفِيدَةً."
        )
        assertFalse(missing.isMatch)
        assertEquals(4, missing.tokens.size)
        assertEquals(SentenceTokenStatus.CORRECT, missing.tokens[0].status)
        assertEquals(SentenceTokenStatus.MISSING, missing.tokens[1].status)
        assertEquals("أحمد", missing.tokens[1].expectedPlainWord)
        assertEquals(SentenceTokenStatus.CORRECT, missing.tokens[2].status)
        assertEquals(SentenceTokenStatus.CORRECT, missing.tokens[3].status)

        // 3) Extra word inserted
        val extra = ArabicDictationComparator.compareSentence(
            expectedPlainOrDisplay = "قرأ أحمد قصة.",
            typedText = "قرأ أحمد اليوم قصة",
            expectedDisplayForLabels = "قَرَأَ أَحْمَدُ قِصَّةً."
        )
        assertFalse(extra.isMatch)
        assertEquals(4, extra.tokens.size)
        assertEquals(SentenceTokenStatus.CORRECT, extra.tokens[0].status)
        assertEquals(SentenceTokenStatus.CORRECT, extra.tokens[1].status)
        assertEquals(SentenceTokenStatus.EXTRA, extra.tokens[2].status)
        assertEquals("اليوم", extra.tokens[2].typedWord)
        assertEquals(SentenceTokenStatus.CORRECT, extra.tokens[3].status)
    }
}
