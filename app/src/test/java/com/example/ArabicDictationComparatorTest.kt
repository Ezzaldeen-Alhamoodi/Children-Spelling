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
    fun mathematicsSubjectTermsAreStrictlyCaughtAndCorrectlyMatched() {
        val mathMismatchPairs = listOf(
            "معادلة" to "معادله",
            "مئة" to "مئه",
            "مئة" to "مائة",
            "زاوية" to "زاويه",
            "إحداثيات" to "احداثيات",
            "متوازي" to "متوازى",
            "دائرة" to "دايرة",
            "آلاف" to "الاف",
            "ثلاثمئة" to "ثلاثمائة",
            "خمسمئة" to "خمسمائة",
            "مصفوفة" to "مصفوفه",
            "تربيعية" to "تربيعيه",
            "تكعيبية" to "تكعيبيه",
            "محيط" to "محيت",
            "جذر" to "جزر",
            "مساحة" to "مساحه",
            "قسمة" to "قسمه",
            "نسبة" to "نسبه"
        )

        for ((expected, typed) in mathMismatchPairs) {
            val result = ArabicDictationComparator.compareWord(expected, typed)
            assertFalse("Expected strict Math mismatch for '$expected' vs '$typed'", result.isMatch)
            assertNotNull("Expected diff range on '$expected'", result.expectedDiffBaseRange)
            assertNotNull("Expected diff range on '$typed'", result.typedDiffBaseRange)
        }

        val validMathMatches = listOf(
            "معادلة" to "مُعَادَلَة",
            "مئة" to "مِئَة",
            "ثلاثمئة" to "ثَلَاثُمِئَة",
            "خمسمئة" to "خَمْسُمِئَة",
            "زاوية" to "زَاوِيَة",
            "إحداثيات" to "إِحْدَاثِيَّات",
            "متوازي" to "مُتَوَازِي",
            "دائرة" to "دَائِرَة",
            "آلاف" to "آلَاف",
            "تربيعية" to "تَرْبِيعِيَّة",
            "تفاضل" to "تَفَاضُل",
            "احتمال" to "احْتِمَال"
        )
        for ((plain, vocalized) in validMathMatches) {
            assertTrue("Expected match for '$plain' and '$vocalized'", ArabicDictationComparator.compareWord(plain, vocalized).isMatch)
            assertTrue("Expected match for '$plain' and '$plain'", ArabicDictationComparator.compareWord(plain, plain).isMatch)
        }
    }

    @Test
    fun arabicLanguageSubjectTermsAreStrictlyCaughtAndCorrectlyMatched() {
        val arabicSubjectMismatchPairs = listOf(
            "مبتدأ" to "مبتدا",
            "مثنى" to "مثني",
            "إعراب" to "اعراب",
            "إعراب" to "أعراب",
            "تشبيه" to "تشبية",
            "استعارة" to "استعاره",
            "بلاغة" to "بلاغه",
            "فصاحة" to "فصاحه",
            "كناية" to "كنايه",
            "فاصلة" to "فاصله",
            "جملة" to "جمله",
            "اسمية" to "إسمية",
            "فعلية" to "فعليه",
            "مبالغة" to "مبالغه",
            "مشتقات" to "مشتقاة",
            "نقطة" to "نكتة",
            "طباق" to "تباق",
            "تفضيل" to "تفظيل"
        )

        for ((expected, typed) in arabicSubjectMismatchPairs) {
            val result = ArabicDictationComparator.compareWord(expected, typed)
            assertFalse("Expected strict Arabic-subject mismatch for '$expected' vs '$typed'", result.isMatch)
            assertNotNull("Expected diff range on '$expected'", result.expectedDiffBaseRange)
            assertNotNull("Expected diff range on '$typed'", result.typedDiffBaseRange)
        }

        val validArabicSubjectMatches = listOf(
            "مبتدأ" to "مُبْتَدَأ",
            "مثنى" to "مُثَنَّى",
            "إعراب" to "إِعْرَاب",
            "تشبيه" to "تَشْبِيه",
            "استعارة" to "اسْتِعَارَة",
            "بلاغة" to "بَلَاغَة",
            "فصاحة" to "فَصَاحَة",
            "مشتقات" to "مُشْتَقَّات",
            "تفضيل" to "تَفْضِيل",
            "طباق" to "طِبَاق",
            "استفهام" to "اسْتِفْهَام",
            "تعجب" to "تَعَجُّب"
        )
        for ((plain, vocalized) in validArabicSubjectMatches) {
            assertTrue("Expected match for '$plain' and '$vocalized'", ArabicDictationComparator.compareWord(plain, vocalized).isMatch)
            assertTrue("Expected match for '$plain' and '$plain'", ArabicDictationComparator.compareWord(plain, plain).isMatch)
        }
    }

    @Test
    fun scienceSubjectTermsAreStrictlyCaughtAndCorrectlyMatched() {
        val scienceMismatchPairs = listOf(
            "بيئة" to "بيئه",
            "بيئة" to "بيءة",
            "كهرباء" to "كهربا",
            "جزيئات" to "جزيءات",
            "إشعاع" to "اشعاع",
            "تأكسد" to "تاكسد",
            "نواة" to "نواه",
            "رئتان" to "رءتان",
            "غذاء" to "غذا",
            "ضوء" to "ضو",
            "أعضاء" to "اعضاء",
            "أوردة" to "اوردة",
            "شرايين" to "شراين",
            "مناعة" to "مناعه",
            "خلية" to "خليه",
            "كيميائية" to "كيمياية",
            "أكسجين" to "اكسجين",
            "مجرة" to "مجره",
            "سائل" to "سايل",
            "ذرة" to "زرة"
        )

        for ((expected, typed) in scienceMismatchPairs) {
            val result = ArabicDictationComparator.compareWord(expected, typed)
            assertFalse("Expected strict Science mismatch for '$expected' vs '$typed'", result.isMatch)
            assertNotNull("Expected diff range on '$expected'", result.expectedDiffBaseRange)
            assertNotNull("Expected diff range on '$typed'", result.typedDiffBaseRange)
        }

        val validScienceMatches = listOf(
            "بيئة" to "بِيئَة",
            "كهرباء" to "كَهْرَبَاء",
            "جزيئات" to "جُزَيْئَات",
            "إشعاع" to "إِشْعَاع",
            "تأكسد" to "تَأَكْسُد",
            "نواة" to "نَوَاة",
            "رئتان" to "رِئَتَان",
            "شرايين" to "شَرَايِين",
            "كيميائية" to "كِيمْيَائِيَّة",
            "أكسجين" to "أُكْسِجِين",
            "مغناطيس" to "مِغْنَاطِيس",
            "انعكاس" to "انْعِكَاس"
        )
        for ((plain, vocalized) in validScienceMatches) {
            assertTrue("Expected match for '$plain' and '$vocalized'", ArabicDictationComparator.compareWord(plain, vocalized).isMatch)
            assertTrue("Expected match for '$plain' and '$plain'", ArabicDictationComparator.compareWord(plain, plain).isMatch)
        }
    }

    @Test
    fun islamicEducationSubjectTermsAreStrictlyCaughtAndCorrectlyMatched() {
        val islamicMismatchPairs = listOf(
            "وضوء" to "وضو",
            "صلاة" to "صلاه",
            "مؤاخاة" to "مواخاة",
            "ملائكة" to "ملاءكة",
            "إخفاء" to "اخفاء",
            "إخفاء" to "إخفا",
            "تقوى" to "تقوي",
            "فتوى" to "فتوي",
            "آيات" to "ايات",
            "زكاة" to "زكاه",
            "طهارة" to "طهاره",
            "دعاء" to "دعا",
            "إقامة" to "اقامة",
            "أنصار" to "انصار",
            "إدغام" to "ادغام",
            "إظهار" to "اظهار",
            "سورة" to "سوره",
            "إخلاص" to "اخلاص",
            "إحسان" to "احسان",
            "عقيدة" to "عقيده",
            "شريعة" to "شريعه"
        )

        for ((expected, typed) in islamicMismatchPairs) {
            val result = ArabicDictationComparator.compareWord(expected, typed)
            assertFalse("Expected strict Islamic Education mismatch for '$expected' vs '$typed'", result.isMatch)
            assertNotNull("Expected diff range on '$expected'", result.expectedDiffBaseRange)
            assertNotNull("Expected diff range on '$typed'", result.typedDiffBaseRange)
        }

        val validIslamicMatches = listOf(
            "وضوء" to "وُضُوء",
            "صلاة" to "صَلَاة",
            "مؤاخاة" to "مُؤَاخَاة",
            "ملائكة" to "مَلَائِكَة",
            "إخفاء" to "إِخْفَاء",
            "تقوى" to "تَقْوَى",
            "فتوى" to "فَتْوَى",
            "آيات" to "آيَات",
            "إدغام" to "إِدْغَام",
            "إظهار" to "إِظْهَار",
            "إخلاص" to "إِخْلَاص",
            "اجتهاد" to "اجْتِهَاد"
        )
        for ((plain, vocalized) in validIslamicMatches) {
            assertTrue("Expected match for '$plain' and '$vocalized'", ArabicDictationComparator.compareWord(plain, vocalized).isMatch)
            assertTrue("Expected match for '$plain' and '$plain'", ArabicDictationComparator.compareWord(plain, plain).isMatch)
        }
    }

    @Test
    fun socialStudiesSubjectTermsAreStrictlyCaughtAndCorrectlyMatched() {
        val socialMismatchPairs = listOf(
            "خريطة" to "خريطه",
            "شتاء" to "شتا",
            "أودية" to "اودية",
            "استوائي" to "استواءي",
            "آثار" to "اثار",
            "قبائل" to "قباءل",
            "إقليمية" to "اقليمية",
            "هيئات" to "هيءات",
            "قرية" to "قريه",
            "مدينة" to "مدينه",
            "جزيرة" to "جزيره",
            "قارة" to "قاره",
            "هضبة" to "هضبه",
            "أقاليم" to "اقاليم",
            "حضارة" to "حضاره",
            "مملكة" to "مملكه",
            "أثرية" to "اثرية",
            "معاهدة" to "معاهده",
            "عولمة" to "عولمه",
            "سيادة" to "سياده",
            "اقتصاد" to "إقتصاد"
        )

        for ((expected, typed) in socialMismatchPairs) {
            val result = ArabicDictationComparator.compareWord(expected, typed)
            assertFalse("Expected strict Social Studies mismatch for '$expected' vs '$typed'", result.isMatch)
            assertNotNull("Expected diff range on '$expected'", result.expectedDiffBaseRange)
            assertNotNull("Expected diff range on '$typed'", result.typedDiffBaseRange)
        }

        val validSocialMatches = listOf(
            "خريطة" to "خَرِيطَة",
            "شتاء" to "شِتَاء",
            "أودية" to "أَوْدِيَة",
            "استوائي" to "اسْتِوَائِيّ",
            "آثار" to "آثَار",
            "قبائل" to "قَبَائِل",
            "إقليمية" to "إِقْلِيمِيَّة",
            "هيئات" to "هَيْئَات",
            "اقتصاد" to "اقْتِصَاد",
            "استقلال" to "اسْتِقْلَال",
            "مخطوطات" to "مَخْطُوطَات",
            "تضاريس" to "تَضَارِيس"
        )
        for ((plain, vocalized) in validSocialMatches) {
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
