package com.crickettrump.cards3d.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crickettrump.cards3d.model.AiDifficulty
import com.crickettrump.cards3d.model.CricketFormat
import com.crickettrump.cards3d.model.DeckSize
import com.crickettrump.cards3d.model.GameMode
import com.crickettrump.cards3d.ui.theme.*
import com.crickettrump.cards3d.viewmodel.GameUiState

@Composable
fun HomeScreen(
    state: GameUiState,
    onSelectFormat: (CricketFormat) -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (AiDifficulty) -> Unit,
    onSelectDeckSize: (DeckSize) -> Unit,
    onRoomCodeChange: (String) -> Unit,
    onStartLocalMatch: () -> Unit,
    onHostOnline: () -> Unit,
    onJoinOnline: () -> Unit,
    onOpenVault: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1F16), StadiumMidnight, Color(0xFF040A07))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "CRICKET TRUMP 3D",
                color = GoldAccent,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.4.sp
            )
            Text(
                text = "International Legends 1970 – 2026 • Highest Stat Wins",
                color = TextMuted,
                fontSize = 13.sp
            )
        }

        // Format Selection (White Ball vs Red Ball)
        SectionLabel("1. CHOOSE CRICKET FORMAT")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormatCard(
                title = "White Ball",
                subtitle = "ODI + T20I\nInt'l Stats",
                selected = state.format == CricketFormat.WHITE_BALL,
                accent = WhiteBallCyan,
                onClick = { onSelectFormat(CricketFormat.WHITE_BALL) },
                modifier = Modifier.weight(1f)
            )
            FormatCard(
                title = "Red Ball",
                subtitle = "Test Cricket\nInt'l Stats",
                selected = state.format == CricketFormat.RED_BALL,
                accent = RedBallCrimson,
                onClick = { onSelectFormat(CricketFormat.RED_BALL) },
                modifier = Modifier.weight(1f)
            )
        }

        // Game Mode Selection
        SectionLabel("2. SELECT GAME MODE")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GameMode.entries.forEach { mode ->
                val selected = state.mode == mode
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) GoldAccent.copy(alpha = 0.14f) else CardSurface,
                    border = BorderStroke(
                        1.5.dp,
                        if (selected) GoldAccent else Color.White.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectMode(mode) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.title,
                                color = if (selected) GoldAccent else TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = mode.subtitle,
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { onSelectMode(mode) },
                            colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                        )
                    }
                }
            }
        }

        // Deck Size
        SectionLabel("3. DECK SIZE (60 LEGENDS)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeckSize.entries.forEach { size ->
                val selected = state.deckSize == size
                FilterChip(
                    selected = selected,
                    onClick = { onSelectDeckSize(size) },
                    label = {
                        Text(
                            text = "${size.cardsPerPlayer}v${size.cardsPerPlayer}",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldAccent,
                        selectedLabelColor = Color(0xFF1A1200)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Conditional Difficulty or Online Room Controls
        if (state.mode == GameMode.VS_AI) {
            SectionLabel("4. AI DIFFICULTY")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiDifficulty.entries.forEach { diff ->
                    val selected = state.difficulty == diff
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectDifficulty(diff) },
                        label = { Text(diff.title, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WhiteBallCyan,
                            selectedLabelColor = Color(0xFF001E2B)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (state.mode == GameMode.ONLINE) {
            SectionLabel("4. ONLINE ROOM CODE")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, WhiteBallCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onHostOnline,
                        enabled = !state.isConnectingOnline,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF1A1200)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("CREATE ROOM & GET CODE", fontWeight = FontWeight.ExtraBold)
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.roomCode,
                            onValueChange = onRoomCodeChange,
                            label = { Text("Room Code") },
                            placeholder = { Text("e.g. CR4829") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onJoinOnline,
                            enabled = !state.isConnectingOnline,
                            colors = ButtonDefaults.buttonColors(containerColor = WhiteBallCyan, contentColor = Color(0xFF001E2B))
                        ) {
                            Text("JOIN", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    if (state.onlineStatus.isNotBlank()) {
                        Text(
                            text = state.onlineStatus,
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            Button(
                onClick = onStartLocalMatch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = Color(0xFF1A1200)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "START ${if (state.format == CricketFormat.WHITE_BALL) "WHITE BALL" else "RED BALL"} MATCH",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Card Vault Button
        OutlinedButton(
            onClick = onOpenVault,
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Style, contentDescription = null, tint = GoldAccent)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "EXPLORE 60 CRICKET CARDS IN 3D (1970–2026)",
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = GoldAccent,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.1.sp
    )
}

@Composable
private fun FormatCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else CardSurface,
        border = BorderStroke(2.dp, if (selected) accent else Color.White.copy(alpha = 0.08f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = if (selected) accent else TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 11.5.sp,
                lineHeight = 15.sp
            )
        }
    }
}
