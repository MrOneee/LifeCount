package com.lifecount.app.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class LifeCountUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun defaultStartShowsTwoPlayersAndLifeCanChange() {
        composeRule.setContent {
            LifeCountApp()
        }

        composeRule.onNodeWithTag("start-game").performClick()

        composeRule.onNodeWithTag("player-panel-1").assertIsDisplayed()
        composeRule.onNodeWithTag("player-panel-2").assertIsDisplayed()
        composeRule.onNodeWithTag("life-1").assertTextContains("20")

        composeRule.onNodeWithTag("life-minus-1").performClick()

        composeRule.onNodeWithTag("life-1").assertTextContains("19")
    }

    @Test
    fun fourPlayerModeShowsFourPanels() {
        composeRule.setContent {
            LifeCountApp()
        }

        composeRule.onNodeWithTag("setup-player-count-4").performClick()
        composeRule.onNodeWithTag("start-game").performClick()

        composeRule.onNodeWithTag("player-panel-1").assertIsDisplayed()
        composeRule.onNodeWithTag("player-panel-2").assertIsDisplayed()
        composeRule.onNodeWithTag("player-panel-3").assertIsDisplayed()
        composeRule.onNodeWithTag("player-panel-4").assertIsDisplayed()
    }

    @Test
    fun commanderDamageModeUsesLifeControls() {
        composeRule.setContent {
            LifeCountApp()
        }

        composeRule.onNodeWithTag("commander-toggle").performClick()
        composeRule.onNodeWithTag("start-game").performClick()
        composeRule.onNodeWithTag("commander-button-2").performClick()
        composeRule.onNodeWithTag("life-minus-2").performClick()

        composeRule.onNodeWithTag("life-2").assertTextContains("39")
    }

    @Test
    fun commanderDamageAtLimitShowsOnlyDeathIcon() {
        composeRule.setContent {
            LifeCountApp()
        }

        composeRule.onNodeWithTag("commander-toggle").performClick()
        composeRule.onNodeWithTag("start-game").performClick()
        composeRule.onNodeWithTag("commander-button-2").performClick()
        repeat(21) {
            composeRule.onNodeWithTag("life-minus-2").performClick()
        }

        composeRule.onNodeWithTag("status-2").assertTextContains("☠")
        composeRule.onAllNodesWithTag("life-2").assertCountEquals(0)
        composeRule.onAllNodesWithTag("commander-button-2").assertCountEquals(0)
    }

    @Test
    fun commanderButtonUsesIconOnly() {
        composeRule.setContent {
            LifeCountApp()
        }

        composeRule.onNodeWithTag("commander-toggle").performClick()
        composeRule.onNodeWithTag("start-game").performClick()

        composeRule.onNodeWithTag("commander-button-1").assertIsDisplayed()
    }
}
