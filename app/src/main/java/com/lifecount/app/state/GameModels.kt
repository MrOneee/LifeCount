package com.lifecount.app.state

import kotlinx.serialization.Serializable

@Serializable
data class GameSettings(
    val playerCount: Int,
    val startingLife: Int,
    val commanderModeEnabled: Boolean,
    val commanderDamageLimit: Int,
)

@Serializable
data class PlayerState(
    val id: Int,
    val name: String,
    val life: Int,
    val commanderDamage: Int = 0,
)

@Serializable
data class GameState(
    val settings: GameSettings,
    val players: List<PlayerState>,
    val commanderDamageModePlayerId: Int? = null,
)
