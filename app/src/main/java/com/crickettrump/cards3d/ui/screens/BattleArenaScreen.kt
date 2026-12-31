package com.crickettrump.cards3d.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crickettrump.cards3d.model.CricketFormat
import com.crickettrump.cards3d.model.GameMode
import com.crickettrump.cards3d.model.StatType
import com.crickettrump.cards3d.ui.components.CardHighlightState
import com.crickettrump.cards3d.ui.components.TrumpCard3D
import com.crickettrump.cards3d.ui.theme.*
import com.crickettrump.cards3d.viewmodel.GameUiState
import com.crickettrump.cards3d.viewmodel.RoundOutcome
import com.crickettrump.cards3d.viewmodel.RoundPhase
import com.crickettrump.cards3d.viewmodel.TurnOwner

@Composable
fun BattleArenaScreen(
    state: GameUiState,
    getPortrait: (String) -> Bitmap?,
    onStatChosen: (StatType) -> Unit,
    onNextRound: () -> Unit,
    onRevealPassAndPlay: () -> Unit,
    onExitMatch: () -> Unit
) {
    val isPassAndPlayP2Turn = state.mode == GameMode.PASS_AND_PLAY &&
        state.currentTurn == TurnOwner.PLAYER_2 &&
        state.phase != RoundPhase.REVEALED

    val myCard = if (isPassAndPlayP2Turn) state.player2Deck.firstOrNull() else state.player1Deck.firstOrNull()
    val rivalCard = if (isPassAndPlayP2Turn) state.player1Deck.firstOrNull() else state.player2Deck.firstOrNull()

    // Single-card reveal toggle: when revealed, default to showing Opponent's 3D card first,
    // and let the user flip between Opponent Card and Your Card!
    var showOpponentInReveal by remember(state.roundNumber, state.phase) {
        mutableStateOf(state.phase == RoundPhase.REVEALED || state.phase == RoundPhase.OPPONENT_THINKING)
    }

    val showingOpponent = when (state.phase) {
        RoundPhase.CHOOSE_STAT -> false
        RoundPhase.OPPONENT_THINKING -> true
        RoundPhase.REVEALED -> showOpponentInReveal
        else -> false
    }

    val displayedCard = if (showingOpponent) rivalCard else myCard
    val displayedFaceUp = when (state.phase) {
        RoundPhase.OPPONENT_THINKING -> false
        else -> true
    }

    val myHighlight = when (state.roundOutcome) {
        RoundOutcome.PLAYER_1_WIN -> if (isPassAndPlayP2Turn) CardHighlightState.LOSER else CardHighlightState.WINNER
        RoundOutcome.PLAYER_2_WIN -> if (isPassAndPlayP2Turn) CardHighlightState.WINNER else CardHighlightState.LOSER
        RoundOutcome.TIE -> CardHighlightState.TIE
        null -> CardHighlightState.NONE
    }
    val rivalHighlight = when (state.roundOutcome) {
        RoundOutcome.PLAYER_1_WIN -> if (isPassAndPlayP2Turn) CardHighlightState.WINNER else CardHighlightState.LOSER
        RoundOutcome.PLAYER_2_WIN -> if (isPassAndPlayP2Turn) CardHighlightState.LOSER else CardHighlightState.WINNER
        RoundOutcome.TIE -> CardHighlightState.TIE
        null -> CardHighlightState.NONE
    }

    val bottomInteractive = state.phase == RoundPhase.CHOOSE_STAT &&
        !showingOpponent &&
        (state.mode != GameMode.ONLINE || state.currentTurn == TurnOwner.PLAYER_1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B2218), StadiumMidnight, Color(0xFF040A07))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Scoreboard HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExitMatch, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit", tint = TextPrimary)
                }

                ScorePill(
                    name = state.player1Name,
                    count = state.player1Deck.size,
                    active = state.currentTurn == TurnOwner.PLAYER_1,
                    accent = WhiteBallCyan
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (state.format == CricketFormat.WHITE_BALL) "WHITE BALL" else "RED BALL",
                        color = GoldAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                    if (state.tiePot.isNotEmpty()) {
                        Text(
                            text = "POT: ${state.tiePot.size}",
                            color = GoldAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "RD ${state.roundNumber}",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }

                ScorePill(
                    name = state.player2Name,
                    count = state.player2Deck.size,
                    active = state.currentTurn == TurnOwner.PLAYER_2,
                    accent = RedBallCrimson
                )
            }

            // Card Owner Indicator + Toggle during Reveal (One Card at a Time!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val cardOwnerLabel = when {
                    state.phase == RoundPhase.OPPONENT_THINKING -> "${state.player2Name.uppercase()}'S CARD (FACE DOWN)"
                    showingOpponent -> "${state.player2Name.uppercase()}'S CARD REVEALED"
                    else -> "${if (isPassAndPlayP2Turn) state.player2Name else state.player1Name}'S 3D CARD"
                }
                Text(
                    text = cardOwnerLabel,
                    color = if (showingOpponent) RedBallCrimson else WhiteBallCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )

                if (state.phase == RoundPhase.REVEALED) {
                    OutlinedButton(
                        onClick = { showOpponentInReveal = !showOpponentInReveal },
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Default.Flip, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (showOpponentInReveal) "VIEW YOUR CARD" else "VIEW OPPONENT",
                            color = GoldAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Single Full-Size 3D Animated Card Stage (Zero Clipping!)
            if (displayedCard != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = Pair(displayedCard.id, showingOpponent),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "singleCardStage"
                    ) { _ ->
                        TrumpCard3D(
                            cricketer = displayedCard,
                            portraitBitmap = getPortrait(displayedCard.portrait),
                            format = state.format,
                            faceUp = displayedFaceUp,
                            isInteractive = bottomInteractive,
                            selectedStat = state.selectedStat,
                            highlightState = if (showingOpponent) rivalHighlight else myHighlight,
                            onStatSelected = onStatChosen,
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 350.dp)
                        )
                    }
                }
            }

            // Side-by-Side Comparison Strip during Reveal
            if (state.phase == RoundPhase.REVEALED && state.selectedStat != null && myCard != null && rivalCard != null) {
                val stat = state.selectedStat
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0E261C),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(myCard.name, color = WhiteBallCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${stat.shortLabel}: ${myCard.formattedStat(state.format, stat)}",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Text("VS", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text(rivalCard.name, color = RedBallCrimson, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${stat.shortLabel}: ${rivalCard.formattedStat(state.format, stat)}",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Bottom Result & Next Round Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.roundMessage,
                        color = TextPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.phase == RoundPhase.REVEALED) {
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onNextRound,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = Color(0xFF1A1200)
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("NEXT CARD", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Pass & Play Privacy Overlay
        if (state.phase == RoundPhase.PASS_DEVICE_SHIELD) {
            val nextPlayerName = if (state.currentTurn == TurnOwner.PLAYER_1) state.player1Name else state.player2Name
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF507120E)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardSurface,
                    border = BorderStroke(2.dp, GoldAccent),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "PASS DEVICE",
                            color = GoldAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "Hand the phone to $nextPlayerName",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onRevealPassAndPlay,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF1A1200))
                        ) {
                            Text("REVEAL MY 3D CARD", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // Match Over Overlay
        if (state.phase == RoundPhase.MATCH_OVER) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xDC050D09)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(2.dp, GoldAccent),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = "Trophy",
                            tint = GoldAccent,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "MATCH COMPLETE",
                            color = GoldAccent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp
                        )
                        Text(
                            text = state.roundMessage,
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onExitMatch,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF1A1200)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("BACK TO STADIUM LOBBY", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorePill(
    name: String,
    count: Int,
    active: Boolean,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) accent.copy(alpha = 0.22f) else CardSurface,
        border = BorderStroke(1.5.dp, if (active) accent else Color.White.copy(alpha = 0.1f))
    ) {
        Text(
            text = "$name: $count",
            color = if (active) accent else TextPrimary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
