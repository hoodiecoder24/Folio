package com.pennywiseai.tracker.presentation.home

import com.pennywiseai.tracker.ui.components.sprig.SprigMood
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalTime

class SprigMoodTest {
    private val noon = LocalTime.NOON
    private fun mood(spent: Int, perDay: Int?, at: LocalTime = noon) =
        sprigMoodFor(BigDecimal(spent), perDay?.let(::BigDecimal), at)

    @Test fun `nothing spent is calm`() = assertEquals(SprigMood.Calm, mood(0, 1000))
    @Test fun `under half is happy`() = assertEquals(SprigMood.Happy, mood(400, 1000))
    @Test fun `half to ninety percent is relaxed`() = assertEquals(SprigMood.Relaxed, mood(700, 1000))
    @Test fun `ninety to a hundred percent is nervous`() = assertEquals(SprigMood.Nervous, mood(950, 1000))
    @Test fun `exactly at the amount is still nervous, not sad`() = assertEquals(SprigMood.Nervous, mood(1000, 1000))
    @Test fun `over is sad`() = assertEquals(SprigMood.Sad, mood(1200, 1000))
    @Test fun `more than half over is very sad`() = assertEquals(SprigMood.VerySad, mood(1600, 1000))
    @Test fun `no daily amount but some spending is relaxed`() = assertEquals(SprigMood.Relaxed, mood(500, null))
    @Test fun `late at night under budget is sleepy`() = assertEquals(SprigMood.Sleepy, mood(400, 1000, LocalTime.of(22, 30)))
    @Test fun `late at night over budget stays sad`() = assertEquals(SprigMood.Sad, mood(1200, 1000, LocalTime.of(23, 0)))
}
