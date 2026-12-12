package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.ui.BirthdayScreen
import com.example.ui.BirthdayViewModel
import com.example.ui.theme.BirthdayBoxTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Birthday Box", appName)
    }

    @Test
    fun `tapping closed gift box reveals happy birthday and replay resets`() {
        val viewModel = BirthdayViewModel(revealDelayMs = 50L)

        composeRule.setContent {
            BirthdayBoxTheme {
                val state = viewModel.uiState.collectAsStateWithLifecycle().value
                BirthdayScreen(
                    uiState = state,
                    onBoxTapped = viewModel::onBoxTapped,
                    onMoreConfetti = viewModel::onMoreConfetti,
                    onReplay = viewModel::onReplay,
                    onToggleMusic = viewModel::onToggleMusic,
                )
            }
        }

        composeRule.onNodeWithTag("gift_box").assertIsDisplayed()
        composeRule.onNodeWithTag("audio_toggle_button")
            .assertIsDisplayed()
            .assertTextContains("Birthday Song")

        composeRule.onNodeWithTag("audio_toggle_button").performClick()
        composeRule.onNodeWithTag("audio_toggle_button")
            .assertTextContains("Music Paused")

        composeRule.onNodeWithTag("gift_box").performClick()

        composeRule.waitUntil(timeoutMillis = 2_000L) {
            runCatching {
                composeRule.onNodeWithTag("happy_birthday_text").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("happy_birthday_text")
            .assertTextContains("Happy Birthday!")

        composeRule.onNodeWithTag("replay_button").performClick()
        composeRule.onNodeWithTag("gift_box").assertIsDisplayed()
    }
}
