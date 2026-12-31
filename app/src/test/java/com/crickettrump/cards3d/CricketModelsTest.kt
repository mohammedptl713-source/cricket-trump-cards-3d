package com.crickettrump.cards3d

import com.crickettrump.cards3d.model.CricketFormat
import com.crickettrump.cards3d.model.Cricketer
import com.crickettrump.cards3d.model.FormatStats
import com.crickettrump.cards3d.model.StatType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CricketModelsTest {
    private val sachin = Cricketer(
        id = "sachin_tendulkar",
        name = "Sachin Tendulkar",
        country = "India",
        countryCode = "IND",
        era = "1989–2013",
        role = "Batter",
        age = 53,
        portrait = "sachin_tendulkar.jpg",
        whiteBall = FormatStats(464, 18436, 49, 96, 155, 141, 86.24, 44.75, 44.36),
        redBall = FormatStats(200, 15921, 51, 68, 46, 115, 54.04, 53.78, 54.17)
    )

    private val ponting = Cricketer(
        id = "ricky_ponting",
        name = "Ricky Ponting",
        country = "Australia",
        countryCode = "AUS",
        era = "1995–2012",
        role = "Batter",
        age = 52,
        portrait = "ricky_ponting.jpg",
        whiteBall = FormatStats(392, 14105, 30, 84, 3, 168, 81.90, 41.95, 34.66),
        redBall = FormatStats(168, 13378, 41, 62, 5, 196, 58.72, 51.85, 55.20)
    )

    @Test
    fun whiteBallAndRedBallStatsAreSeparate() {
        assertEquals(49.0, sachin.statValue(CricketFormat.WHITE_BALL, StatType.HUNDREDS), 0.001)
        assertEquals(51.0, sachin.statValue(CricketFormat.RED_BALL, StatType.HUNDREDS), 0.001)
        assertEquals(18436.0, sachin.statValue(CricketFormat.WHITE_BALL, StatType.RUNS), 0.001)
        assertEquals(15921.0, sachin.statValue(CricketFormat.RED_BALL, StatType.RUNS), 0.001)
    }

    @Test
    fun highestStatComparisonWorksCorrectly() {
        val sachinHundreds = sachin.statValue(CricketFormat.WHITE_BALL, StatType.HUNDREDS)
        val pontingHundreds = ponting.statValue(CricketFormat.WHITE_BALL, StatType.HUNDREDS)
        assertTrue(sachinHundreds > pontingHundreds)

        val sachinCatches = sachin.statValue(CricketFormat.RED_BALL, StatType.CATCHES)
        val pontingCatches = ponting.statValue(CricketFormat.RED_BALL, StatType.CATCHES)
        assertTrue(pontingCatches > sachinCatches)
    }
}
