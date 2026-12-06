package com.example.tempsafemobile.ui.dashboard

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.example.tempsafemobile.MainActivity
import org.junit.Rule
import org.junit.Test

class SignInEntryTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun signedOutLaunchOpensTheFormWithoutDashboardNavigation() {
        compose.onNodeWithText("Username").assertIsDisplayed()
        compose.onNodeWithText("Sign in").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back to dashboard").assertDoesNotExist()
        compose.onNodeWithText("Saved readings").assertDoesNotExist()
    }
}
