package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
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
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Conjuguer", appName)
  }

  @Test
  fun `conjugate parler toggles negation and switches tabs`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("parler", substring = false).assertIsDisplayed()
    composeTestRule.onNodeWithText("je parle").assertIsDisplayed()
    composeTestRule.onNodeWithText("tu parles").assertIsDisplayed()

    // Toggle negation
    composeTestRule.onNodeWithTag("negation_toggle").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("je ne parle pas").assertIsDisplayed()

    // Search another verb
    composeTestRule.onNodeWithTag("verb_search_input").performTextReplacement("aller")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("je ne vais pas").assertIsDisplayed()

    // Switch to Practice tab
    composeTestRule.onNodeWithTag("nav_tab_practice").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Study & Practice").assertIsDisplayed()

    // Switch to Library tab
    composeTestRule.onNodeWithTag("nav_tab_library").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Verb Library").assertIsDisplayed()
  }
}
