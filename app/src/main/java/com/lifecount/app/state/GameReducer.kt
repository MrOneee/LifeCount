package com.lifecount.app.state

import kotlin.math.max
import kotlin.math.min

fun startGame(settings: GameSettings): GameState {
    require(settings.playerCount == 2 || settings.playerCount == 4) {
        "playerCount must be 2 or 4"
    }
    require(settings.startingLife > 0) {
        "startingLife must be greater than 0"
    }
    require(settings.commanderDamageLimit > 0) {
        "commanderDamageLimit must be greater than 0"
    }

    val playerIds = (1..settings.playerCount).toList()
    val players = playerIds.map { playerId ->
        PlayerState(
            id = playerId,
            name = "P$playerId",
            life = settings.startingLife,
            commanderDamage = 0,
        )
    }
    return GameState(settings = settings, players = players)
}

fun adjustLife(state: GameState, playerId: Int, delta: Int): GameState {
    if (winnerPlayerId(state) != null) {
        return state
    }
    return state.copy(
        players = state.players.map { player ->
            if (player.id == playerId && isAlive(player, state.settings)) {
                player.copy(life = player.life + delta)
            } else {
                player
            }
        },
    )
}

fun adjustCommanderDamage(
    state: GameState,
    playerId: Int,
    delta: Int,
): GameState {
    if (!state.settings.commanderModeEnabled || delta == 0 || winnerPlayerId(state) != null) {
        return state
    }

    return state.copy(
        players = state.players.map { player ->
            if (player.id != playerId || !isAlive(player, state.settings)) {
                player
            } else {
                val currentDamage = player.commanderDamage
                val appliedDelta = if (delta > 0) {
                    delta
                } else {
                    -min(currentDamage, -delta)
                }
                if (appliedDelta == 0) {
                    player
                } else {
                    player.copy(
                        life = player.life - appliedDelta,
                        commanderDamage = max(0, currentDamage + appliedDelta),
                    )
                }
            }
        },
    )
}

fun openCommanderPanel(state: GameState, playerId: Int): GameState {
    return if (state.players.any { it.id == playerId }) {
        state.copy(commanderDamageModePlayerId = playerId)
    } else {
        state
    }
}

fun closeCommanderPanel(state: GameState): GameState {
    return state.copy(commanderDamageModePlayerId = null)
}

fun isDead(player: PlayerState, settings: GameSettings): Boolean {
    return !isAlive(player, settings)
}

fun isAlive(player: PlayerState, settings: GameSettings): Boolean {
    val commanderDamageLimitReached = settings.commanderModeEnabled &&
        player.commanderDamage >= settings.commanderDamageLimit
    return player.life > 0 && !commanderDamageLimitReached
}

fun alivePlayers(state: GameState): List<PlayerState> {
    return state.players.filter { isAlive(it, state.settings) }
}

fun winnerPlayerId(state: GameState): Int? {
    val alive = alivePlayers(state)
    return if (alive.size == 1) alive.single().id else null
}
