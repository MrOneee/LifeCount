package com.lifecount.app.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lifecount.app.data.SettingsStore
import com.lifecount.app.state.ConfirmAction
import com.lifecount.app.state.GameViewModelFactory
import com.lifecount.app.state.GameViewModel

@Composable
fun LifeCountApp(
    providedViewModel: GameViewModel? = null,
) {
    val context = LocalContext.current.applicationContext
    val factory = remember(context) {
        GameViewModelFactory(SettingsStore(context))
    }
    val viewModel: GameViewModel = providedViewModel ?: viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsState()
    val activity = LocalContext.current as? Activity
    val preferredOrientation = if (shouldUseLandscape(uiState.gameState?.settings?.playerCount)) {
        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    } else {
        ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
    }

    DisposableEffect(activity, preferredOrientation) {
        val previousOrientation = activity?.requestedOrientation
        activity?.requestedOrientation = preferredOrientation
        onDispose {
            if (previousOrientation != null) {
                activity.requestedOrientation = previousOrientation
            }
        }
    }

    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            val gameState = uiState.gameState
            if (gameState == null) {
                SetupScreen(
                    settings = uiState.setupSettings,
                    onPlayerCountChange = viewModel::setPlayerCount,
                    onStartingLifeChange = viewModel::setStartingLife,
                    onCommanderModeChange = viewModel::setCommanderModeEnabled,
                    onCommanderLimitChange = viewModel::setCommanderDamageLimit,
                    canContinue = uiState.savedGameState != null,
                    onContinueGame = viewModel::continueSavedGame,
                    onStartGame = viewModel::startGame,
                )
            } else {
                GameScreen(
                    state = gameState,
                    isMenuOpen = uiState.isMenuOpen,
                    onOpenMenu = viewModel::openMenu,
                    onCloseMenu = viewModel::closeMenu,
                    onResetGame = viewModel::requestResetGame,
                    onReturnToSetup = viewModel::requestReturnToSetup,
                    onAdjustLife = viewModel::adjustLife,
                    onOpenCommanderPanel = viewModel::openCommanderPanel,
                    onCloseCommanderPanel = viewModel::closeCommanderPanel,
                    onAdjustCommanderDamage = viewModel::adjustCommanderDamage,
                )
            }

            uiState.confirmAction?.let { action ->
                ConfirmationDialog(
                    action = action,
                    onConfirm = viewModel::confirmAction,
                    onDismiss = viewModel::cancelConfirmation,
                )
            }
        }
    }
}

@Composable
private fun ConfirmationDialog(
    action: ConfirmAction,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val title = remember(action) {
        when (action) {
            ConfirmAction.ResetGame -> "重新开始？"
            ConfirmAction.ReturnToSetup -> "返回主界面？"
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text("当前对局改动会被替换。") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("确认")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        },
    )
}
