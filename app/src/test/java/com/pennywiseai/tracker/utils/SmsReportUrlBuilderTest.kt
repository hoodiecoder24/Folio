package com.pennywiseai.tracker.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class SmsReportUrlBuilderTest {

    private val url = SmsReportUrlBuilder.issueUrl("Rs 1,250.00 debited from A/C XX1234", "COMBANK")
    private val decoded = URLDecoder.decode(url, "UTF-8")

    @Test
    fun `opens a new issue on the Folio repo`() =
        assertTrue(url.startsWith("https://github.com/hoodiecoder24/Folio/issues/new?title="))

    @Test
    fun `never points at the upstream web parser`() = assertFalse("pennywise" in url.lowercase())

    @Test
    fun `carries the sender and the message`() {
        assertTrue("SMS not recognised: COMBANK" in decoded)
        assertTrue("Rs 1,250.00 debited from A/C XX1234" in decoded)
    }

    @Test
    fun `reminds the reporter to mask private details`() = assertTrue("replace account numbers" in decoded)

    @Test
    fun `spaces are encoded so GitHub doesn't show plus signs`() = assertFalse("+" in url.substringAfter("?"))
}
