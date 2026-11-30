// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennywiseai.tracker.R
import com.pennywiseai.tracker.presentation.analytics.AnalyticsViewModel
import com.pennywiseai.tracker.presentation.analytics.CategoryData
import com.pennywiseai.tracker.presentation.analytics.CategoryDetailSheet
import com.pennywiseai.tracker.ui.animations.rememberAnimationsEnabled
import com.pennywiseai.tracker.ui.components.AnimatedMoney
import com.pennywiseai.tracker.ui.icons.CategoryMapping
import com.pennywiseai.tracker.ui.icons.categoryLabel
import com.pennywiseai.tracker.ui.theme.PennyWiseText
import com.pennywiseai.tracker.ui.theme.Spacing
import com.pennywiseai.tracker.utils.CurrencyFormatter
import java.math.BigDecimal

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

    MonthCategoryCard(
        categories = state.categoryBreakdown,
        total = state.totalSpending,
        currency = state.currency,
        onCategory = { openCategory = it.name },
        onSeeAll = onOpenInsights,
        modifier = modifier,
    )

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

/** Sweeps and bar growth play once per app open, not on every return to Home (spec §7). */
private var categoryCardPlayed = false

/**
 * Folio: "This month by category" (design spec §5): a thin donut whose segments sweep in one
 * after another with the total in the middle, then the top 4 categories with thin bars that
 * grow in, then "See all". Neutral card; colour only in the muted category segments.
 */
@Composable
internal fun MonthCategoryCard(
    categories: List<CategoryData>,
    total: BigDecimal,
    currency: String,
    onCategory: (CategoryData) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animate = rememberAnimationsEnabled() && !categoryCardPlayed
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animate) progress.animateTo(1f, tween(CARD_SWEEP_MS, easing = FastOutSlowInEasing))
        categoryCardPlayed = true
    }
    val sum = categories.fold(BigDecimal.ZERO) { a, c -> a + c.amount.max(BigDecimal.ZERO) }
    val colors = categories.map { CategoryMapping.colorFor(it.name, it.color) }
    val track = MaterialTheme.colorScheme.outlineVariant
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(Spacing.lg)) {
            Text(stringResource(R.string.folio_home_month_by_category), style = MaterialTheme.typography.titleMedium)
            Box(Modifier.fillMaxWidth().padding(vertical = Spacing.md), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(DONUT_SIZE)) {
                    val stroke = DONUT_STROKE.toPx()
                    val inset = stroke / 2
                    val arc = Size(size.width - stroke, size.height - stroke)
                    drawArc(track, 0f, 360f, false, Offset(inset, inset), arc, style = Stroke(stroke))
                    if (sum.signum() > 0) {
                        var start = -90f
                        val shown = 360f * progress.value
                        categories.forEachIndexed { i, c ->
                            val sweep = (c.amount.max(BigDecimal.ZERO).toFloat() / sum.toFloat()) * 360f
                            // One segment after another: each draws only the part the sweep has reached.
                            val visible = (shown - (start + 90f)).coerceIn(0f, sweep)
                            if (visible > SEGMENT_GAP) {
                                drawArc(colors[i], start + SEGMENT_GAP / 2, visible - SEGMENT_GAP, false, Offset(inset, inset), arc, style = Stroke(stroke))
                            }
                            start += sweep
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedMoney(amount = total, currency = currency, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text(stringResource(R.string.folio_home_this_month), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            val top = categories.take(TOP_CATEGORIES)
            val largest = top.maxOfOrNull { it.amount }?.takeIf { it.signum() > 0 } ?: BigDecimal.ONE
            top.forEachIndexed { i, c ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onCategory(c) }
                        .padding(vertical = Spacing.sm),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(colors[i]))
                        Text(
                            categoryLabel(c.name),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = Spacing.sm).weight(1f),
                            maxLines = 1,
                        )
                        Text(CurrencyFormatter.formatCurrency(c.amount, currency), style = PennyWiseText.amountRow)
                    }
                    val fraction = (c.amount.toFloat() / largest.toFloat()).coerceIn(0f, 1f) * progress.value
                    Box(Modifier.padding(top = Spacing.xs, start = 18.dp).fillMaxWidth().height(4.dp).clip(CircleShape).background(track)) {
                        Box(Modifier.fillMaxWidth(fraction).height(4.dp).clip(CircleShape).background(colors[i]))
                    }
                }
            }
            if (categories.size > TOP_CATEGORIES) {
                TextButton(onClick = onSeeAll, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.folio_home_see_all), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private const val CARD_SWEEP_MS = 600
private const val TOP_CATEGORIES = 4
private const val SEGMENT_GAP = 3f
private val DONUT_SIZE = 148.dp
private val DONUT_STROKE = 12.dp
