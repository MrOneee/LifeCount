package com.lifecount.app.data

import com.lifecount.app.state.GameSettings
import com.lifecount.app.state.adjustCommanderDamage
import com.lifecount.app.state.openCommanderPanel
import com.lifecount.app.state.startGame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsStoreSerializationTest {
    @Test
    fun gameStateCanRoundTripThroughJson() {
        val state = openCommanderPanel(
            adjustCommanderDamage(
                startGame(
                    GameSettings(
                        playerCount = 4,
                        startingLife = 40,
                        commanderModeEnabled = true,
                        commanderDamageLimit = 21,
                    ),
                ),
                playerId = 2,
                delta = 3,
            ),
            playerId = 2,
        )

        val decoded = decodeGameState(encodeGameState(state))

        assertEquals(state, decoded)
    }

    @Test
    fun invalidGameStateJsonReturnsNull() {
        assertNull(decodeGameState("{not valid json"))
    }
}
