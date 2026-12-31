package com.crickettrump.cards3d.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.crickettrump.cards3d.model.CricketFormat
import com.crickettrump.cards3d.model.Cricketer
import com.crickettrump.cards3d.ui.components.TrumpCard3D
import com.crickettrump.cards3d.ui.theme.*

@Composable
fun VaultScreen(
    cricketers: List<Cricketer>,
    format: CricketFormat,
    searchQuery: String,
    getPortrait: (String) -> Bitmap?,
    onFormatChange: (CricketFormat) -> Unit,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit
) {
    var inspectingPlayer by remember { mutableStateOf<Cricketer?>(null) }

    val filtered = remember(cricketers, searchQuery) {
        if (searchQuery.isBlank()) cricketers
        else cricketers.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.country.contains(searchQuery, ignoreCase = true) ||
                it.era.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A1F16), StadiumMidnight))
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(
                    text = "3D CARD VAULT (${filtered.size})",
                    color = GoldAccent,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = format == CricketFormat.WHITE_BALL,
                onClick = { onFormatChange(CricketFormat.WHITE_BALL) },
                label = { Text("White Ball (ODI+T20I)", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = WhiteBallCyan,
                    selectedLabelColor = Color(0xFF001E2B)
                ),
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = format == CricketFormat.RED_BALL,
                onClick = { onFormatChange(CricketFormat.RED_BALL) },
                label = { Text("Red Ball (Test)", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RedBallCrimson,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Search Sachin, Kohli, Viv, 1970s...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { player ->
                val bmp = getPortrait(player.portrait)
                val stats = player.statsFor(format)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { inspectingPlayer = player }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0A1912))
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = player.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Text(
                            text = player.name,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${player.countryFlag()} ${player.era}",
                            color = GoldAccent,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "Runs: ${stats.runs} • Wkts: ${stats.wickets}",
                            color = TextMuted,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }
        }
    }

    inspectingPlayer?.let { player ->
        Dialog(onDismissRequest = { inspectingPlayer = null }) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "DRAG TO TILT IN 3D",
                    color = GoldAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                TrumpCard3D(
                    cricketer = player,
                    portraitBitmap = getPortrait(player.portrait),
                    format = format,
                    faceUp = true,
                    isInteractive = false,
                    selectedStat = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(450.dp)
                )
                Button(
                    onClick = { inspectingPlayer = null },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF1A1200))
                ) {
                    Text("CLOSE", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
