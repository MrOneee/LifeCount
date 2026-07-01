package com.lifecount.app.ui

import kotlin.math.abs

fun shouldUseLandscape(playerCount: Int?): Boolean {
    return playerCount == 4
}

fun isMinusOnScreenLeft(rotationDegrees: Float): Boolean {
    val normalized = ((rotationDegrees % 360f) + 360f) % 360f
    return abs(normalized - 180f) > 0.5f
}
