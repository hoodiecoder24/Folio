// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.presentation.transactions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.pennywiseai.tracker.R
import com.pennywiseai.tracker.ui.theme.PennyWiseText
import com.pennywiseai.tracker.ui.theme.Spacing
import com.pennywiseai.tracker.ui.theme.income
import com.pennywiseai.tracker.utils.CurrencyFormatter

/**
 * Activity's totals as one compact row: "Spent −Rs 12,400 · In +Rs 85,000" (design spec §5).
 * Spending uses the main text colour with a minus; money in is green with a plus.
 */
@Composable
internal fun ActivityCompactTotals(totals: FilteredTotals, currency: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.folio_activity_spent), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            CurrencyFormatter.signed("−", CurrencyFormatter.formatCurrency(totals.expenses, currency)),
            style = PennyWiseText.amountRow,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = Spacing.xs),
        )
        Text("  ·  ", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.folio_activity_in), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            CurrencyFormatter.signed("+", CurrencyFormatter.formatCurrency(totals.income, currency)),
            style = PennyWiseText.amountRow,
            color = MaterialTheme.colorScheme.income,
            modifier = Modifier.padding(start = Spacing.xs),
        )
    }
}

/** One gentle banner: "8 need a category", opening the quick sorter. */
@Composable
internal fun NeedCategoryBanner(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(Modifier.padding(horizontal = Spacing.md, vertical = Spacing.smd), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.Label, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(
                pluralStringResource(R.plurals.folio_activity_need_category, count, count),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = Spacing.smd).weight(1f),
            )
            Text(stringResource(R.string.folio_activity_sort_now), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
