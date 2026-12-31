package com.crickettrump.cards3d.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.crickettrump.cards3d.data.CricketerRepository
import com.crickettrump.cards3d.model.*
import com.crickettrump.cards3d.network.OnlineMatchClient
import com.crickettrump.cards3d.network.OnlinePacket
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppScreen {
    HOME, ARENA, VAULT
}

enum class TurnOwner {
    PLAYER_1, PLAYER_2
}

enum class RoundPhase {
    CHOOSE_STAT,
    OPPONENT_THINKING,
    PASS_DEVICE_SHIELD,
    REVEALED,
    MATCH_OVER
}

enum class RoundOutcome {
    PLAYER_1_WIN, PLAYER_2_WIN, TIE
}

data class GameUiState(
    val screen: AppScreen = AppScreen.HOME,
    val format: CricketFormat = CricketFormat.WHITE_BALL,
    val mode: GameMode = GameMode.VS_AI,
    val difficulty: AiDifficulty = AiDifficulty.PRO,
    val deckSize: DeckSize = DeckSize.CLASSIC_16,
    val player1Name: String = "You",
    val player2Name: String = "AI Legend",
    val player1Deck: List<Cricketer> = emptyList(),
    val player2Deck: List<Cricketer> = emptyList(),
    val tiePot: List<Cricketer> = emptyList(),
    val currentTurn: TurnOwner = TurnOwner.PLAYER_1,
    val phase: RoundPhase = RoundPhase.CHOOSE_STAT,
    val selectedStat: StatType? = null,
    val roundOutcome: RoundOutcome? = null,
    val roundNumber: Int = 1,
    val roundMessage: String = "Tap any stat on your 3D card to challenge!",
    // Online Multiplayer state
    val roomCode: String = "",
    val isOnlineHost: Boolean = true,
    val onlineStatus: String = "",
    val isConnectingOnline: Boolean = false,
    // Vault state
    val vaultSearch: String = "",
    val vaultFormat: CricketFormat = CricketFormat.WHITE_BALL
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CricketerRepository(application.applicationContext)
    private val onlineClient = OnlineMatchClient()
    private val deviceId = UUID.randomUUID().toString().take(8)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var onlinePollJob: Job? = null
    private var lastHandledOnlineRound = -1
    private var lastPollEpochSec = 0L

    fun getAllCricketers(): List<Cricketer> = repository.getAllCricketers()

    fun getPortrait(portraitFile: String): Bitmap? = repository.loadPortraitBitmap(portraitFile)

    fun setFormat(format: CricketFormat) {
        _uiState.update { it.copy(format = format) }
    }

    fun setMode(mode: GameMode) {
        val p2 = when (mode) {
            GameMode.VS_AI -> "AI ${_uiState.value.difficulty.title}"
            GameMode.PASS_AND_PLAY -> "Player 2"
            GameMode.ONLINE -> "Online Rival"
        }
        val p1 = if (mode == GameMode.PASS_AND_PLAY) "Player 1" else "You"
        _uiState.update { it.copy(mode = mode, player1Name = p1, player2Name = p2, onlineStatus = "") }
    }

    fun setDifficulty(difficulty: AiDifficulty) {
        _uiState.update {
            it.copy(
                difficulty = difficulty,
                player2Name = if (it.mode == GameMode.VS_AI) "AI ${difficulty.title}" else it.player2Name
            )
        }
    }

    fun setDeckSize(deckSize: DeckSize) {
        _uiState.update { it.copy(deckSize = deckSize) }
    }

    fun setRoomCodeInput(code: String) {
        _uiState.update { it.copy(roomCode = code.uppercase().filter { c -> c.isLetterOrDigit() }.take(8)) }
    }

    fun openVault() {
        _uiState.update { it.copy(screen = AppScreen.VAULT, vaultFormat = it.format) }
    }

    fun setVaultFormat(format: CricketFormat) {
        _uiState.update { it.copy(vaultFormat = format) }
    }

    fun setVaultSearch(query: String) {
        _uiState.update { it.copy(vaultSearch = query) }
    }

    fun goHome() {
        onlinePollJob?.cancel()
        _uiState.update { it.copy(screen = AppScreen.HOME, isConnectingOnline = false, onlineStatus = "") }
    }

    fun startLocalMatch() {
        val state = _uiState.value
        val shuffled = repository.getAllCricketers().shuffled()
        val count = state.deckSize.cardsPerPlayer.coerceAtMost(shuffled.size / 2)
        val p1Deck = shuffled.take(count)
        val p2Deck = shuffled.drop(count).take(count)

        _uiState.update {
            it.copy(
                screen = AppScreen.ARENA,
                player1Deck = p1Deck,
                player2Deck = p2Deck,
                tiePot = emptyList(),
                currentTurn = TurnOwner.PLAYER_1,
                phase = RoundPhase.CHOOSE_STAT,
                selectedStat = null,
                roundOutcome = null,
                roundNumber = 1,
                roundMessage = "${it.player1Name}: Choose a stat on your 3D card!"
            )
        }
    }

    fun hostOnlineRoom() {
        val code = "CR" + (1000..9999).random().toString()
        val state = _uiState.value
        val shuffled = repository.getAllCricketers().shuffled()
        val count = state.deckSize.cardsPerPlayer.coerceAtMost(shuffled.size / 2)
        val hostDeck = shuffled.take(count)
        val guestDeck = shuffled.drop(count).take(count)

        lastHandledOnlineRound = -1
        lastPollEpochSec = (System.currentTimeMillis() / 1000L) - 5L

        _uiState.update {
            it.copy(
                roomCode = code,
                isOnlineHost = true,
                isConnectingOnline = true,
                onlineStatus = "Room $code created! Waiting for friend to join..."
            )
        }

        viewModelScope.launch {
            val initPacket = OnlinePacket(
                senderId = deviceId,
                type = "HOST_INIT",
                format = state.format.name,
                hostDeck = hostDeck.map { it.id },
                guestDeck = guestDeck.map { it.id },
                round = 0
            )
            val res = onlineClient.sendPacket(code, initPacket)
            if (res.isFailure) {
                _uiState.update {
                    it.copy(
                        isConnectingOnline = false,
                        onlineStatus = "Failed to create room: ${res.exceptionOrNull()?.message}"
                    )
                }
                return@launch
            }
            startOnlinePolling(code) { packet ->
                if (packet.type == "GUEST_JOIN" && packet.senderId != deviceId) {
                    _uiState.update {
                        it.copy(
                            screen = AppScreen.ARENA,
                            isConnectingOnline = false,
                            player1Name = "You (Host)",
                            player2Name = "Friend",
                            player1Deck = hostDeck,
                            player2Deck = guestDeck,
                            tiePot = emptyList(),
                            currentTurn = TurnOwner.PLAYER_1,
                            phase = RoundPhase.CHOOSE_STAT,
                            selectedStat = null,
                            roundOutcome = null,
                            roundNumber = 1,
                            onlineStatus = "Connected!",
                            roundMessage = "Friend joined! Tap any stat to start."
                        )
                    }
                }
            }
        }
    }

    fun joinOnlineRoom() {
        val code = _uiState.value.roomCode.trim().uppercase()
        if (code.length < 4) {
            _uiState.update { it.copy(onlineStatus = "Enter a valid Room Code (e.g. CR4829)") }
            return
        }
        lastHandledOnlineRound = -1
        lastPollEpochSec = (System.currentTimeMillis() / 1000L) - 300L

        _uiState.update {
            it.copy(
                isOnlineHost = false,
                isConnectingOnline = true,
                onlineStatus = "Joining room $code..."
            )
        }

        startOnlinePolling(code) { packet ->
            if (packet.type == "HOST_INIT" && packet.senderId != deviceId && _uiState.value.screen != AppScreen.ARENA) {
                val fmt = runCatching { CricketFormat.valueOf(packet.format ?: "WHITE_BALL") }
                    .getOrDefault(CricketFormat.WHITE_BALL)
                val myDeck = (packet.guestDeck ?: emptyList()).mapNotNull { repository.getById(it) }
                val rivalDeck = (packet.hostDeck ?: emptyList()).mapNotNull { repository.getById(it) }
                if (myDeck.isNotEmpty() && rivalDeck.isNotEmpty()) {
                    viewModelScope.launch {
                        onlineClient.sendPacket(
                            code,
                            OnlinePacket(senderId = deviceId, type = "GUEST_JOIN", round = 0)
                        )
                    }
                    _uiState.update {
                        it.copy(
                            screen = AppScreen.ARENA,
                            format = fmt,
                            isConnectingOnline = false,
                            player1Name = "You (Guest)",
                            player2Name = "Host",
                            player1Deck = myDeck,
                            player2Deck = rivalDeck,
                            tiePot = emptyList(),
                            currentTurn = TurnOwner.PLAYER_2,
                            phase = RoundPhase.OPPONENT_THINKING,
                            selectedStat = null,
                            roundOutcome = null,
                            roundNumber = 1,
                            onlineStatus = "Connected!",
                            roundMessage = "Connected! Waiting for Host to pick first stat..."
                        )
                    }
                }
            }
        }
    }

    private fun startOnlinePolling(code: String, onHandshake: (OnlinePacket) -> Unit) {
        onlinePollJob?.cancel()
        onlinePollJob = viewModelScope.launch {
            while (isActive) {
                val res = onlineClient.pollPackets(code, lastPollEpochSec)
                res.onSuccess { packets ->
                    for (pkt in packets) {
                        if (pkt.senderId == deviceId) continue
                        if (pkt.type == "HOST_INIT" || pkt.type == "GUEST_JOIN") {
                            onHandshake(pkt)
                        } else if (pkt.type == "PICK_STAT" && pkt.round > lastHandledOnlineRound) {
                            lastHandledOnlineRound = pkt.round
                            val stat = runCatching { StatType.valueOf(pkt.stat ?: "") }.getOrNull()
                            if (stat != null) {
                                resolveRound(stat)
                            }
                        } else if (pkt.type == "NEXT_ROUND" && pkt.round > lastHandledOnlineRound) {
                            lastHandledOnlineRound = pkt.round
                            advanceToNextRoundLocal()
                        }
                    }
                    lastPollEpochSec = (System.currentTimeMillis() / 1000L) - 2L
                }
                delay(1500)
            }
        }
    }

    fun onStatChosen(stat: StatType) {
        val state = _uiState.value
        if (state.phase != RoundPhase.CHOOSE_STAT) return

        if (state.mode == GameMode.ONLINE) {
            val isMyTurn = state.currentTurn == TurnOwner.PLAYER_1
            if (!isMyTurn) return
            viewModelScope.launch {
                onlineClient.sendPacket(
                    state.roomCode,
                    OnlinePacket(
                        senderId = deviceId,
                        type = "PICK_STAT",
                        stat = stat.name,
                        round = state.roundNumber
                    )
                )
            }
        }
        resolveRound(stat)
    }

    private fun resolveRound(stat: StatType) {
        val state = _uiState.value
        val c1 = state.player1Deck.firstOrNull() ?: return
        val c2 = state.player2Deck.firstOrNull() ?: return

        val v1 = c1.statValue(state.format, stat)
        val v2 = c2.statValue(state.format, stat)

        val outcome = when {
            v1 > v2 -> RoundOutcome.PLAYER_1_WIN
            v2 > v1 -> RoundOutcome.PLAYER_2_WIN
            else -> RoundOutcome.TIE
        }

        val s1 = c1.formattedStat(state.format, stat)
        val s2 = c2.formattedStat(state.format, stat)
        val msg = when (outcome) {
            RoundOutcome.PLAYER_1_WIN -> "${state.player1Name} wins! ${c1.name} ($s1) beats ${c2.name} ($s2)"
            RoundOutcome.PLAYER_2_WIN -> "${state.player2Name} wins! ${c2.name} ($s2) beats ${c1.name} ($s1)"
            RoundOutcome.TIE -> "Tie on ${stat.label} ($s1 vs $s2)! Cards added to Tie Pot."
        }

        _uiState.update {
            it.copy(
                phase = RoundPhase.REVEALED,
                selectedStat = stat,
                roundOutcome = outcome,
                roundMessage = msg
            )
        }
    }

    fun onNextRoundClicked() {
        val state = _uiState.value
        if (state.phase != RoundPhase.REVEALED) return

        if (state.mode == GameMode.ONLINE) {
            viewModelScope.launch {
                onlineClient.sendPacket(
                    state.roomCode,
                    OnlinePacket(
                        senderId = deviceId,
                        type = "NEXT_ROUND",
                        round = state.roundNumber * 100 + 1
                    )
                )
            }
        }
        advanceToNextRoundLocal()
    }

    private fun advanceToNextRoundLocal() {
        val state = _uiState.value
        val c1 = state.player1Deck.firstOrNull() ?: return
        val c2 = state.player2Deck.firstOrNull() ?: return
        val rest1 = state.player1Deck.drop(1)
        val rest2 = state.player2Deck.drop(1)

        val (newDeck1, newDeck2, newPot, nextTurn) = when (state.roundOutcome) {
            RoundOutcome.PLAYER_1_WIN -> Quad(
                rest1 + listOf(c1, c2) + state.tiePot,
                rest2,
                emptyList(),
                TurnOwner.PLAYER_1
            )
            RoundOutcome.PLAYER_2_WIN -> Quad(
                rest1,
                rest2 + listOf(c2, c1) + state.tiePot,
                emptyList(),
                TurnOwner.PLAYER_2
            )
            RoundOutcome.TIE, null -> Quad(
                rest1,
                rest2,
                state.tiePot + listOf(c1, c2),
                state.currentTurn
            )
        }

        if (newDeck1.isEmpty() || newDeck2.isEmpty()) {
            val winnerMsg = if (newDeck1.isNotEmpty()) {
                "${state.player1Name} wins the Trophy! All ${newDeck1.size} cards captured."
            } else {
                "${state.player2Name} wins the Trophy! All ${newDeck2.size} cards captured."
            }
            _uiState.update {
                it.copy(
                    player1Deck = newDeck1,
                    player2Deck = newDeck2,
                    tiePot = newPot,
                    phase = RoundPhase.MATCH_OVER,
                    roundMessage = winnerMsg
                )
            }
            return
        }

        val nextRound = state.roundNumber + 1
        val nextPhase = when (state.mode) {
            GameMode.VS_AI -> if (nextTurn == TurnOwner.PLAYER_1) RoundPhase.CHOOSE_STAT else RoundPhase.OPPONENT_THINKING
            GameMode.PASS_AND_PLAY -> RoundPhase.PASS_DEVICE_SHIELD
            GameMode.ONLINE -> if (nextTurn == TurnOwner.PLAYER_1) RoundPhase.CHOOSE_STAT else RoundPhase.OPPONENT_THINKING
        }

        val nextPrompt = when (nextPhase) {
            RoundPhase.CHOOSE_STAT -> "${state.player1Name}: Your turn! Pick a stat on your 3D card."
            RoundPhase.PASS_DEVICE_SHIELD -> "Pass device to ${if (nextTurn == TurnOwner.PLAYER_1) state.player1Name else state.player2Name}"
            RoundPhase.OPPONENT_THINKING -> "${state.player2Name} is choosing a stat..."
            else -> ""
        }

        _uiState.update {
            it.copy(
                player1Deck = newDeck1,
                player2Deck = newDeck2,
                tiePot = newPot,
                currentTurn = nextTurn,
                phase = nextPhase,
                selectedStat = null,
                roundOutcome = null,
                roundNumber = nextRound,
                roundMessage = nextPrompt
            )
        }

        if (state.mode == GameMode.VS_AI && nextTurn == TurnOwner.PLAYER_2) {
            triggerAiTurn()
        }
    }

    fun revealPassAndPlayTurn() {
        val state = _uiState.value
        if (state.phase != RoundPhase.PASS_DEVICE_SHIELD) return
        val activeName = if (state.currentTurn == TurnOwner.PLAYER_1) state.player1Name else state.player2Name
        _uiState.update {
            it.copy(
                phase = RoundPhase.CHOOSE_STAT,
                roundMessage = "$activeName: Choose a stat on your 3D card!"
            )
        }
    }

    private fun triggerAiTurn() {
        viewModelScope.launch {
            delay(1100)
            val state = _uiState.value
            if (state.phase != RoundPhase.OPPONENT_THINKING || state.mode != GameMode.VS_AI) return@launch
            val aiCard = state.player2Deck.firstOrNull() ?: return@launch
            val stat = pickAiStat(aiCard, state.format, state.difficulty)
            resolveRound(stat)
        }
    }

    private fun pickAiStat(card: Cricketer, format: CricketFormat, difficulty: AiDifficulty): StatType {
        val stats = StatType.entries
        return when (difficulty) {
            AiDifficulty.ROOKIE -> stats.random()
            AiDifficulty.PRO -> {
                val all = repository.getAllCricketers()
                stats.sortedByDescending { stat ->
                    val valCard = card.statValue(format, stat)
                    all.count { it.statValue(format, stat) <= valCard }
                }.take(3).random()
            }
            AiDifficulty.LEGEND -> {
                val all = repository.getAllCricketers()
                stats.maxByOrNull { stat ->
                    val valCard = card.statValue(format, stat)
                    all.count { it.statValue(format, stat) <= valCard }
                } ?: StatType.RUNS
            }
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    override fun onCleared() {
        super.onCleared()
        onlinePollJob?.cancel()
    }
}
