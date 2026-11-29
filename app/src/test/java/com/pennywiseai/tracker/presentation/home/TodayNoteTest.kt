package com.pennywiseai.tracker.presentation.home

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class TodayNoteTest {

    private fun d(v: String) = BigDecimal(v)

    @Test
    fun `under the daily amount says how much is left`() =
        assertEquals(TodayNote.Left(d("1200")), todayNote(spent = d("800"), perDay = d("2000")))

    @Test
    fun `exactly at the daily amount is zero left, not over`() =
        assertEquals(TodayNote.Left(d("0")), todayNote(spent = d("2000"), perDay = d("2000")))

    @Test
    fun `over the daily amount says by how much`() =
        assertEquals(TodayNote.Over(d("500")), todayNote(spent = d("2500"), perDay = d("2000")))

    @Test
    fun `no daily amount and nothing spent`() = assertEquals(TodayNote.NothingYet, todayNote(d("0"), null))

    @Test
    fun `no daily amount but some spending shows only the figure`() =
        assertEquals(TodayNote.None, todayNote(d("150"), null))
}
