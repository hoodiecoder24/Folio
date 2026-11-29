// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.presentation.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.pennywiseai.tracker.R
import com.pennywiseai.tracker.ui.components.AnimatedMoney
import com.pennywiseai.tracker.ui.theme.Spacing
import com.pennywiseai.tracker.ui.theme.overBudget
import com.pennywiseai.tracker.ui.theme.success
import com.pennywiseai.tracker.utils.CurrencyFormatter
import java.math.BigDecimal

/**
 * What Today says under the big figure, worded kindly: how much is left for today, or how
 * far over, against the daily safe-to-spend. Null [perDay] means there is no daily figure.
 */
internal sealed interface TodayNote {
    data class Left(val amount: BigDecimal) : TodayNote
    data class Over(val amount: BigDecimal) : TodayNote
    data object NothingYet : TodayNote
    data object None : TodayNote
}

internal fun todayNote(spent: BigDecimal, perDay: BigDecimal?): TodayNote = when {
    perDay != null && spent <= perDay -> TodayNote.Left(perDay - spent)
    perDay != null -> TodayNote.Over(spent - perDay)
    spent.signum() == 0 -> TodayNote.NothingYet
    else -> TodayNote.None
}

/** From this hour on, still being under today's amount counts as finishing the day under. */
internal const val UNDER_TODAY_CHEER_HOUR = 20

/** Home's first block: today's spending, counting up as Home opens, and a friendly note. */
@Composable
internal fun TodayHeader(
    spent: BigDecimal,
    perDay: BigDecimal?,
    currency: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.folio_home_spent_today),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AnimatedMoney(
            amount = spent,
            currency = currency,
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        val note = todayNote(spent, perDay)
        val (text, color) = when (note) {
            is TodayNote.Left -> stringResource(
                if (spent.signum() == 0) R.string.folio_home_today_all_left else R.string.folio_home_today_left,
                CurrencyFormatter.formatCurrency(note.amount, currency),
            ) to MaterialTheme.colorScheme.success
            is TodayNote.Over -> stringResource(
                R.string.folio_home_today_over,
                CurrencyFormatter.formatCurrency(note.amount, currency),
            ) to MaterialTheme.colorScheme.overBudget
            TodayNote.NothingYet -> stringResource(R.string.folio_home_today_nothing_yet) to
                MaterialTheme.colorScheme.onSurfaceVariant
            TodayNote.None -> null to MaterialTheme.colorScheme.onSurfaceVariant
        }
        if (text != null) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = color,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}
