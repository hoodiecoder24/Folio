// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennywiseai.tracker.R
import com.pennywiseai.tracker.presentation.analytics.AnalyticsViewModel
import com.pennywiseai.tracker.presentation.analytics.CategoryDetailSheet
import com.pennywiseai.tracker.presentation.analytics.CategoryPieChart
import com.pennywiseai.tracker.ui.components.AnimatedMoney
import com.pennywiseai.tracker.ui.theme.Spacing

/**
 * Folio: "This month by category" on Home. It reads the Insights screen's own view model in
 * its default view (this budget cycle, spending), so every figure here equals Insights'.
 * The donut sweeps in slice by slice, the total counts up in its middle, and tapping a slice
 * opens that category's detail; "See transactions" goes on to Insights.
 */
@Composable
internal fun HomeMonthCategories(onOpenInsights: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel: AnalyticsViewModel = hiltViewModel(key = "home_month_categories")
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var openCategory by rememberSaveable { mutableStateOf<String?>(null) }
    if (state.categoryBreakdown.isEmpty()) return

    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            text = stringResource(R.string.folio_home_month_by_category),
            style = MaterialTheme.typography.titleMedium,
        )
        CategoryPieChart(
            categories = state.categoryBreakdown,
            currency = state.currency,
            onCategoryClick = { openCategory = it.name },
            center = {
                AnimatedMoney(
                    amount = state.totalSpending,
                    currency = state.currency,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
            },
        )
    }

    openCategory?.let { name ->
        val category = state.categoryBreakdown.firstOrNull { it.name == name } ?: return@let
        CategoryDetailSheet(
            category = category,
            currency = state.currency,
            onMerchantClick = {
                openCategory = null
                onOpenInsights()
            },
            onSeeTransactions = {
                openCategory = null
                onOpenInsights()
            },
            onFocus = null,
            onDismiss = { openCategory = null },
        )
    }
}
