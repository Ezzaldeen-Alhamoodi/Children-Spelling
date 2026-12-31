package com.example

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.db.SpellingDatabase
import com.example.ui.components.MathLockChallenge
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityUiRobolectricTest {

    @get:Rule(order = 0)
    val databaseResetRule = object : ExternalResource() {
        override fun before() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            SpellingDatabase.resetInstanceForTests()
            context.deleteDatabase(SpellingDatabase.DB_NAME)
        }

        override fun after() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            SpellingDatabase.resetInstanceForTests()
            context.deleteDatabase(SpellingDatabase.DB_NAME)
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchAppPracticeDualAudioSmartRevealAndSelfAssessmentWorkflow() {
        composeRule.waitForIdle()

        // Home screen renders immediately with stars & start button
        composeRule.onNodeWithTag("home_stars_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("start_journey_button").performScrollTo().assertIsDisplayed()

        // Click "ابدأ رحلتك" -> opens PracticeScreen
        composeRule.onNodeWithTag("start_journey_button").performClick()
        composeRule.waitForIdle()

        // Pinned back button + both Normal («استمع») & Slow («نطق بطيء») audio buttons + hidden prompt + reveal button
        composeRule.onNodeWithTag("practice_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_hidden_prompt").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("reveal_answer_button").performScrollTo().assertIsDisplayed()

        // Tap both Normal and Slow audio buttons rapidly to confirm smooth non-crashing playback switching
        composeRule.onNodeWithTag("practice_play_normal_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Click reveal answer («إظهار الإجابة»)
        composeRule.onNodeWithTag("reveal_answer_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Smart Answer Reveal: highlighted vocalized word + rule hint box + tashkeel toggle
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").assertTextContains("مَدْرَسَة")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()

        // Toggle tashkeel off («إخفاء التشكيل») -> displays unvocalized word «مدرسة»
        composeRule.onNodeWithTag("tashkeel_toggle_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("مدرسة")

        // Toggle tashkeel back on («إظهار التشكيل») -> displays vocalized word «مَدْرَسَة»
        composeRule.onNodeWithTag("tashkeel_toggle_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("مَدْرَسَة")

        // Verify all 3 encouraging self-assessment buttons appear
        composeRule.onNodeWithTag("assess_mastered_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("assess_mistake_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("assess_review_button").performScrollTo().assertIsDisplayed()

        // Tap «أخطأت فيها» -> shows encouraging Arabic message, advances to item 2 without blocking, and auto-adds item 1 to Review
        composeRule.onNodeWithTag("assess_mistake_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Confirm encouraging message & counter advanced to word 2 (الكلمة ٢ من ٦) and Previous button works cleanly
        composeRule.onNodeWithTag("self_assessment_feedback_banner").assertIsDisplayed()
        composeRule.onNodeWithText("الكلمة ٢ من ٦").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_previous_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("الكلمة ١ من ٦").assertIsDisplayed()

        // Pinned Back button navigates back cleanly
        composeRule.onNodeWithTag("practice_back_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Switch through all tabs: Levels/Units -> UnitDetail -> Back -> Review -> Progress -> Home
        composeRule.onNodeWithTag("nav_units").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("unit_card_U01"))
        composeRule.onNodeWithTag("unit_card_U01").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_U01_S1"))
        composeRule.onNodeWithTag("stage_card_U01_S1").assertIsDisplayed()
        composeRule.onNodeWithTag("unit_detail_back_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Review tab must automatically show the word marked «أخطأت فيها»
        composeRule.onNodeWithTag("nav_review").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeRule.onNodeWithTag("review_start_practice_button").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("nav_progress").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("progress_stat_stars").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_home").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_stars_badge").assertIsDisplayed()
    }

    @Test
    fun parentModeMathLockSkillReportBackupAndCustomUnitFlow() {
        composeRule.waitForIdle()

        // Tap discreet Parent Mode button on Home screen -> opens Math Lock Dialog
        composeRule.onNodeWithTag("open_parent_mode_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("parent_math_lock_dialog").assertIsDisplayed()

        // Parse randomized multiplication question (e.g., "٦ × ٧ = ؟") and verify wrong answer shows error
        val questionText = composeRule.onNodeWithTag("parent_lock_question_text")
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .joinToString("") { it.text }
        val parts = questionText.split("×", "=").map { it.trim() }
        val left = MathLockChallenge.parseArabicOrWesternInt(parts[0])!!
        val right = MathLockChallenge.parseArabicOrWesternInt(parts[1])!!
        val correctAnswer = left * right

        composeRule.onNodeWithTag("parent_lock_answer_input").performTextInput("1")
        composeRule.onNodeWithTag("parent_lock_confirm_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("parent_lock_error_text").assertIsDisplayed()

        // Open fresh dialog via refresh or replace text: cancel & reopen is not needed; click cancel and reopen cleanly
        composeRule.onNodeWithTag("parent_lock_cancel_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("open_parent_mode_button").performClick()
        composeRule.waitForIdle()
        val questionText2 = composeRule.onNodeWithTag("parent_lock_question_text")
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .joinToString("") { it.text }
        val parts2 = questionText2.split("×", "=").map { it.trim() }
        val answer2 = MathLockChallenge.parseArabicOrWesternInt(parts2[0])!! *
            MathLockChallenge.parseArabicOrWesternInt(parts2[1])!!

        composeRule.onNodeWithTag("parent_lock_answer_input").performTextInput(answer2.toString())
        composeRule.onNodeWithTag("parent_lock_confirm_button").performClick()
        composeRule.waitForIdle()

        // Inside Parent Mode: Skill Mastery Report, Weak Skills Shortcut, Backup Export & Import buttons
        composeRule.onNodeWithTag("practice_weak_skills_button").assertIsDisplayed()
        composeRule.onNodeWithTag("parent_mode_list").performScrollToNode(hasTestTag("skill_mastery_card_HAMZA"))
        composeRule.onNodeWithTag("skill_mastery_card_HAMZA").assertIsDisplayed()

        composeRule.onNodeWithTag("parent_mode_list").performScrollToNode(hasTestTag("export_backup_button"))
        composeRule.onNodeWithTag("export_backup_button").assertIsDisplayed()
        composeRule.onNodeWithTag("import_backup_button").assertIsDisplayed()

        // Open Custom Unit Editor and create a weekly school unit
        composeRule.onNodeWithTag("parent_mode_list").performScrollToNode(hasTestTag("create_custom_unit_button"))
        composeRule.onNodeWithTag("create_custom_unit_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("custom_unit_title_input").performTextInput("إملاء الأسبوع الرابع")
        composeRule.onNodeWithTag("custom_word_plain_0").performTextInput("مكتبة")
        composeRule.onNodeWithTag("custom_word_vocalized_0").performTextInput("مَكْتَبَة")
        composeRule.onNodeWithTag("custom_word_highlight_0").performTextInput("ة")
        composeRule.onNodeWithTag("custom_word_hint_0").performTextInput("تنتهي بتاء مربوطة.")
        composeRule.onNodeWithTag("save_custom_unit_button").performClick()

        // Wait for async Room save + navigation back to Parent Mode
        composeRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeRule.onNodeWithTag("parent_mode_list").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("parent_mode_list").performScrollToNode(hasTestTag("create_custom_unit_button"))
        composeRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeRule.onNodeWithText("إملاء الأسبوع الرابع").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("parent_mode_back_button").performClick()
        composeRule.waitForIdle()

        // Verify Levels/Units tab still displays core Unit 1 and the newly created custom unit
        composeRule.onNodeWithTag("nav_units").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("unit_card_U01"))
        composeRule.onNodeWithTag("unit_card_U01").assertIsDisplayed()
    }

    @Test
    fun keyboardDictationModeSwitchEmptyGuardMismatchRetryAndMatchWorkflow() {
        composeRule.waitForIdle()

        // Launch practice from Home -> defaults to Notebook Mode
        composeRule.onNodeWithTag("start_journey_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_hidden_prompt").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().assertIsDisplayed()

        // Switch to Keyboard Mode -> audio buttons stay visible, answer stays hidden, keyboard input appears
        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().assertIsDisplayed()

        // Tapping check while empty shows gentle Arabic reminder without marking wrong
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_empty_reminder").performScrollTo().assertIsDisplayed()

        // Type wrong spelling ("مدرسه" instead of "مدرسة") -> non-punitive comparison + ruleHint + retry button
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("مدرسه")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_mismatch_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("keyboard_typed_comparison").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("keyboard_review_continue_button").performScrollTo().assertIsDisplayed()

        // Tap retry -> clears input -> type exact spelling "مدرسة" -> warm success + revealed word + Next button
        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("مدرسة")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_match_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("مَدْرَسَة")
        composeRule.onNodeWithTag("keyboard_next_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Advanced to item 2 -> switch cleanly back to default Notebook Mode
        composeRule.onNodeWithText("الكلمة ٢ من ٦").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_to_notebook_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_hidden_prompt").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aboutAppDialogAndDeveloperCreditFooterWorkflow() {
        composeRule.waitForIdle()

        // 1. Scroll to bottom of Home screen -> subtle developer footer is visible & tappable
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_developer_footer"))
        composeRule.onNodeWithTag("home_developer_footer")
            .assertIsDisplayed()
            .assertTextContains("تطوير: عزالدين نشوان الحمودي")
            .performClick()
        composeRule.waitForIdle()

        // 2. Verify About App dialog shows exact Arabic app name, tagline, developer credit, and dynamic version
        composeRule.onNodeWithTag("about_app_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("about_app_name_text").assertTextContains("عبقري الإملاء")
        composeRule.onNodeWithTag("about_app_motto_text").assertTextContains("أستمع، أكتب، أكتشف!")
        composeRule.onNodeWithTag("about_app_developer_text")
            .assertTextContains("المطور: عزالدين نشوان الحمودي")
        composeRule.onNodeWithTag("about_app_version_text")
            .assertTextContains("الإصدار:", substring = true)
            .assertTextContains("١.٠", substring = true)
        composeRule.onNodeWithTag("about_app_description_text").assertIsDisplayed()

        // Close dialog cleanly
        composeRule.onNodeWithTag("about_app_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("about_app_dialog").assertDoesNotExist()

        // 3. Open About App dialog from Home top bar info icon
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("open_about_app_button"))
        composeRule.onNodeWithTag("open_about_app_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("about_app_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("about_app_close_button").performClick()
        composeRule.waitForIdle()

        // 4. Open About App dialog from Progress screen
        composeRule.onNodeWithTag("nav_progress").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("progress_list").performScrollToNode(hasTestTag("progress_about_app_button"))
        composeRule.onNodeWithTag("progress_about_app_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("about_app_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("about_app_developer_text")
            .assertTextContains("المطور: عزالدين نشوان الحمودي")
        composeRule.onNodeWithTag("about_app_close_button").performClick()
        composeRule.waitForIdle()

        // 5. Enter Practice screen and confirm developer name does NOT appear there
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("start_journey_button"))
        composeRule.onNodeWithTag("start_journey_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed()
        composeRule.onNodeWithText("عزالدين نشوان الحمودي", substring = true).assertDoesNotExist()
    }

    @Test
    fun multiLevelNavigationFreeExploreAndLevelTwoPracticeWorkflow() {
        composeRule.waitForIdle()

        // 1. Home screen displays colorful Level 1 & Level 2 cards
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_level_card_L01"))
        composeRule.onNodeWithTag("home_level_card_L01")
            .assertIsDisplayed()
            .assertTextContains("المستوى الأول: الانطلاقة المتينة", substring = true)

        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_level_card_L02"))
        composeRule.onNodeWithTag("home_level_card_L02")
            .assertIsDisplayed()
            .assertTextContains("المستوى الثاني: إتقان القواعد الأساسية", substring = true)
            .performClick()
        composeRule.waitForIdle()

        // 2. Opens Levels screen with Level 2 selected & Free Exploration banner visible
        composeRule.onNodeWithTag("level_card_L02").assertIsDisplayed()
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("selected_level_units_header"))
        composeRule.onNodeWithTag("selected_level_units_header")
            .assertTextContains("المستوى الثاني", substring = true)
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("level_free_explore_card"))
        composeRule.onNodeWithTag("level_free_explore_card").assertIsDisplayed()
        composeRule.onNodeWithTag("free_explore_toggle_button").performClick()
        composeRule.waitForIdle()

        // 3. Open Unit 5 (التاء المربوطة والتاء المفتوحة والهاء) via Free Exploration
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("unit_card_U05"))
        composeRule.onNodeWithTag("open_unit_button_U05").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 4. Start Stage 1 of Unit 5 -> Practice screen opens with seamless TTS fallback (no audio error banner)
        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_U05_S1"))
        composeRule.onNodeWithTag("start_stage_button_U05_S1").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_audio_error_banner").assertDoesNotExist()

        // 5. Smart Answer Reveal on Level 2 word («نَافِذَة») shows vocalized word & rule hint cleanly
        composeRule.onNodeWithTag("reveal_answer_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("revealed_answer_text")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("نَافِذَة")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun levelThreeWorldOfHamzasNavigationPracticeAndKeyboardHamzaWorkflow() {
        composeRule.waitForIdle()

        // 1. Home screen displays Level 3 card («المستوى الثالث: عالم الهمزات»)
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_level_card_L03"))
        composeRule.onNodeWithTag("home_level_card_L03")
            .assertIsDisplayed()
            .assertTextContains("المستوى الثالث: عالم الهمزات", substring = true)
            .performClick()
        composeRule.waitForIdle()

        // 2. Opens Levels screen with Level 3 selected & Free Exploration banner visible
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("selected_level_units_header"))
        composeRule.onNodeWithTag("selected_level_units_header")
            .assertTextContains("المستوى الثالث", substring = true)
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("level_free_explore_card"))
        composeRule.onNodeWithTag("free_explore_toggle_button").performClick()
        composeRule.waitForIdle()

        // 3. Open Unit 9 (الهمزة المتوسطة على ألف) Stage 1
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("unit_card_U09"))
        composeRule.onNodeWithTag("open_unit_button_U09").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_U09_S1"))
        composeRule.onNodeWithTag("start_stage_button_U09_S1").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 4. Seamless offline TTS playback at 1.0x and 0.75x with ZERO error banners
        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_audio_error_banner").assertDoesNotExist()

        // 5. Switch to Keyboard Mode -> test strict Hamza check on «مسألة» (typing «مساله» caught, «مسألة» accepted)
        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("مساله")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_mismatch_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("مَسْأَلَة")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("مسألة")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_match_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun levelFourChampionChallengesNavigationPracticeAndKeyboardWorkflow() {
        composeRule.waitForIdle()

        // 1. Home screen displays Level 4 card («المستوى الرابع: تحديات الأبطال»)
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_level_card_L04"))
        composeRule.onNodeWithTag("home_level_card_L04")
            .assertIsDisplayed()
            .assertTextContains("المستوى الرابع: تحديات الأبطال", substring = true)
            .performClick()
        composeRule.waitForIdle()

        // 2. Opens Levels screen with Level 4 selected & Free Exploration banner visible
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("selected_level_units_header"))
        composeRule.onNodeWithTag("selected_level_units_header")
            .assertTextContains("المستوى الرابع", substring = true)
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("level_free_explore_card"))
        composeRule.onNodeWithTag("free_explore_toggle_button").performClick()
        composeRule.waitForIdle()

        // 3. Open Unit 13 (الألف الفارقة والواو الأصلية) Stage 1
        composeRule.onNodeWithTag("units_screen_list").performScrollToNode(hasTestTag("unit_card_U13"))
        composeRule.onNodeWithTag("open_unit_button_U13").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_U13_S1"))
        composeRule.onNodeWithTag("start_stage_button_U13_S1").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 4. Seamless offline TTS playback at 1.0x and 0.75x with ZERO error banners
        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_audio_error_banner").assertDoesNotExist()

        // 5. Switch to Keyboard Mode -> strict check catches missing alif al-fariqah («تعاونو» vs «تعاونوا»)
        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("تعاونو")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_mismatch_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("تَعَاوَنُوا")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("تعاونوا")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_match_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun schoolSubjectsTrackMathematicsOpenEntryAndPracticeWorkflow() {
        composeRule.waitForIdle()

        // 1. Home screen displays BOTH tracks: «مسار قواعد الإملاء» and «مسار المواد الدراسية»
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_track_spelling_card"))
        composeRule.onNodeWithTag("home_track_spelling_card")
            .assertIsDisplayed()
            .assertTextContains("مسار قواعد الإملاء", substring = true)

        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_track_subjects_card"))
        composeRule.onNodeWithTag("home_track_subjects_card")
            .assertIsDisplayed()
            .assertTextContains("مسار المواد الدراسية", substring = true)
            .performClick()
        composeRule.waitForIdle()

        // 2. School Subjects Hub displays Mathematics («الرياضيات») unlocked immediately
        composeRule.onNodeWithTag("subjects_hub_list").performScrollToNode(hasTestTag("subject_card_SUB_MATH"))
        composeRule.onNodeWithTag("subject_card_SUB_MATH")
            .assertIsDisplayed()
            .assertTextContains("الرياضيات", substring = true)
        composeRule.onNodeWithTag("open_subject_button_SUB_MATH").performClick()
        composeRule.waitForIdle()

        // 3. Inside Mathematics: all 3 educational tiers are displayed with Unit 1 of EVERY tier unlocked immediately
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_MATH_T1"))
        composeRule.onNodeWithTag("tier_header_SUB_MATH_T1")
            .assertIsDisplayed()
            .assertTextContains("المستوى التأسيسي (الابتدائي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_MATH_U1"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_MATH_U1").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_MATH_T2"))
        composeRule.onNodeWithTag("tier_header_SUB_MATH_T2")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتوسط (الإعدادي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_MATH_U2"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_MATH_U2").assertIsDisplayed()

        // Unit 2 of الإعدادي starts locked until Unit 1 of الإعدادي completes
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("subject_unit_card_SUB_MATH_U3"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_MATH_U3").assertDoesNotExist()

        // 4. Jump straight into High-School Tier (الثانوي) Unit 1 without completing Elementary/Preparatory!
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_MATH_T3"))
        composeRule.onNodeWithTag("tier_header_SUB_MATH_T3")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتقدم (الثانوي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_MATH_U4"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_MATH_U4").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 5. Open Stage 1 of High-School Math unit -> plays TTS without error banner & checks Keyboard Mode strictly
        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_SUB_MATH_U4_S1"))
        composeRule.onNodeWithTag("start_stage_button_SUB_MATH_U4_S1").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_audio_error_banner").assertDoesNotExist()

        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("تربيعيه")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_mismatch_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("تَرْبِيعِيَّة")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("تربيعية")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_match_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun schoolSubjectsArabicLanguageOpenEntryAndRhetoricPracticeWorkflow() {
        composeRule.waitForIdle()

        // 1. Open «مسار المواد الدراسية» from Home
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_track_subjects_card"))
        composeRule.onNodeWithTag("home_track_subjects_card").performClick()
        composeRule.waitForIdle()

        // 2. Both Mathematics and Arabic Language appear unlocked in the School Subjects Hub
        composeRule.onNodeWithTag("subjects_hub_list").performScrollToNode(hasTestTag("subject_card_SUB_MATH"))
        composeRule.onNodeWithTag("subject_card_SUB_MATH").assertIsDisplayed()

        composeRule.onNodeWithTag("subjects_hub_list").performScrollToNode(hasTestTag("subject_card_SUB_ARABIC"))
        composeRule.onNodeWithTag("subject_card_SUB_ARABIC")
            .assertIsDisplayed()
            .assertTextContains("اللغة العربية", substring = true)
        composeRule.onNodeWithTag("open_subject_button_SUB_ARABIC").performClick()
        composeRule.waitForIdle()

        // 3. Inside Arabic Language: all 3 tiers displayed, Unit 1 of EVERY tier unlocked immediately, Unit 2 of الإعدادي locked
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_ARABIC_T1"))
        composeRule.onNodeWithTag("tier_header_SUB_ARABIC_T1")
            .assertIsDisplayed()
            .assertTextContains("المستوى التأسيسي (الابتدائي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_ARABIC_U1"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_ARABIC_U1").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_ARABIC_T2"))
        composeRule.onNodeWithTag("tier_header_SUB_ARABIC_T2")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتوسط (الإعدادي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_ARABIC_U2"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_ARABIC_U2").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("subject_unit_card_SUB_ARABIC_U3"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_ARABIC_U3").assertDoesNotExist()

        // 4. Jump straight into High-School Rhetoric unit (البلاغة والبيان) without completing earlier tiers
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_ARABIC_T3"))
        composeRule.onNodeWithTag("tier_header_SUB_ARABIC_T3")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتقدم (الثانوي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_ARABIC_U4"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_ARABIC_U4").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 5. Open Stage 1 of Rhetoric -> plays 1.0x & 0.75x TTS cleanly & checks Keyboard Mode strictly (بلاغه vs بلاغة)
        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_SUB_ARABIC_U4_S1"))
        composeRule.onNodeWithTag("start_stage_button_SUB_ARABIC_U4_S1").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_audio_error_banner").assertDoesNotExist()

        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("بلاغه")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_mismatch_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("بَلَاغَة")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("بلاغة")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_match_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun schoolSubjectsScienceOpenEntryAndChemistrySpacePracticeWorkflow() {
        composeRule.waitForIdle()

        // 1. Open «مسار المواد الدراسية» from Home
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_track_subjects_card"))
        composeRule.onNodeWithTag("home_track_subjects_card").performClick()
        composeRule.waitForIdle()

        // 2. All 3 subjects (Math, Arabic Language, Science) appear unlocked in the School Subjects Hub
        composeRule.onNodeWithTag("subjects_hub_list").performScrollToNode(hasTestTag("subject_card_SUB_MATH"))
        composeRule.onNodeWithTag("subject_card_SUB_MATH").assertIsDisplayed()

        composeRule.onNodeWithTag("subjects_hub_list").performScrollToNode(hasTestTag("subject_card_SUB_ARABIC"))
        composeRule.onNodeWithTag("subject_card_SUB_ARABIC").assertIsDisplayed()

        composeRule.onNodeWithTag("subjects_hub_list").performScrollToNode(hasTestTag("subject_card_SUB_SCI"))
        composeRule.onNodeWithTag("subject_card_SUB_SCI")
            .assertIsDisplayed()
            .assertTextContains("العلوم", substring = true)
        composeRule.onNodeWithTag("open_subject_button_SUB_SCI").performClick()
        composeRule.waitForIdle()

        // 3. Inside Science: all 3 tiers displayed, Unit 1 of EVERY tier unlocked immediately, Unit 2 of الإعدادي locked
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_SCI_T1"))
        composeRule.onNodeWithTag("tier_header_SUB_SCI_T1")
            .assertIsDisplayed()
            .assertTextContains("المستوى التأسيسي (الابتدائي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_SCI_U1"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_SCI_U1").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_SCI_T2"))
        composeRule.onNodeWithTag("tier_header_SUB_SCI_T2")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتوسط (الإعدادي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_SCI_U2"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_SCI_U2").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("subject_unit_card_SUB_SCI_U3"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_SCI_U3").assertDoesNotExist()

        // 4. Jump straight into High-School Chemistry & Space unit (الكيمياء والفضاء والعلوم المتقدمة)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_SCI_T3"))
        composeRule.onNodeWithTag("tier_header_SUB_SCI_T3")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتقدم (الثانوي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_SCI_U4"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_SCI_U4").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 5. Open Stage 1 -> plays 1.0x & 0.75x TTS cleanly & checks Keyboard Mode strictly (جزيءات vs جزيئات)
        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_SUB_SCI_U4_S1"))
        composeRule.onNodeWithTag("start_stage_button_SUB_SCI_U4_S1").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_audio_error_banner").assertDoesNotExist()

        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("جزيءات")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_mismatch_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("جُزَيْئَات")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("جزيئات")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_match_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun schoolSubjectsIslamicEducationOpenEntryAndAqeedahPracticeWorkflow() {
        composeRule.waitForIdle()

        // 1. Open «مسار المواد الدراسية» from Home
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_track_subjects_card"))
        composeRule.onNodeWithTag("home_track_subjects_card").performClick()
        composeRule.waitForIdle()

        // 2. All 4 subjects appear unlocked in the School Subjects Hub
        composeRule.onNodeWithTag("subjects_hub_list").performScrollToNode(hasTestTag("subject_card_SUB_ISL"))
        composeRule.onNodeWithTag("subject_card_SUB_ISL")
            .assertIsDisplayed()
            .assertTextContains("التربية الإسلامية", substring = true)
        composeRule.onNodeWithTag("open_subject_button_SUB_ISL").performClick()
        composeRule.waitForIdle()

        // 3. Inside Islamic Education: all 3 tiers displayed, Unit 1 of EVERY tier unlocked immediately, Unit 2 of الإعدادي locked
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_ISL_T1"))
        composeRule.onNodeWithTag("tier_header_SUB_ISL_T1")
            .assertIsDisplayed()
            .assertTextContains("المستوى التأسيسي (الابتدائي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_ISL_U1"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_ISL_U1").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_ISL_T2"))
        composeRule.onNodeWithTag("tier_header_SUB_ISL_T2")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتوسط (الإعدادي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_ISL_U2"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_ISL_U2").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("subject_unit_card_SUB_ISL_U3"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_ISL_U3").assertDoesNotExist()

        // 4. Jump straight into High-School Aqeedah, Ethics & Fiqh unit (العقيدة والأخلاق والفقه)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_ISL_T3"))
        composeRule.onNodeWithTag("tier_header_SUB_ISL_T3")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتقدم (الثانوي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_ISL_U4"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_ISL_U4").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 5. Open Stage 1 -> plays 1.0x & 0.75x TTS cleanly & checks Keyboard Mode strictly (عقيده vs عقيدة)
        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_SUB_ISL_U4_S1"))
        composeRule.onNodeWithTag("start_stage_button_SUB_ISL_U4_S1").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_audio_error_banner").assertDoesNotExist()

        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("عقيده")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_mismatch_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("عَقِيدَة")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("عقيدة")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_match_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun schoolSubjectsSocialStudiesOpenEntryAndModernHistoryPracticeWorkflow() {
        composeRule.waitForIdle()

        // 1. Open «مسار المواد الدراسية» from Home
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_track_subjects_card"))
        composeRule.onNodeWithTag("home_track_subjects_card").performClick()
        composeRule.waitForIdle()

        // 2. Social Studies («الاجتماعيات») appears unlocked in the School Subjects Hub
        composeRule.onNodeWithTag("subjects_hub_list").performScrollToNode(hasTestTag("subject_card_SUB_SOC"))
        composeRule.onNodeWithTag("subject_card_SUB_SOC")
            .assertIsDisplayed()
            .assertTextContains("الاجتماعيات", substring = true)
        composeRule.onNodeWithTag("open_subject_button_SUB_SOC").performClick()
        composeRule.waitForIdle()

        // 3. Inside Social Studies: all 3 tiers displayed, Unit 1 of EVERY tier unlocked immediately, Unit 2 of الإعدادي locked
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_SOC_T1"))
        composeRule.onNodeWithTag("tier_header_SUB_SOC_T1")
            .assertIsDisplayed()
            .assertTextContains("المستوى التأسيسي (الابتدائي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_SOC_U1"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_SOC_U1").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_SOC_T2"))
        composeRule.onNodeWithTag("tier_header_SUB_SOC_T2")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتوسط (الإعدادي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_SOC_U2"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_SOC_U2").assertIsDisplayed()

        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("subject_unit_card_SUB_SOC_U3"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_SOC_U3").assertDoesNotExist()

        // 4. Jump straight into High-School Politics, Economics & Modern History unit
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("tier_header_SUB_SOC_T3"))
        composeRule.onNodeWithTag("tier_header_SUB_SOC_T3")
            .assertIsDisplayed()
            .assertTextContains("المستوى المتقدم (الثانوي)", substring = true)
        composeRule.onNodeWithTag("subject_detail_list").performScrollToNode(hasTestTag("open_subject_unit_button_SUB_SOC_U4"))
        composeRule.onNodeWithTag("open_subject_unit_button_SUB_SOC_U4").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 5. Open Stage 1 -> plays 1.0x & 0.75x TTS cleanly & checks Keyboard Mode strictly (إقتصاد vs اقتصاد)
        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_SUB_SOC_U4_S1"))
        composeRule.onNodeWithTag("start_stage_button_SUB_SOC_U4_S1").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("practice_play_normal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("practice_play_slow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_audio_error_banner").assertDoesNotExist()

        composeRule.onNodeWithTag("switch_to_keyboard_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("إقتصاد")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_mismatch_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertTextContains("اقْتِصَاد")
        composeRule.onNodeWithTag("rule_hint_box").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_retry_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_dictation_input").performScrollTo().performTextInput("اقتصاد")
        composeRule.onNodeWithTag("keyboard_check_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_match_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun rebrandDailyGoalGoldCoinsDialogSoundToggleAndCelebrationUiWorkflow() {
        composeRule.waitForIdle()

        // 1. Home screen displays «عبقري الإملاء» brand, smiling mascot, Daily Goal (٠ / ٢), and Gold Coins badge
        composeRule.onNodeWithTag("home_genius_mascot").assertIsDisplayed()
        composeRule.onNodeWithTag("home_gold_coins_badge")
            .assertIsDisplayed()
            .assertTextContains("٠", substring = true)

        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_daily_goal_card"))
        composeRule.onNodeWithTag("home_daily_goal_card").assertIsDisplayed()
        composeRule.onNodeWithText("هدف اليوم: درسان").assertIsDisplayed()
        composeRule.onNodeWithTag("home_daily_goal_progress_text").assertIsDisplayed()
        composeRule.onNodeWithText("٠ / ٢").assertIsDisplayed()

        // 2. Tap Gold Coins badge -> opens full «متجر العبقري» screen & navigates back cleanly
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_gold_coins_badge"))
        composeRule.onNodeWithTag("home_gold_coins_badge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("genius_shop_screen").assertIsDisplayed()
        composeRule.onNodeWithText("متجر العبقري").assertIsDisplayed()
        composeRule.onNodeWithTag("shop_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("genius_shop_screen").assertDoesNotExist()

        // 3. Sound toggle button on Home screen is accessible and toggleable
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_sound_toggle_button"))
        composeRule.onNodeWithTag("home_sound_toggle_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_sound_toggle_button").performClick()
        composeRule.waitForIdle()

        // 4. Enter Practice -> sound toggle is present, mastering a word shows encouragement banner & awards +5 gold coins
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("start_journey_button"))
        composeRule.onNodeWithTag("start_journey_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("practice_sound_toggle_button").assertIsDisplayed()
        composeRule.onNodeWithTag("reveal_answer_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("assess_mastered_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("self_assessment_feedback_banner").assertIsDisplayed()

        // 5. Return to Home -> Gold Coins counter reflects +5 earned coins («٥»)
        composeRule.onNodeWithTag("practice_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_gold_coins_badge"))
        composeRule.onNodeWithTag("home_gold_coins_badge")
            .assertIsDisplayed()
            .assertTextContains("٥", substring = true)
    }

    @Test
    fun studentProfileNameEditAndGeniusShopUiWorkflow() {
        composeRule.waitForIdle()

        // 1. Default Home screen shows fallback warm greeting «أهلاً بك يا عبقري!» and tappable Profile card
        composeRule.onNodeWithTag("home_profile_card")
            .assertIsDisplayed()
            .assertTextContains("أهلاً بك يا عبقري!", substring = true)
            .assertTextContains("بطل الإملاء", substring = true)

        // 2. Tap Profile card -> opens «ملفي الشخصي», enter & save student name «سارة»
        composeRule.onNodeWithTag("home_profile_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_list").performScrollToNode(hasTestTag("profile_name_input"))
        composeRule.onNodeWithTag("profile_name_input").performTextInput("سارة")
        composeRule.onNodeWithTag("profile_list").performScrollToNode(hasTestTag("profile_save_name_button"))
        composeRule.onNodeWithTag("profile_save_name_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeRule.onNodeWithTag("profile_list")
                    .performScrollToNode(hasTestTag("profile_name_saved_banner"))
                composeRule.onNodeWithTag("profile_name_saved_banner").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("profile_name_saved_banner")
            .assertTextContains("تم حفظ اسمك بنجاح!")

        // 3. Return to Home -> personalized greeting «أهلاً بك يا سارة!» is displayed immediately
        composeRule.onNodeWithTag("profile_list").performScrollToNode(hasTestTag("profile_back_button"))
        composeRule.onNodeWithTag("profile_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_profile_card"))
        composeRule.onNodeWithTag("home_profile_card")
            .assertIsDisplayed()
            .assertTextContains("أهلاً بك يا سارة!", substring = true)

        // 4. Open «متجر العبقري» from Home Gold Coins badge -> inspect all 3 tabs and insufficient-coins guard
        composeRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("home_gold_coins_badge"))
        composeRule.onNodeWithTag("home_gold_coins_badge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("genius_shop_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("shop_gold_coins_balance").assertIsDisplayed()
        composeRule.onNodeWithTag("shop_tab_avatars").assertIsDisplayed()
        composeRule.onNodeWithTag("shop_tab_themes").assertIsDisplayed()
        composeRule.onNodeWithTag("shop_tab_titles").assertIsDisplayed()

        // Starter avatar is equipped; tapping buy on locked avatar with 0 coins shows encouraging Arabic message
        composeRule.onNodeWithTag("shop_items_list")
            .performScrollToNode(hasTestTag("shop_item_card_avatar_little_genius"))
        composeRule.onNodeWithTag("shop_item_equipped_avatar_little_genius").assertIsDisplayed()

        composeRule.onNodeWithTag("shop_items_list")
            .performScrollToNode(hasTestTag("shop_item_buy_avatar_smart_explorer"))
        composeRule.onNodeWithTag("shop_item_buy_avatar_smart_explorer").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shop_insufficient_coins_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("shop_insufficient_message_text")
            .assertTextContains("تحتاج إلى ٤٠ عملة إضافية! واصل التدريب لتجمعها")
        composeRule.onNodeWithTag("shop_insufficient_ok_button").performClick()
        composeRule.waitForIdle()

        // Switch to Themes tab -> starter theme «الصباح المشرق» is equipped
        composeRule.onNodeWithTag("shop_items_list").performScrollToNode(hasTestTag("shop_tab_themes"))
        composeRule.onNodeWithTag("shop_tab_themes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shop_items_list")
            .performScrollToNode(hasTestTag("shop_item_card_theme_bright_morning"))
        composeRule.onNodeWithTag("shop_item_equipped_theme_bright_morning").assertIsDisplayed()

        // Switch to Titles tab -> starter title «بطل الإملاء» is equipped
        composeRule.onNodeWithTag("shop_items_list").performScrollToNode(hasTestTag("shop_tab_titles"))
        composeRule.onNodeWithTag("shop_tab_titles").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shop_items_list")
            .performScrollToNode(hasTestTag("shop_item_card_title_spelling_hero"))
        composeRule.onNodeWithTag("shop_item_equipped_title_spelling_hero").assertIsDisplayed()
    }
}
