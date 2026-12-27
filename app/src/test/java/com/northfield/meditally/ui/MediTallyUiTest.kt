package com.northfield.meditally.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.meditally.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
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
            composeRule.onAllNodesWithTag("paywall_tier_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo()
        composeRule.onNodeWithTag("switch_pro_preview").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_pro_preview").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("MediTally Pro (QA Preview)", substring = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("paywall_tier_banner").performScrollTo()
        composeRule.onNodeWithTag("paywall_tier_banner")
            .assertTextContains("MediTally Pro (QA Preview)", substring = true)
        composeRule.onNodeWithTag("btn_paywall_done").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("vault_tier_label").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("vault_tier_label")
            .assertTextContains("MediTally Pro (QA Preview)", substring = true)
    }
}
