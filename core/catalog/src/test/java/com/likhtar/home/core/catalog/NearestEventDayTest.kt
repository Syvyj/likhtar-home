package com.likhtar.home.core.catalog

import org.junit.Assert.assertEquals
import org.junit.Test

class NearestEventDayTest {
    private val week = listOf("2026-11-30", "2026-12-01", "2026-12-02", "2026-12-03", "2026-12-04", "2026-12-05", "2026-12-06")

    @Test fun todayWithEvents() = assertEquals("2026-12-01", nearestEventDay("2026-12-01", week, setOf("2026-12-01", "2026-12-02")))

    @Test fun nearestAheadWins() = assertEquals("2026-12-03", nearestEventDay("2026-12-02", week, setOf("2026-11-30", "2026-12-03")))

    @Test fun tieGoesForward() = assertEquals("2026-12-03", nearestEventDay("2026-12-02", week, setOf("2026-12-01", "2026-12-03")))

    @Test fun onlyPast() = assertEquals("2026-11-30", nearestEventDay("2026-12-04", week, setOf("2026-11-30")))

    @Test fun otherMonthFirstWithEvents() = assertEquals("2026-12-03", nearestEventDay("2026-11-20", week, setOf("2026-12-03", "2026-12-05")))

    @Test fun monthDaysOfDecember() = assertEquals(31, monthDays("2026-12").size)

    @Test fun emptyWeekIsToday() = assertEquals("2026-12-02", nearestEventDay("2026-12-02", week, emptySet()))
}
