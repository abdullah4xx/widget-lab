package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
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
    fun readStringFromContext() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun mainActivity_launchesAndNavigatesAcrossTabs() {
        composeTestRule.onNodeWithTag("tab_library").assertIsDisplayed()
        composeTestRule.onNodeWithTag("topbar_theme_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("tab_import").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("import_pick_file_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_prompt").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("prompt_request_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("prompt_list").performScrollToNode(hasTestTag("copy_model_prompt_button"))
        composeTestRule.onNodeWithTag("copy_model_prompt_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_library").performClick()
        composeTestRule.onNodeWithTag("topbar_settings_button").assertIsDisplayed()
    }
}
