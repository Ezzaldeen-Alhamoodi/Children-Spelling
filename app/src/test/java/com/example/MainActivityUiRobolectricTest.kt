package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityUiRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchAppNavigateAndCompleteFirstPracticeStep() {
        composeRule.waitForIdle()

        // Home screen renders immediately with stars & start button
        composeRule.onNodeWithTag("home_stars_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("start_journey_button").performScrollTo().assertIsDisplayed()

        // Click "ابدأ رحلتك" -> opens PracticeScreen
        composeRule.onNodeWithTag("start_journey_button").performClick()
        composeRule.waitForIdle()

        // Pinned back button + audio button + hidden prompt + reveal button are displayed
        composeRule.onNodeWithTag("practice_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_play_audio_button").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_hidden_prompt").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("reveal_answer_button").performScrollTo().assertIsDisplayed()

        // Click audio button
        composeRule.onNodeWithTag("practice_play_audio_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Click reveal answer
        composeRule.onNodeWithTag("reveal_answer_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Revealed answer & review toggle appear
        composeRule.onNodeWithTag("revealed_answer_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_review_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Click pinned Next button directly
        composeRule.onNodeWithTag("practice_next_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Pinned Back button is still visible and navigates back cleanly
        composeRule.onNodeWithTag("practice_back_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Switch through all tabs: Units -> UnitDetail -> Back -> Review -> Progress -> Home
        composeRule.onNodeWithTag("nav_units").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("unit_card_U01").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("unit_detail_list").performScrollToNode(hasTestTag("stage_card_U01_S1"))
        composeRule.onNodeWithTag("stage_card_U01_S1").assertIsDisplayed()
        composeRule.onNodeWithTag("unit_detail_back_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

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
}
