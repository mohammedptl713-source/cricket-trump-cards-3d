package com.crickettrump.cards3d.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val StadiumMidnight = Color(0xFF07120E)
val StadiumTurf = Color(0xFF0E241B)
val CardSurface = Color(0xFF132E23)
val GoldAccent = Color(0xFFF4C430)
val GoldDeep = Color(0xFFB8860B)
val WhiteBallCyan = Color(0xFF38BDF8)
val RedBallCrimson = Color(0xFFE11D48)
val WinEmerald = Color(0xFF10B981)
val LossRose = Color(0xFFF43F5E)
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)

private val DarkScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = Color(0xFF1A1200),
    secondary = WhiteBallCyan,
    onSecondary = Color(0xFF001E2B),
    tertiary = RedBallCrimson,
    background = StadiumMidnight,
    onBackground = TextPrimary,
    surface = StadiumTurf,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextMuted
)

@Composable
fun CricketTrumpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
