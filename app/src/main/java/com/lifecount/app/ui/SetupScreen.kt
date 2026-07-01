package com.lifecount.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lifecount.app.state.GameSettings

@Composable
fun SetupScreen(
    settings: GameSettings,
    onPlayerCountChange: (Int) -> Unit,
    onStartingLifeChange: (Int) -> Unit,
    onCommanderModeChange: (Boolean) -> Unit,
    onCommanderLimitChange: (Int) -> Unit,
    canContinue: Boolean,
    onContinueGame: () -> Unit,
    onStartGame: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "LifeCount",
            fontSize = 36.sp,
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(modifier = Modifier.height(28.dp))

        Text("玩家人数", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FilterChip(
                selected = settings.playerCount == 2,
                onClick = { onPlayerCountChange(2) },
                label = { Text("2") },
                modifier = Modifier.testTag("setup-player-count-2"),
            )
            FilterChip(
                selected = settings.playerCount == 4,
                onClick = { onPlayerCountChange(4) },
                label = { Text("4") },
                modifier = Modifier.testTag("setup-player-count-4"),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        NumberField(
            label = "初始生命",
            value = settings.startingLife,
            onValueChange = onStartingLifeChange,
            testTag = "starting-life-input",
        )

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("指挥官模式")
            Switch(
                checked = settings.commanderModeEnabled,
                onCheckedChange = onCommanderModeChange,
                modifier = Modifier.testTag("commander-toggle"),
            )
        }

        if (settings.commanderModeEnabled) {
            Spacer(modifier = Modifier.height(18.dp))
            NumberField(
                label = "指挥官伤害阈值",
                value = settings.commanderDamageLimit,
                onValueChange = onCommanderLimitChange,
                testTag = "commander-limit-input",
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
        if (canContinue) {
            OutlinedButton(
                onClick = onContinueGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("continue-game"),
            ) {
                Text("继续上一局", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        Button(
            onClick = onStartGame,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start-game"),
        ) {
            Text("开始游戏", fontSize = 18.sp)
        }
    }
}

@Composable
private fun NumberField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(onClick = { onValueChange(value - 1) }) {
            Text("-")
        }
        Spacer(modifier = Modifier.width(12.dp))
        OutlinedTextField(
            value = value.toString(),
            onValueChange = { text -> text.toIntOrNull()?.let(onValueChange) },
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Button(onClick = { onValueChange(value + 1) }) {
            Text("+")
        }
    }
}
