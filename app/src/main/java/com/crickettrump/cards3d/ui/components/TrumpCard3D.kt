package com.crickettrump.cards3d.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class CardHighlightState {
    NONE, WINNER, LOSER, TIE
}

private data class TeamPalette(
    val primary: Color,
    val secondary: Color,
    val accent: Color
)

private fun teamPaletteFor(code: String): TeamPalette = when (code) {
    "IND" -> TeamPalette(Color(0xFF0E4DA4), Color(0xFFFF9933), Color(0xFF138808))
    "AUS" -> TeamPalette(Color(0xFF002B5C), Color(0xFFFFCD00), Color(0xFF00843D))
    "PAK" -> TeamPalette(Color(0xFF01411C), Color(0xFF15803D), Color(0xFFF8FAFC))
    "ENG" -> TeamPalette(Color(0xFF012169), Color(0xFFC8102E), Color(0xFFF8FAFC))
    "WI" -> TeamPalette(Color(0xFF6B1026), Color(0xFFF4C430), Color(0xFF991B1B))
    "SA" -> TeamPalette(Color(0xFF006A4E), Color(0xFFFFB612), Color(0xFF001489))
    "SL" -> TeamPalette(Color(0xFF0B2D71), Color(0xFFFFBE29), Color(0xFF8D153A))
    "NZ" -> TeamPalette(Color(0xFF111827), Color(0xFF374151), Color(0xFFE5E7EB))
    "BAN" -> TeamPalette(Color(0xFF006A4E), Color(0xFFF42A41), Color(0xFFFDE047))
    "AFG" -> TeamPalette(Color(0xFF0055A4), Color(0xFFD32011), Color(0xFF007A36))
    else -> TeamPalette(Color(0xFF1E3A8A), Color(0xFFF4C430), Color(0xFF10B981))
}

private fun cardRankAndSuit(cricketer: Cricketer, format: CricketFormat): Pair<String, String> {
    val s = cricketer.statsFor(format)
    val score = s.runs + s.wickets * 28 + s.hundreds * 120
    val rank = when {
        score >= 16000 -> "A"
        score >= 12000 -> "K"
        score >= 9000 -> "Q"
        score >= 6500 -> "J"
        score >= 4500 -> "10"
        score >= 3000 -> "9"
        else -> "8"
    }
    val suits = listOf("\u2660", "\u2665", "\u2666", "\u2663")
    val suit = suits[abs(cricketer.id.hashCode()) % suits.size]
    return rank to suit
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
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "flip"
    )

    val outerBorderColor by animateColorAsState(
        targetValue = when (highlightState) {
            CardHighlightState.WINNER -> WinEmerald
            CardHighlightState.LOSER -> LossRose
            CardHighlightState.TIE -> GoldAccent
            CardHighlightState.NONE -> Color(0xFFF6F1E0)
        },
        label = "outerBorder"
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
            ClassicTrumpCardFront(
                cricketer = cricketer,
                portraitBitmap = portraitBitmap,
                format = format,
                isInteractive = isInteractive,
                selectedStat = selectedStat,
                outerBorderColor = outerBorderColor,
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
private fun ClassicTrumpCardFront(
    cricketer: Cricketer,
    portraitBitmap: Bitmap?,
    format: CricketFormat,
    isInteractive: Boolean,
    selectedStat: StatType?,
    outerBorderColor: Color,
    tiltX: Float,
    tiltY: Float,
    onStatSelected: ((StatType) -> Unit)?
) {
    val palette = remember(cricketer.countryCode) { teamPaletteFor(cricketer.countryCode) }
    val (rank, suit) = remember(cricketer.id, format) { cardRankAndSuit(cricketer, format) }
    val isRedSuit = suit == "\u2665" || suit == "\u2666"
    val formatAccent = if (format == CricketFormat.WHITE_BALL) WhiteBallCyan else RedBallCrimson
    val formatBadgeText = if (format == CricketFormat.WHITE_BALL) "WHITE BALL • ODI+T20I" else "RED BALL • TEST"

    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            Color.White.copy(alpha = 0.16f),
            GoldAccent.copy(alpha = 0.12f),
            Color.Transparent
        ),
        start = Offset(80f + tiltY * 24f, 0f),
        end = Offset(460f + tiltY * 24f, 680f + tiltX * 24f)
    )

    // Outer Ivory Playing-Card Frame
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFF6F1E0),
        border = BorderStroke(3.dp, outerBorderColor),
        shadowElevation = 22.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.5.dp, Color(0xFFC9A227), RoundedCornerShape(16.dp))
                .background(Color(0xFF0E1B2A))
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Upper Stage: National Flag Backdrop + Cricket Action Photo + Rank/Suit + Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // 1. Dynamic National Flag / Team Rays Backdrop
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(palette.primary, palette.secondary.copy(alpha = 0.85f), palette.primary),
                                start = Offset(0f, 0f),
                                end = Offset(w, h)
                            )
                        )
                        // Diagonal sash
                        val sash = Path().apply {
                            moveTo(0f, h * 0.65f)
                            lineTo(w, h * 0.25f)
                            lineTo(w, h * 0.45f)
                            lineTo(0f, h * 0.85f)
                            close()
                        }
                        drawPath(sash, color = palette.accent.copy(alpha = 0.28f))

                        // Subtle Chakra / Sunburst rays in top-right
                        val cx = w * 0.72f
                        val cy = h * 0.34f
                        val radius = w * 0.32f
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3f)
                        )
                        for (i in 0 until 16) {
                            val angle = (i * 22.5) * Math.PI / 180.0
                            drawLine(
                                color = Color.White.copy(alpha = 0.18f),
                                start = Offset(cx, cy),
                                end = Offset(
                                    cx + (radius * cos(angle)).toFloat(),
                                    cy + (radius * sin(angle)).toFloat()
                                ),
                                strokeWidth = 2f
                            )
                        }
                    }

                    // 2. Famous Cricket Action Photo
                    if (portraitBitmap != null) {
                        Image(
                            bitmap = portraitBitmap.asImageBitmap(),
                            contentDescription = "${cricketer.name} cricket action photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 18.dp)
                        )
                    }

                    // Subtle bottom gradient for nameplate contrast
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                                )
                            )
                    )

                    // 3. Top-Left Classic Playing-Card Rank & Suit Pip
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFDFBF3),
                        border = BorderStroke(1.2.dp, Color(0xFFB8860B)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = rank,
                                color = if (isRedSuit) Color(0xFFC62828) else Color(0xFF111827),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 16.sp
                            )
                            Text(
                                text = suit,
                                color = if (isRedSuit) Color(0xFFC62828) else Color(0xFF111827),
                                fontSize = 13.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    // 4. Top-Right Format Pill (White Ball vs Red Ball)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xDD0A141E),
                        border = BorderStroke(1.2.dp, formatAccent),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = formatBadgeText,
                            color = formatAccent,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    // 5. Classic Nameplate Banner + Circular Inset Portrait
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        // Team-colored Name Ribbon
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 26.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.primary, palette.primary.copy(alpha = 0.92f))
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    color = GoldAccent.copy(alpha = 0.75f)
                                )
                                .padding(start = 10.dp, end = 42.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = cricketer.name.uppercase(),
                                    color = Color.White,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${cricketer.countryFlag()} ${cricketer.country.uppercase()} • ${cricketer.era}",
                                    color = Color(0xFFFDE047),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Circular Headshot Inset overlapping right side of banner (iconic Trump Card signature!)
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = (-6).dp, y = (-2).dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                                .border(2.2.dp, Color(0xFFF6F1E0), CircleShape)
                                .padding(2.dp)
                                .clip(CircleShape)
                        ) {
                            if (portraitBitmap != null) {
                                Image(
                                    bitmap = portraitBitmap.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // Bottom Stage: Classic Golden Championship Stats Table (3x3 interactive grid)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFF6DB7A),
                                    Color(0xFFE5B842),
                                    Color(0xFFC99220)
                                )
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    val statRows = StatType.entries.chunked(3)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        statRows.forEach { triple ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                triple.forEach { stat ->
                                    val isSelected = selectedStat == stat
                                    val cellBg = when {
                                        isSelected -> Color(0xFF0E291D)
                                        isInteractive -> Color(0xFFFFF8DC).copy(alpha = 0.65f)
                                        else -> Color(0xFFFFF8DC).copy(alpha = 0.42f)
                                    }
                                    val cellBorder = when {
                                        isSelected -> WinEmerald
                                        isInteractive -> Color(0xFF7A5600)
                                        else -> Color(0xFF9C7212).copy(alpha = 0.6f)
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(cellBg)
                                            .border(1.4.dp, cellBorder, RoundedCornerShape(8.dp))
                                            .then(
                                                if (isInteractive && onStatSelected != null) {
                                                    Modifier.clickable { onStatSelected(stat) }
                                                } else Modifier
                                            )
                                            .padding(horizontal = 4.dp, vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = stat.shortLabel,
                                            color = if (isSelected) GoldAccent else Color(0xFF4A3300),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = cricketer.formattedStat(format, stat),
                                            color = if (isSelected) Color.White else Color(0xFF1A1100),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic 3D Holographic Foil Sheen Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(sheenBrush)
            )
        }
    }
}

@Composable
private fun CardBack(format: CricketFormat) {
    val accent = if (format == CricketFormat.WHITE_BALL) WhiteBallCyan else RedBallCrimson
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFF6F1E0),
        border = BorderStroke(3.dp, Color(0xFFF6F1E0)),
        shadowElevation = 22.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.radialGradient(
                        listOf(
                            accent.copy(alpha = 0.28f),
                            Color(0xFF0A1E15),
                            Color(0xFF050D09)
                        )
                    )
                )
                .border(2.dp, GoldAccent, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f))
                        .border(2.5.dp, GoldAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "\uD83C\uDFCF",
                        fontSize = 36.sp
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
