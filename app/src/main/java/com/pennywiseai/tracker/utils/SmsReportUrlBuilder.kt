package com.pennywiseai.tracker.utils

import android.content.Context
import com.pennywiseai.tracker.core.Constants
import java.net.URLEncoder

/**
 * Folio: a "report this SMS" link opens a new issue on Folio's GitHub repo with the
 * message pre-filled, instead of upstream PennyWise's web parser. Nothing is sent by the
 * app itself: the user reviews and masks the text in the browser before submitting.
 * (Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.)
 */
object SmsReportUrlBuilder {
    // [context] is kept so callers don't change; the issue needs nothing from the device.
    @Suppress("UNUSED_PARAMETER")
    fun buildUrl(context: Context, smsBody: String?, smsSender: String?): String = issueUrl(smsBody, smsSender)

    internal fun issueUrl(smsBody: String?, smsSender: String?): String {
        val sender = smsSender?.takeIf { it.isNotBlank() } ?: "unknown"
        val title = "SMS not recognised: $sender"
        val body = buildString {
            appendLine("**Before you submit:** replace account numbers, card digits, balances and names")
            appendLine("with X or fake values (keep the amount and the wording). This issue is public.")
            appendLine()
            appendLine("**Sender:** $sender")
            appendLine()
            appendLine("**Message:**")
            appendLine("```")
            appendLine(smsBody.orEmpty().trim())
            appendLine("```")
        }
        return "${Constants.Links.FOLIO_GITHUB_URL}/issues/new?title=${encode(title)}&body=${encode(body)}"
    }

    // URLEncoder writes form encoding: a space becomes "+", which GitHub shows as a plus.
    private fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
}
