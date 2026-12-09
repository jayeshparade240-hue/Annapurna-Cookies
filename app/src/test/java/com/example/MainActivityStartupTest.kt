package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityStartupTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_launchesWithoutCrashing_andNavigatesToLogin() {
        composeTestRule.waitForIdle()
        assertTrue(FirebaseApp.getApps(composeTestRule.activity.applicationContext).isNotEmpty())
        composeTestRule.onNodeWithTag("splash_continue_button").assertExists()
        composeTestRule.onNodeWithTag("splash_continue_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_google_button").assertExists()
    }
}
