package com.pennywiseai.tracker.data.preferences

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class UnderStreakTest {
    private val today = LocalDate.of(2026, 12, 1)

    @Test
    fun `first under day starts at one`() = assertEquals(1, FolioSettings.nextUnderStreak(null, 0, today))

    @Test
    fun `the next day adds one`() = assertEquals(3, FolioSettings.nextUnderStreak(today.minusDays(1), 2, today))

    @Test
    fun `the same day twice changes nothing`() = assertEquals(2, FolioSettings.nextUnderStreak(today, 2, today))

    @Test
    fun `a missed day restarts at one`() = assertEquals(1, FolioSettings.nextUnderStreak(today.minusDays(2), 5, today))
}
