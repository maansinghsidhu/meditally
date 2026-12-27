package com.northfield.meditally.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.meditally.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MediTallyUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartDisplaysSeededWaterfallAndNavigatesAllThreeDeckTabs() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("waterfall_canvas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("waterfall_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("audit_ledger_list")
            .performScrollToNode(hasTestTag("line_item_99284"))
        composeRule.onNodeWithTag("line_item_99284").assertIsDisplayed()

        // Switch to Crosswalk and check NCCI pair checker
        composeRule.onNodeWithTag("nav_crosswalk").performClick()
        composeRule.onNodeWithTag("crosswalk_list")
            .performScrollToNode(hasTestTag("btn_check_ncci"))
        composeRule.onNodeWithTag("input_ncci_a").performTextClearance()
        composeRule.onNodeWithTag("input_ncci_a").performTextInput("D0210")
        composeRule.onNodeWithTag("input_ncci_b").performTextClearance()
        composeRule.onNodeWithTag("input_ncci_b").performTextInput("D0274")
        composeRule.onNodeWithTag("btn_check_ncci").performClick()
        composeRule.onNodeWithTag("crosswalk_list")
            .performScrollToNode(hasTestTag("ncci_result_card"))
        composeRule.onNodeWithTag("ncci_result_card").assertIsDisplayed()

        // Switch to Dispute Vault and open Paywall
        composeRule.onNodeWithTag("nav_vault").performClick()
        composeRule.onNodeWithTag("btn_open_paywall").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Current Tier: MediTally Pro (QA Preview)")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithText("Current Tier: MediTally Pro (QA Preview)")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
