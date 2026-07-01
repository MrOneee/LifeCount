package com.lifecount.app.state

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameReducerTest {
    private val normalSettings = GameSettings(
        playerCount = 2,
        startingLife = 20,
        commanderModeEnabled = false,
        commanderDamageLimit = 21,
    )

    private val commanderSettings = GameSettings(
        playerCount = 4,
        startingLife = 40,
        commanderModeEnabled = true,
        commanderDamageLimit = 21,
    )

    @Test
    fun lifeAtZeroIsDead() {
        val state = startGame(normalSettings)

        val afterDamage = adjustLife(state, playerId = 1, delta = -20)

        assertEquals(0, afterDamage.players.first { it.id == 1 }.life)
        assertTrue(isDead(afterDamage.players.first { it.id == 1 }, afterDamage.settings))
    }

    @Test
    fun deadPlayerCannotChangeLife() {
        val deadState = adjustLife(startGame(normalSettings), playerId = 1, delta = -20)

        val unchanged = adjustLife(deadState, playerId = 1, delta = 1)

        assertEquals(0, unchanged.players.first { it.id == 1 }.life)
        assertTrue(isDead(unchanged.players.first { it.id == 1 }, unchanged.settings))
    }

    @Test
    fun commanderDamageAtLimitKillsTarget() {
        val state = startGame(commanderSettings)

        val afterDamage = repeat(21) { current ->
            adjustCommanderDamage(current, playerId = 2, delta = 1)
        } startingWith state

        val target = afterDamage.players.first { it.id == 2 }
        assertEquals(19, target.life)
        assertEquals(21, target.commanderDamage)
        assertTrue(isDead(target, afterDamage.settings))
    }

    @Test
    fun commanderDeadPlayerCannotChangeCommanderDamage() {
        val lethal = repeat(21) { current ->
            adjustCommanderDamage(current, playerId = 2, delta = 1)
        } startingWith startGame(commanderSettings)

        val unchanged = adjustCommanderDamage(lethal, playerId = 2, delta = -1)

        val target = unchanged.players.first { it.id == 2 }
        assertEquals(19, target.life)
        assertEquals(21, target.commanderDamage)
        assertTrue(isDead(target, unchanged.settings))
    }

    @Test
    fun commanderDamageTracksOneTotalForEachPlayer() {
        val state = repeat(20) { current ->
            adjustCommanderDamage(current, playerId = 2, delta = 1)
        } startingWith startGame(commanderSettings.copy(startingLife = 100))

        val target = state.players.first { it.id == 2 }
        assertEquals(80, target.life)
        assertEquals(20, target.commanderDamage)
        assertFalse(isDead(target, state.settings))
    }

    @Test
    fun winnerStatePreventsFurtherLifeChanges() {
        val state = startGame(normalSettings)
        val player1Dead = adjustLife(state, playerId = 1, delta = -20)
        val unchanged = adjustLife(player1Dead, playerId = 2, delta = -20)

        assertEquals(listOf(2), alivePlayers(unchanged).map { it.id })
        assertEquals(2, winnerPlayerId(unchanged))
        assertEquals(20, unchanged.players.first { it.id == 2 }.life)
    }

    @Test
    fun winnerExistsOnlyWhenOnePlayerIsAlive() {
        val state = startGame(normalSettings)

        val oneDead = adjustLife(state, playerId = 2, delta = -20)

        assertEquals(listOf(1), alivePlayers(oneDead).map { it.id })
        assertEquals(1, winnerPlayerId(oneDead))
    }

    @Test
    fun commanderDamageCannotGoBelowZero() {
        val state = startGame(commanderSettings)

        val unchangedBelowZero = adjustCommanderDamage(
            state,
            playerId = 2,
            delta = -1,
        )

        assertEquals(state, unchangedBelowZero)
    }

    private fun repeat(times: Int, block: (GameState) -> GameState): RepeatedChange {
        return RepeatedChange(times, block)
    }

    private infix fun RepeatedChange.startingWith(initial: GameState): GameState {
        return (0 until times).fold(initial) { current, _ -> block(current) }
    }

    private class RepeatedChange(
        val times: Int,
        val block: (GameState) -> GameState,
    )
}
