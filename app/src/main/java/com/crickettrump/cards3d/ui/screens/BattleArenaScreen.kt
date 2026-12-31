package com.crickettrump.cards3d.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

    val bottomCard = if (isPassAndPlayP2Turn) state.player2Deck.firstOrNull() else state.player1Deck.firstOrNull()
    val topCard = if (isPassAndPlayP2Turn) state.player1Deck.firstOrNull() else state.player2Deck.firstOrNull()

    val bottomHighlight = when (state.roundOutcome) {
        RoundOutcome.PLAYER_1_WIN -> if (isPassAndPlayP2Turn) CardHighlightState.LOSER else CardHighlightState.WINNER
        RoundOutcome.PLAYER_2_WIN -> if (isPassAndPlayP2Turn) CardHighlightState.WINNER else CardHighlightState.LOSER
        RoundOutcome.TIE -> CardHighlightState.TIE
        null -> CardHighlightState.NONE
    }
    val topHighlight = when (state.roundOutcome) {
        RoundOutcome.PLAYER_1_WIN -> if (isPassAndPlayP2Turn) CardHighlightState.WINNER else CardHighlightState.LOSER
        RoundOutcome.PLAYER_2_WIN -> if (isPassAndPlayP2Turn) CardHighlightState.LOSER else CardHighlightState.WINNER
        RoundOutcome.TIE -> CardHighlightState.TIE
        null -> CardHighlightState.NONE
    }

    val topFaceUp = state.phase == RoundPhase.REVEALED
    val bottomInteractive = state.phase == RoundPhase.CHOOSE_STAT &&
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
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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

            // Opponent 3D Card (Top)
            if (topCard != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.42f),
                    contentAlignment = Alignment.Center
                ) {
                    TrumpCard3D(
                        cricketer = topCard,
                        portraitBitmap = getPortrait(topCard.portrait),
                        format = state.format,
                        faceUp = topFaceUp,
                        isInteractive = false,
                        selectedStat = state.selectedStat,
                        highlightState = topHighlight,
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 285.dp)
                    )
                }
            }

            // Center Status & Next Round Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.roundMessage,
                        color = TextPrimary,
                        fontSize = 12.sp,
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
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("NEXT", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Active Player 3D Card (Bottom)
            if (bottomCard != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.54f),
                    contentAlignment = Alignment.Center
                ) {
                    TrumpCard3D(
                        cricketer = bottomCard,
                        portraitBitmap = getPortrait(bottomCard.portrait),
                        format = state.format,
                        faceUp = true,
                        isInteractive = bottomInteractive,
                        selectedStat = state.selectedStat,
                        highlightState = bottomHighlight,
                        onStatSelected = onStatChosen,
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 320.dp)
                    )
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
