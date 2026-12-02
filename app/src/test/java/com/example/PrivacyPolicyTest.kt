package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.GameProgressRepository
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameScreenState
import com.example.ui.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrivacyPolicyTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    @Test
    fun settingsPrivacyPolicyRow_opensFullOfflinePolicyAndBackReturnsToSettings() {
        val context = appContext()
        GameProgressRepository(context).setTutorialSeen(true)

        val viewModel = GameViewModel(context)
        viewModel.openSettings()
        assertEquals(GameScreenState.Settings, viewModel.uiState.value.screen)

        composeRule.setContent {
            BubbleDiverQuizTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                when (state.screen) {
                    is GameScreenState.PrivacyPolicy -> {
                        PrivacyPolicyScreen(
                            onBackClicked = { viewModel.openSettings() }
                        )
                    }
                    else -> {
                        SettingsScreen(
                            isMusicEnabled = state.isMusicEnabled,
                            musicVolume = state.musicVolume,
                            isSfxEnabled = state.isSfxEnabled,
                            onMusicEnabledChange = { viewModel.setMusicEnabled(it) },
                            onMusicVolumeChange = { viewModel.setMusicVolume(it) },
                            onSfxEnabledChange = { viewModel.setSfxEnabled(it) },
                            onResetProgress = { viewModel.resetAllProgress() },
                            onBackClicked = { viewModel.returnToHome() },
                            onHowToPlayClick = { viewModel.openTutorialFromSettings() },
                            onPrivacyPolicyClick = { viewModel.openPrivacyPolicy() },
                            onButtonTap = { viewModel.playTap() }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()

        // Verify About section contains the small Privacy Policy line
        composeRule.onNodeWithTag("settings_about_privacy_line").performScrollTo().assertIsDisplayed()

        // Scroll back to and tap the Privacy Policy row
        composeRule.onNodeWithTag("settings_privacy_policy_row").performScrollTo().performClick()

        assertEquals(GameScreenState.PrivacyPolicy, viewModel.uiState.value.screen)
        composeRule.onNodeWithTag("privacy_policy_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("privacy_policy_card").assertIsDisplayed()

        // Verify exact policy content loaded from offline strings
        composeRule.onNodeWithText("Privacy Policy for Coral Climb").assertIsDisplayed()
        composeRule.onNodeWithText("Last updated: 6 December 2026").assertIsDisplayed()
        composeRule.onNodeWithText("What we collect").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("What stays on the device").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("No ads, no tracking, no purchases").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Internet and permissions").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Third parties").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Children").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Changes to this policy").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Contact").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(
            "Questions about this policy: flomyn100@gmail.com\nDeveloper: Flomyn, Gujranwala, Punjab, Pakistan"
        ).performScrollTo().assertIsDisplayed()

        // Back button returns cleanly to Settings
        composeRule.onNodeWithTag("privacy_policy_back_button").performClick()
        assertEquals(GameScreenState.Settings, viewModel.uiState.value.screen)
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
    }
}
