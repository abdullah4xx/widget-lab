package com.widget.lab

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
    fun studioScreen_searchFilterAndDarkOnlyEnforcement() {
        composeTestRule.onNodeWithTag("tab_library").assertIsDisplayed()
        // Theme toggle button was intentionally removed in Obsidian Dark-only redesign
        assertEquals(0, composeTestRule.onAllNodesWithTag("topbar_theme_button").fetchSemanticsNodes().size)

        composeTestRule.onNodeWithTag("studio_toggle_live_stage").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("filter_github").performClick()
        composeTestRule.onNodeWithTag("filter_all").performClick()
        composeTestRule.onNodeWithTag("studio_search_input").performTextInput("GitHub")
        composeTestRule.onNodeWithTag("studio_search_input").performTextReplacement("")
    }

    @Test
    fun importAndPromptScreens_validateErrorsAndCopyPrompt() {
        composeTestRule.onNodeWithTag("tab_import").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("import_pick_file_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("import_list").performScrollToNode(hasTestTag("import_json_input"))
        composeTestRule.onNodeWithTag("import_json_input").performTextInput("{\"format\":\"bad\"}")
        composeTestRule.onNodeWithTag("import_list").performScrollToNode(hasTestTag("import_validate_button"))
        composeTestRule.onNodeWithTag("import_validate_button").performClick()
        composeTestRule.onNodeWithTag("import_list").performScrollToNode(hasTestTag("copy_fix_errors_button"))
        composeTestRule.onNodeWithTag("copy_fix_errors_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("tab_prompt").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("prompt_list").performScrollToNode(hasTestTag("prompt_request_input"))
        composeTestRule.onNodeWithTag("prompt_request_input").assertIsDisplayed().performTextInput("ساعة حديثة")
        composeTestRule.onNodeWithTag("prompt_list").performScrollToNode(hasTestTag("copy_model_prompt_button"))
        composeTestRule.onNodeWithTag("copy_model_prompt_button").assertIsDisplayed().performClick()
    }

    @Test
    fun settingsAndDiagnostics_navigationAndControls() {
        composeTestRule.onNodeWithTag("topbar_settings_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_github_input"))
        composeTestRule.onNodeWithTag("settings_github_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_save_button"))
        composeTestRule.onNodeWithTag("settings_save_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_back_button").performClick()

        composeTestRule.onNodeWithTag("topbar_diagnostics_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("copy_diagnostics_report_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("diagnostics_back_button").performClick()
        composeTestRule.onNodeWithTag("tab_library").assertIsDisplayed()
    }

    @Test
    fun editorScreen_opensAndSavesCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>() as WidgetLabApp
        val firstId = context.repository.loadAllWidgets().first().id
        composeTestRule.onNodeWithTag("studio_library_list").performScrollToNode(hasTestTag("edit_widget_$firstId"))
        composeTestRule.onNodeWithTag("edit_widget_$firstId").performClick()
        composeTestRule.onNodeWithTag("editor_list").performScrollToNode(hasTestTag("editor_play_pause_button"))
        composeTestRule.onNodeWithTag("editor_play_pause_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_save_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("tab_library").assertIsDisplayed()
    }
}
