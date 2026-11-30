// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.pennywiseai.tracker.ui.animations.rememberAnimationsEnabled
import com.pennywiseai.tracker.ui.theme.PennyWiseText
import com.pennywiseai.tracker.ui.theme.money
import com.pennywiseai.tracker.utils.CurrencyFormatter
import java.math.BigDecimal
import java.math.RoundingMode

/** How long a money figure takes to count to its value. */
private const val COUNT_MS = 550

/**
 * A money figure that counts up from zero when it first shows and glides to each new value,
 * instead of jumping. With animations off it is a plain figure. Always currency-tagged and
 * formatted by [CurrencyFormatter], so hidden amounts stay masked while it moves.
 */
@Composable
fun AnimatedMoney(
    amount: BigDecimal,
    currency: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
) {
    val animate = rememberAnimationsEnabled()
    val target = amount.toFloat()
    val counter = remember { Animatable(if (animate) 0f else target) }
    LaunchedEffect(target, animate) {
        if (animate) counter.animateTo(target, tween(COUNT_MS, easing = FastOutSlowInEasing)) else counter.snapTo(target)
    }
    // Mid-count frames show whole units; the settled figure is the exact amount.
    val shown = if (counter.isRunning) {
        BigDecimal(counter.value.toDouble()).setScale(0, RoundingMode.HALF_UP)
    } else {
        amount
    }
    Text(
        text = CurrencyFormatter.formatCurrency(shown, currency),
        modifier = modifier,
        // Tabular figures, so a counting number doesn't wobble (design spec §3).
        style = style.money(),
        color = color,
        maxLines = 1,
        // Large font sizes (up to 200%) shrink the figure to fit instead of cutting it off.
        autoSize = if (style.fontSize.isSp) TextAutoSize.StepBased(PennyWiseText.autoSizeFloor, style.fontSize) else null,
    )
}
