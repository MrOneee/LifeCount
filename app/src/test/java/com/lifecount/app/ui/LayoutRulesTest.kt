package com.lifecount.app.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutRulesTest {
    @Test
    fun landscapeIsOnlyRequiredForFourPlayerGames() {
        assertFalse(shouldUseLandscape(null))
        assertFalse(shouldUseLandscape(2))
        assertTrue(shouldUseLandscape(4))
    }

    @Test
    fun minusAppearsOnPlayersLeftSide() {
        assertTrue(isMinusOnScreenLeft(rotationDegrees = 0f))
        assertFalse(isMinusOnScreenLeft(rotationDegrees = 180f))
    }
}
