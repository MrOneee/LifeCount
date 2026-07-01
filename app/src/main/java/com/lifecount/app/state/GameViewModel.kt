package com.lifecount.app.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lifecount.app.data.SettingsStore
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class LifeCountUiState(
    val setupSettings: GameSettings = GameSettings(
        playerCount = 2,
        startingLife = 20,
        commanderModeEnabled = false,
        commanderDamageLimit = 21,
    ),
    val gameState: GameState? = null,
    val savedGameState: GameState? = null,
    val isMenuOpen: Boolean = false,
    val confirmAction: ConfirmAction? = null,
)

enum class ConfirmAction {
    ResetGame,
    ReturnToSetup,
}

class GameViewModel(
    private val settingsStore: SettingsStore? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LifeCountUiState())
    val uiState: StateFlow<LifeCountUiState> = _uiState

    init {
        settingsStore?.let { store ->
            viewModelScope.launch {
                val settings = store.loadSettings()
                val savedGame = store.loadGameState()
                _uiState.update { state ->
                    state.copy(
                        setupSettings = settings,
                        savedGameState = savedGame,
                    )
                }
            }
        }
    }

    fun setPlayerCount(playerCount: Int) {
        if (playerCount != 2 && playerCount != 4) {
            return
        }
        _uiState.update { state ->
            state.copy(setupSettings = state.setupSettings.copy(playerCount = playerCount))
        }
        persistCurrentState()
    }

    fun setStartingLife(startingLife: Int) {
        _uiState.update { state ->
            state.copy(setupSettings = state.setupSettings.copy(startingLife = startingLife.coerceAtLeast(1)))
        }
        persistCurrentState()
    }

    fun setCommanderModeEnabled(enabled: Boolean) {
        _uiState.update { state ->
            val currentSettings = state.setupSettings
            val nextLife = when {
                enabled && currentSettings.startingLife == 20 -> 40
                !enabled && currentSettings.startingLife == 40 -> 20
                else -> currentSettings.startingLife
            }
            state.copy(
                setupSettings = currentSettings.copy(
                    commanderModeEnabled = enabled,
                    startingLife = nextLife,
                ),
            )
        }
        persistCurrentState()
    }

    fun setCommanderDamageLimit(limit: Int) {
        _uiState.update { state ->
            state.copy(setupSettings = state.setupSettings.copy(commanderDamageLimit = limit.coerceAtLeast(1)))
        }
        persistCurrentState()
    }

    fun startGame() {
        _uiState.update { state ->
            val nextGame = startGame(state.setupSettings)
            state.copy(
                gameState = nextGame,
                savedGameState = nextGame,
                isMenuOpen = false,
                confirmAction = null,
            )
        }
        persistCurrentState()
    }

    fun continueSavedGame() {
        _uiState.update { state ->
            state.copy(gameState = state.savedGameState)
        }
    }

    fun adjustLife(playerId: Int, delta: Int) {
        _uiState.update { state ->
            val nextGame = state.gameState?.let { adjustLife(it, playerId, delta) }
            state.copy(gameState = nextGame, savedGameState = nextGame ?: state.savedGameState)
        }
        persistCurrentState()
    }

    fun adjustCommanderDamage(playerId: Int, delta: Int) {
        _uiState.update { state ->
            val nextGame = state.gameState?.let {
                adjustCommanderDamage(it, playerId, delta)
            }
            state.copy(
                gameState = nextGame,
                savedGameState = nextGame ?: state.savedGameState,
            )
        }
        persistCurrentState()
    }

    fun openCommanderPanel(playerId: Int) {
        _uiState.update { state ->
            val nextGame = state.gameState?.let { openCommanderPanel(it, playerId) }
            state.copy(gameState = nextGame, savedGameState = nextGame ?: state.savedGameState)
        }
        persistCurrentState()
    }

    fun closeCommanderPanel() {
        _uiState.update { state ->
            val nextGame = state.gameState?.let { closeCommanderPanel(it) }
            state.copy(gameState = nextGame, savedGameState = nextGame ?: state.savedGameState)
        }
        persistCurrentState()
    }

    fun openMenu() {
        _uiState.update { it.copy(isMenuOpen = true) }
    }

    fun closeMenu() {
        _uiState.update { it.copy(isMenuOpen = false) }
    }

    fun requestResetGame() {
        _uiState.update { it.copy(isMenuOpen = false, confirmAction = ConfirmAction.ResetGame) }
    }

    fun requestReturnToSetup() {
        _uiState.update { it.copy(isMenuOpen = false, confirmAction = ConfirmAction.ReturnToSetup) }
    }

    fun cancelConfirmation() {
        _uiState.update { it.copy(confirmAction = null) }
    }

    fun confirmAction() {
        _uiState.update { state ->
            when (state.confirmAction) {
                ConfirmAction.ResetGame -> {
                    val nextGame = startGame(state.setupSettings)
                    state.copy(
                        gameState = nextGame,
                        savedGameState = nextGame,
                        confirmAction = null,
                    )
                }
                ConfirmAction.ReturnToSetup -> state.copy(
                    gameState = null,
                    savedGameState = state.gameState ?: state.savedGameState,
                    confirmAction = null,
                )
                null -> state
            }
        }
        persistCurrentState()
    }

    private fun persistCurrentState() {
        val store = settingsStore ?: return
        val state = _uiState.value
        viewModelScope.launch {
            store.saveSettings(state.setupSettings)
            val gameToSave = state.gameState ?: state.savedGameState
            if (gameToSave == null) {
                store.clearGameState()
            } else {
                store.saveGameState(gameToSave)
            }
        }
    }
}

class GameViewModelFactory(
    private val settingsStore: SettingsStore,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            return GameViewModel(settingsStore) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
