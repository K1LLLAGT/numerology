package net.k1lllagt.numerology

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Smoke test for the onboarding → reading flow.
 * Requires a connected device or emulator; runs in CI via GitHub Actions
 * managed emulator (see .github/workflows/ci.yml).
 */
@RunWith(AndroidJUnit4::class)
class OnboardingFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun onboardingScreen_displaysWelcomeTitle() {
        // If onboarding hasn't been completed yet this will show; if it has,
        // the profiles screen will be visible instead — either way the app launched.
        composeRule.onNodeWithText("Welcome to Numeris")
            .assertIsDisplayed()
    }

    @Test
    fun onboardingButton_disabledWithEmptyName() {
        composeRule.onNodeWithText("Calculate my numbers")
            .assertIsNotEnabled()
    }

    @Test
    fun onboardingButton_enabledAfterNameAndDate() {
        composeRule
            .onNodeWithText("Full name at birth")
            .performTextInput("Jane Doe")
        composeRule
            .onNodeWithText("Birth date (YYYY-MM-DD)")
            .performTextInput("1990-06-15")
        composeRule
            .onNodeWithText("Calculate my numbers")
            .assertIsEnabled()
    }
}
