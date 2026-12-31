package com.crickettrump.cards3d.model

import kotlinx.serialization.Serializable
import java.util.Locale

enum class CricketFormat(val title: String, val subtitle: String) {
    WHITE_BALL("White Ball Cricket", "International ODI + T20I"),
    RED_BALL("Red Ball Cricket", "International Test Matches")
}

enum class GameMode(val title: String, val subtitle: String) {
    VS_AI("Play vs AI", "Challenge Rookie, Pro, or Legend CPU"),
    PASS_AND_PLAY("Pass & Play", "2 Players on this device"),
    ONLINE("Online Duel", "Play with a friend via Room Code")
}

enum class AiDifficulty(val title: String) {
    ROOKIE("Rookie"),
    PRO("Pro"),
    LEGEND("Legend")
}

enum class DeckSize(val cardsPerPlayer: Int, val label: String) {
    QUICK_10(10, "Quick (10 Cards)"),
    CLASSIC_16(16, "Classic (16 Cards)"),
    FULL_24(24, "Full Legend (24 Cards)")
}

enum class StatType(
    val label: String,
    val shortLabel: String,
    val isInteger: Boolean = true
) {
    MATCHES("Matches", "MAT", true),
    RUNS("Runs", "RUNS", true),
    HUNDREDS("100s", "100s", true),
    FIFTIES("50s", "50s", true),
    WICKETS("Wickets", "WKTS", true),
    CATCHES("Catches", "CAT", true),
    AGE("Age", "AGE", true),
    STRIKE_RATE("Strike Rate", "S/R", false),
    BATTING_AVG("Batting Avg", "BAT AVG", false),
    BOWLING_AVG("Bowling Avg", "BOWL AVG", false)
}

@Serializable
data class FormatStats(
    val matches: Int,
    val runs: Int,
    val hundreds: Int,
    val fifties: Int,
    val wickets: Int,
    val catches: Int,
    val strikeRate: Double,
    val battingAvg: Double,
    val bowlingAvg: Double
)

@Serializable
data class Cricketer(
    val id: String,
    val name: String,
    val country: String,
    val countryCode: String,
    val era: String,
    val role: String,
    val age: Int,
    val portrait: String,
    val whiteBall: FormatStats,
    val redBall: FormatStats
) {
    fun statsFor(format: CricketFormat): FormatStats = when (format) {
        CricketFormat.WHITE_BALL -> whiteBall
        CricketFormat.RED_BALL -> redBall
    }

    fun statValue(format: CricketFormat, stat: StatType): Double {
        val s = statsFor(format)
        return when (stat) {
            StatType.MATCHES -> s.matches.toDouble()
            StatType.RUNS -> s.runs.toDouble()
            StatType.HUNDREDS -> s.hundreds.toDouble()
            StatType.FIFTIES -> s.fifties.toDouble()
            StatType.WICKETS -> s.wickets.toDouble()
            StatType.CATCHES -> s.catches.toDouble()
            StatType.AGE -> age.toDouble()
            StatType.STRIKE_RATE -> s.strikeRate
            StatType.BATTING_AVG -> s.battingAvg
            StatType.BOWLING_AVG -> s.bowlingAvg
        }
    }

    fun formattedStat(format: CricketFormat, stat: StatType): String {
        val value = statValue(format, stat)
        return if (stat.isInteger) {
            String.format(Locale.US, "%,d", value.toInt())
        } else {
            if (stat == StatType.BOWLING_AVG && value <= 0.0) "0.00"
            else String.format(Locale.US, "%.2f", value)
        }
    }

    fun countryFlag(): String = when (countryCode) {
        "IND" -> "\uD83C\uDDEE\uD83C\uDDF3"
        "AUS" -> "\uD83C\uDDE6\uD83C\uDDFA"
        "ENG" -> "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67\uDB40\uDC7F"
        "PAK" -> "\uD83C\uDDF5\uD83C\uDDF0"
        "SA" -> "\uD83C\uDDFF\uD83C\uDDE6"
        "NZ" -> "\uD83C\uDDF3\uD83C\uDDFF"
        "SL" -> "\uD83C\uDDF1\uD83C\uDDF0"
        "WI" -> "\uD83C\uDFCF"
        "BAN" -> "\uD83C\uDDE7\uD83C\uDDE9"
        "AFG" -> "\uD83C\uDDE6\uD83C\uDDEB"
        else -> "\uD83C\uDFCF"
    }
}
