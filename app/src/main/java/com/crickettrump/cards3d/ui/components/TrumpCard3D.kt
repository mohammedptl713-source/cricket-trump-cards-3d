package com.crickettrump.cards3d.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crickettrump.cards3d.model.CricketFormat
import com.crickettrump.cards3d.model.Cricketer
import com.crickettrump.cards3d.model.StatType
import com.crickettrump.cards3d.ui.theme.*

enum class CardHighlightState {
    NONE, WINNER, LOSER, TIE
}

@Composable
fun TrumpCard3D(
    cricketer: Cricketer,
    portraitBitmap: Bitmap?,
    format: CricketFormat,
    faceUp: Boolean,
    isInteractive: Boolean,
    selectedStat: StatType?,
    highlightState: CardHighlightState = CardHighlightState.NONE,
    onStatSelected: ((StatType) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density

    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    val animTiltX by animateFloatAsState(
        targetValue = tiltX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tiltX"
    )
    val animTiltY by animateFloatAsState(
        targetValue = tiltY,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tiltY"
    )
    val flipRotation by animateFloatAsState(
        targetValue = if (faceUp) 0f else 180f,
        animationSpec = tween(durationMillis = 520),
        label = "flip"
    )

    val borderColor by animateColorAsState(
        targetValue = when (highlightState) {
            CardHighlightState.WINNER -> WinEmerald
            CardHighlightState.LOSER -> LossRose
            CardHighlightState.TIE -> GoldAccent
            CardHighlightState.NONE -> if (format == CricketFormat.WHITE_BALL) WhiteBallCyan.copy(alpha = 0.75f) else RedBallCrimson.copy(alpha = 0.85f)
        },
        label = "borderColor"
    )

    val isFrontVisible = flipRotation <= 90f

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        tiltX = 0f
                        tiltY = 0f
                    },
                    onDragCancel = {
                        tiltX = 0f
                        tiltY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        tiltY = (tiltY + dragAmount.x * 0.14f).coerceIn(-16f, 16f)
                        tiltX = (tiltX - dragAmount.y * 0.14f).coerceIn(-14f, 14f)
                    }
                )
            }
            .graphicsLayer {
                cameraDistance = 14f * density
                rotationX = animTiltX
                rotationY = flipRotation + animTiltY
            }
    ) {
        if (isFrontVisible) {
            CardFront(
                cricketer = cricketer,
                portraitBitmap = portraitBitmap,
                format = format,
                isInteractive = isInteractive,
                selectedStat = selectedStat,
                borderColor = borderColor,
                tiltX = animTiltX,
                tiltY = animTiltY,
                onStatSelected = onStatSelected
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                CardBack(format = format)
            }
        }
    }
}

@Composable
private fun CardFront(
    cricketer: Cricketer,
    portraitBitmap: Bitmap?,
    format: CricketFormat,
    isInteractive: Boolean,
    selectedStat: StatType?,
    borderColor: Color,
    tiltX: Float,
    tiltY: Float,
    onStatSelected: ((StatType) -> Unit)?
) {
    val formatAccent = if (format == CricketFormat.WHITE_BALL) WhiteBallCyan else RedBallCrimson
    val formatBadgeText = if (format == CricketFormat.WHITE_BALL) "WHITE BALL • ODI+T20I" else "RED BALL • TEST"

    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.03f),
            GoldAccent.copy(alpha = 0.11f),
            formatAccent.copy(alpha = 0.08f),
            Color.White.copy(alpha = 0.02f)
        ),
        start = Offset(120f + tiltY * 18f, 0f),
        end = Offset(420f + tiltY * 18f, 600f + tiltX * 18f)
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = 18.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF173A2B),
                            Color(0xFF0C2017),
                            Color(0xFF08140F)
                        )
                    )
                )
                .background(sheenBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = formatAccent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, formatAccent.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = formatBadgeText,
                            color = formatAccent,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${cricketer.countryFlag()} ${cricketer.countryCode}",
                        color = GoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Portrait + Player Identity Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, GoldAccent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A1912))
                ) {
                    if (portraitBitmap != null) {
                        Image(
                            bitmap = portraitBitmap.asImageBitmap(),
                            contentDescription = "${cricketer.name} cricket portrait",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cricketer.name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
                                color = GoldAccent,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Bottom gradient overlay for crisp name legibility
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Column {
                            Text(
                                text = cricketer.name,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${cricketer.role} • ${cricketer.era}",
                                color = GoldAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 10 Career Stats Grid (2 columns x 5 rows)
                val statRows = StatType.entries.chunked(2)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    statRows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach { stat ->
                                val isSelected = selectedStat == stat
                                val rowBg = when {
                                    isSelected -> GoldAccent.copy(alpha = 0.25f)
                                    isInteractive -> Color.White.copy(alpha = 0.06f)
                                    else -> Color.White.copy(alpha = 0.04f)
                                }
                                val rowBorder = when {
                                    isSelected -> GoldAccent
                                    isInteractive -> GoldAccent.copy(alpha = 0.28f)
                                    else -> Color.White.copy(alpha = 0.08f)
                                }

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(rowBg)
                                        .border(1.dp, rowBorder, RoundedCornerShape(8.dp))
                                        .then(
                                            if (isInteractive && onStatSelected != null) {
                                                Modifier.clickable { onStatSelected(stat) }
                                            } else Modifier
                                        )
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stat.shortLabel,
                                        color = if (isSelected) GoldAccent else TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = cricketer.formattedStat(format, stat),
                                        color = if (isSelected) GoldAccent else TextPrimary,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardBack(format: CricketFormat) {
    val accent = if (format == CricketFormat.WHITE_BALL) WhiteBallCyan else RedBallCrimson
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0A1D15),
        border = BorderStroke(2.dp, GoldAccent.copy(alpha = 0.8f)),
        shadowElevation = 18.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            accent.copy(alpha = 0.22f),
                            Color(0xFF0A1E15),
                            Color(0xFF050D09)
                        )
                    )
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.dp, GoldAccent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f))
                            .border(2.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "\uD83C\uDFCF",
                            fontSize = 28.sp
                        )
                    }
                    Text(
                        text = "CRICKET TRUMP",
                        color = GoldAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = if (format == CricketFormat.WHITE_BALL) "WHITE BALL EDITION" else "RED BALL TEST EDITION",
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
