package com.crickettrump.cards3d.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

    var isDragging by remember { mutableStateOf(false) }
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "3dIdle")
    val idleYaw by infiniteTransition.animateFloat(
        initialValue = -3.8f,
        targetValue = 3.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idleYaw"
    )
    val idlePitch by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idlePitch"
    )

    val animTiltX by animateFloatAsState(
        targetValue = if (isDragging) tiltX else idlePitch,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tiltX"
    )
    val animTiltY by animateFloatAsState(
        targetValue = if (isDragging) tiltY else idleYaw,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tiltY"
    )
    val flipRotation by animateFloatAsState(
        targetValue = if (faceUp) 0f else 180f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "flip"
    )

    val borderColor by animateColorAsState(
        targetValue = when (highlightState) {
            CardHighlightState.WINNER -> WinEmerald
            CardHighlightState.LOSER -> LossRose
            CardHighlightState.TIE -> GoldAccent
            CardHighlightState.NONE -> if (format == CricketFormat.WHITE_BALL) WhiteBallCyan.copy(alpha = 0.8f) else RedBallCrimson.copy(alpha = 0.85f)
        },
        label = "borderColor"
    )

    val isFrontVisible = flipRotation <= 90f

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        tiltX = 0f
                        tiltY = 0f
                    },
                    onDragCancel = {
                        isDragging = false
                        tiltX = 0f
                        tiltY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        tiltY = (tiltY + dragAmount.x * 0.16f).coerceIn(-18f, 18f)
                        tiltX = (tiltX - dragAmount.y * 0.16f).coerceIn(-15f, 15f)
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
            GoldAccent.copy(alpha = 0.13f),
            formatAccent.copy(alpha = 0.09f),
            Color.White.copy(alpha = 0.02f)
        ),
        start = Offset(100f + tiltY * 22f, 0f),
        end = Offset(440f + tiltY * 22f, 640f + tiltX * 22f)
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardSurface,
        border = BorderStroke(2.2.dp, borderColor),
        shadowElevation = 20.dp,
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
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${cricketer.countryFlag()} ${cricketer.countryCode}",
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Flexible Portrait + Player Identity Banner (never clips stats!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, GoldAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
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
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column {
                            Text(
                                text = cricketer.name,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${cricketer.role} • ${cricketer.era}",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 9 Career Stats in a clean 3x3 Grid (Mat, Runs, 100s, 50s, Wkts, Catches, S/R, Bat Avg, Bowl Avg)
                val statRows = StatType.entries.chunked(3)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    statRows.forEach { triple ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            triple.forEach { stat ->
                                val isSelected = selectedStat == stat
                                val cellBg = when {
                                    isSelected -> GoldAccent.copy(alpha = 0.28f)
                                    isInteractive -> Color.White.copy(alpha = 0.08f)
                                    else -> Color.White.copy(alpha = 0.04f)
                                }
                                val cellBorder = when {
                                    isSelected -> GoldAccent
                                    isInteractive -> GoldAccent.copy(alpha = 0.35f)
                                    else -> Color.White.copy(alpha = 0.09f)
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellBg)
                                        .border(1.2.dp, cellBorder, RoundedCornerShape(10.dp))
                                        .then(
                                            if (isInteractive && onStatSelected != null) {
                                                Modifier.clickable { onStatSelected(stat) }
                                            } else Modifier
                                        )
                                        .padding(horizontal = 6.dp, vertical = 7.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = stat.shortLabel,
                                        color = if (isSelected) GoldAccent else TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = cricketer.formattedStat(format, stat),
                                        color = if (isSelected) GoldAccent else TextPrimary,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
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
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0A1D15),
        border = BorderStroke(2.2.dp, GoldAccent.copy(alpha = 0.85f)),
        shadowElevation = 20.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            accent.copy(alpha = 0.25f),
                            Color(0xFF0A1E15),
                            Color(0xFF050D09)
                        )
                    )
                )
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.2.dp, GoldAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f))
                            .border(2.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "\uD83C\uDFCF",
                            fontSize = 34.sp
                        )
                    }
                    Text(
                        text = "CRICKET TRUMP 3D",
                        color = GoldAccent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = if (format == CricketFormat.WHITE_BALL) "WHITE BALL EDITION" else "RED BALL TEST EDITION",
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    )
                }
            }
        }
    }
}
