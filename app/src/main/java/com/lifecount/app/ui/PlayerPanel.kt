package com.lifecount.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lifecount.app.state.GameState
import com.lifecount.app.state.PlayerState
import com.lifecount.app.state.isDead
import com.lifecount.app.state.winnerPlayerId

@Composable
fun PlayerPanel(
    player: PlayerState,
    state: GameState,
    rotationDegrees: Float,
    modifier: Modifier = Modifier,
    onAdjustLife: (Int, Int) -> Unit,
    onOpenCommanderPanel: (Int) -> Unit,
    onCloseCommanderPanel: () -> Unit,
    onAdjustCommanderDamage: (Int, Int) -> Unit,
) {
    val palette = listOf(
        Color(0xFFE8F4EA),
        Color(0xFFFFF1D8),
        Color(0xFFE9EEFF),
        Color(0xFFFFE4E0),
    )
    val isWinner = winnerPlayerId(state) == player.id
    val hasWinner = winnerPlayerId(state) != null
    val dead = isDead(player, state.settings)
    val commanderActive = state.commanderDamageModePlayerId == player.id
    val accent = if (commanderActive) Color(0xFFB3261E) else Color(0xFF2F5D50)
    val shape = RoundedCornerShape(4.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(if (commanderActive) Color(0xFFFFE1DC) else palette[(player.id - 1).coerceIn(0, 3)])
            .border(
                width = if (commanderActive) 5.dp else 1.dp,
                color = if (commanderActive) Color(0xFFB3261E) else Color(0x33000000),
                shape = shape,
            )
            .testTag("player-panel-${player.id}"),
    ) {
        val compact = maxWidth < 220.dp || maxHeight < 160.dp
        val lifeSize = if (compact) 48.sp else 72.sp
        val actionSize = if (compact) 36.sp else 52.sp
        val statusSize = if (compact) 50.sp else 72.sp
        val labelSize = if (compact) 13.sp else 18.sp

        if (dead || isWinner) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(rotationDegrees),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (dead) "☠" else "🏆",
                    fontSize = statusSize,
                    lineHeight = statusSize,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("status-${player.id}"),
                )
            }
            return@BoxWithConstraints
        }

        val minusOnScreenLeft = isMinusOnScreenLeft(rotationDegrees)
        val minusAction = {
            if (commanderActive) {
                onAdjustCommanderDamage(player.id, 1)
            } else {
                onAdjustLife(player.id, -1)
            }
        }
        val plusAction = {
            if (commanderActive) {
                onAdjustCommanderDamage(player.id, -1)
            } else {
                onAdjustLife(player.id, 1)
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            ActionZone(
                symbol = if (minusOnScreenLeft) "-" else "+",
                fontSize = actionSize,
                accent = accent,
                testTag = if (minusOnScreenLeft) "life-minus-${player.id}" else "life-plus-${player.id}",
                onClick = if (minusOnScreenLeft) minusAction else plusAction,
                modifier = Modifier.weight(0.28f),
            )
            Column(
                modifier = Modifier
                    .weight(0.44f)
                    .fillMaxHeight()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .rotate(rotationDegrees),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = player.name,
                    fontSize = labelSize,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                )
                Text(
                    text = player.life.toString(),
                    fontSize = lifeSize,
                    lineHeight = lifeSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.testTag("life-${player.id}"),
                )
                if (state.settings.commanderModeEnabled && !hasWinner) {
                    TextButton(
                        onClick = {
                            if (commanderActive) {
                                onCloseCommanderPanel()
                            } else {
                                onOpenCommanderPanel(player.id)
                            }
                        },
                        modifier = Modifier.testTag("commander-button-${player.id}"),
                    ) {
                        Text(
                            text = "⚔",
                            fontSize = if (compact) 20.sp else 28.sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
            ActionZone(
                symbol = if (minusOnScreenLeft) "+" else "-",
                fontSize = actionSize,
                accent = accent,
                testTag = if (minusOnScreenLeft) "life-plus-${player.id}" else "life-minus-${player.id}",
                onClick = if (minusOnScreenLeft) plusAction else minusAction,
                modifier = Modifier.weight(0.28f),
            )
        }
    }
}

@Composable
private fun ActionZone(
    symbol: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            fontSize = fontSize,
            lineHeight = fontSize,
            fontWeight = FontWeight.Bold,
            color = accent,
        )
    }
}
