package com.crickettrump.cards3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crickettrump.cards3d.ui.screens.BattleArenaScreen
import com.crickettrump.cards3d.ui.screens.HomeScreen
import com.crickettrump.cards3d.ui.screens.VaultScreen
import com.crickettrump.cards3d.ui.theme.CricketTrumpTheme
import com.crickettrump.cards3d.viewmodel.AppScreen
import com.crickettrump.cards3d.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CricketTrumpTheme {
                val vm: GameViewModel = viewModel()
                val state by vm.uiState.collectAsState()

                Crossfade(targetState = state.screen, label = "screen") { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(
                            state = state,
                            onSelectFormat = vm::setFormat,
                            onSelectMode = vm::setMode,
                            onSelectDifficulty = vm::setDifficulty,
                            onSelectDeckSize = vm::setDeckSize,
                            onRoomCodeChange = vm::setRoomCodeInput,
                            onStartLocalMatch = vm::startLocalMatch,
                            onHostOnline = vm::hostOnlineRoom,
                            onJoinOnline = vm::joinOnlineRoom,
                            onOpenVault = vm::openVault
                        )
                        AppScreen.ARENA -> BattleArenaScreen(
                            state = state,
                            getPortrait = vm::getPortrait,
                            onStatChosen = vm::onStatChosen,
                            onNextRound = vm::onNextRoundClicked,
                            onRevealPassAndPlay = vm::revealPassAndPlayTurn,
                            onExitMatch = vm::goHome
                        )
                        AppScreen.VAULT -> VaultScreen(
                            cricketers = vm.getAllCricketers(),
                            format = state.vaultFormat,
                            searchQuery = state.vaultSearch,
                            getPortrait = vm::getPortrait,
                            onFormatChange = vm::setVaultFormat,
                            onSearchChange = vm::setVaultSearch,
                            onBack = vm::goHome
                        )
                    }
                }
            }
        }
    }
}
