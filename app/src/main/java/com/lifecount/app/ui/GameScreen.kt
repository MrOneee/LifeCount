package com.lifecount.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lifecount.app.state.GameState
import com.lifecount.app.state.PlayerState

@Composable
fun GameScreen(
    state: GameState,
    isMenuOpen: Boolean,
    onOpenMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onResetGame: () -> Unit,
    onReturnToSetup: () -> Unit,
    onAdjustLife: (Int, Int) -> Unit,
    onOpenCommanderPanel: (Int) -> Unit,
    onCloseCommanderPanel: () -> Unit,
    onAdjustCommanderDamage: (Int, Int) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (state.settings.playerCount == 2) {
            TwoPlayerLayout(
                state = state,
                onAdjustLife = onAdjustLife,
                onOpenCommanderPanel = onOpenCommanderPanel,
                onCloseCommanderPanel = onCloseCommanderPanel,
                onAdjustCommanderDamage = onAdjustCommanderDamage,
            )
        } else {
            FourPlayerLayout(
                state = state,
                onAdjustLife = onAdjustLife,
                onOpenCommanderPanel = onOpenCommanderPanel,
                onCloseCommanderPanel = onCloseCommanderPanel,
                onAdjustCommanderDamage = onAdjustCommanderDamage,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(8.dp),
        ) {
            TextButton(onClick = onOpenMenu) {
                Text("菜单")
            }
            DropdownMenu(
                expanded = isMenuOpen,
                onDismissRequest = onCloseMenu,
            ) {
                DropdownMenuItem(
                    text = { Text("重新开始") },
                    onClick = onResetGame,
                )
                DropdownMenuItem(
                    text = { Text("返回主界面") },
                    onClick = onReturnToSetup,
                )
            }
        }
    }
}

@Composable
private fun TwoPlayerLayout(
    state: GameState,
    onAdjustLife: (Int, Int) -> Unit,
    onOpenCommanderPanel: (Int) -> Unit,
    onCloseCommanderPanel: () -> Unit,
    onAdjustCommanderDamage: (Int, Int) -> Unit,
) {
    val players = state.players
    Column(modifier = Modifier.fillMaxSize()) {
        PlayerPanel(
            player = players[1],
            state = state,
            rotationDegrees = 180f,
            modifier = Modifier.weight(1f),
            onAdjustLife = onAdjustLife,
            onOpenCommanderPanel = onOpenCommanderPanel,
            onCloseCommanderPanel = onCloseCommanderPanel,
            onAdjustCommanderDamage = onAdjustCommanderDamage,
        )
        PlayerPanel(
            player = players[0],
            state = state,
            rotationDegrees = 0f,
            modifier = Modifier.weight(1f),
            onAdjustLife = onAdjustLife,
            onOpenCommanderPanel = onOpenCommanderPanel,
            onCloseCommanderPanel = onCloseCommanderPanel,
            onAdjustCommanderDamage = onAdjustCommanderDamage,
        )
    }
}

@Composable
private fun FourPlayerLayout(
    state: GameState,
    onAdjustLife: (Int, Int) -> Unit,
    onOpenCommanderPanel: (Int) -> Unit,
    onCloseCommanderPanel: () -> Unit,
    onAdjustCommanderDamage: (Int, Int) -> Unit,
) {
    val byId: Map<Int, PlayerState> = state.players.associateBy { it.id }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.weight(1f)) {
            PlayerPanel(
                player = byId.getValue(3),
                state = state,
                rotationDegrees = 180f,
                modifier = Modifier.weight(1f),
                onAdjustLife = onAdjustLife,
                onOpenCommanderPanel = onOpenCommanderPanel,
                onCloseCommanderPanel = onCloseCommanderPanel,
                onAdjustCommanderDamage = onAdjustCommanderDamage,
            )
            PlayerPanel(
                player = byId.getValue(4),
                state = state,
                rotationDegrees = 180f,
                modifier = Modifier.weight(1f),
                onAdjustLife = onAdjustLife,
                onOpenCommanderPanel = onOpenCommanderPanel,
                onCloseCommanderPanel = onCloseCommanderPanel,
                onAdjustCommanderDamage = onAdjustCommanderDamage,
            )
        }
        Row(modifier = Modifier.weight(1f)) {
            PlayerPanel(
                player = byId.getValue(1),
                state = state,
                rotationDegrees = 0f,
                modifier = Modifier.weight(1f),
                onAdjustLife = onAdjustLife,
                onOpenCommanderPanel = onOpenCommanderPanel,
                onCloseCommanderPanel = onCloseCommanderPanel,
                onAdjustCommanderDamage = onAdjustCommanderDamage,
            )
            PlayerPanel(
                player = byId.getValue(2),
                state = state,
                rotationDegrees = 0f,
                modifier = Modifier.weight(1f),
                onAdjustLife = onAdjustLife,
                onOpenCommanderPanel = onOpenCommanderPanel,
                onCloseCommanderPanel = onCloseCommanderPanel,
                onAdjustCommanderDamage = onAdjustCommanderDamage,
            )
        }
    }
}
