// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.presentation.home

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pennywiseai.tracker.R
import com.pennywiseai.tracker.ui.animations.rememberAnimationsEnabled
import com.pennywiseai.tracker.ui.components.AnimatedMoney
import com.pennywiseai.tracker.ui.components.sprig.Sprig
import com.pennywiseai.tracker.ui.components.sprig.SprigAccessory
import com.pennywiseai.tracker.ui.components.sprig.SprigMood
import com.pennywiseai.tracker.ui.theme.Spacing
import com.pennywiseai.tracker.ui.theme.overBudget
import com.pennywiseai.tracker.ui.theme.success
import com.pennywiseai.tracker.utils.CurrencyFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalTime

/** Sprig's mood for today's spending against today's safe-to-spend (design spec §6). */
internal fun sprigMoodFor(spent: BigDecimal, perDay: BigDecimal?, now: LocalTime = LocalTime.now()): SprigMood {
    val ratio = perDay?.takeIf { it.signum() > 0 }?.let { spent.divide(it, 4, RoundingMode.HALF_UP).toDouble() }
    val base = when {
        spent.signum() == 0 -> SprigMood.Calm
        ratio == null -> SprigMood.Relaxed
        ratio < 0.5 -> SprigMood.Happy
        ratio < 0.9 -> SprigMood.Relaxed
        ratio <= 1.0 -> SprigMood.Nervous
        ratio <= 1.5 -> SprigMood.Sad
        else -> SprigMood.VerySad
    }
    // Late at night Sprig is sleepy, unless it's over: then the sad face says more.
    return if (now.hour >= SLEEPY_HOUR && base != SprigMood.Sad && base != SprigMood.VerySad) SprigMood.Sleepy else base
}

/** The line under the figure for a mood. */
@StringRes
internal fun SprigMood.line(): Int = when (this) {
    SprigMood.Calm -> R.string.folio_sprig_line_nothing_yet
    SprigMood.Happy -> R.string.folio_sprig_line_happy
    SprigMood.Relaxed -> R.string.folio_sprig_line_relaxed
    SprigMood.Nervous -> R.string.folio_sprig_line_nervous
    SprigMood.Sad -> R.string.folio_sprig_line_sad
    SprigMood.VerySad -> R.string.folio_sprig_line_very_sad
    SprigMood.Sleepy -> R.string.folio_sprig_line_sleepy
    SprigMood.Celebrating, SprigMood.Thinking -> R.string.folio_sprig_line_happy
}

private const val SLEEPY_HOUR = 22
private const val MORNING_HOUR = 9

/** Once per app open (design spec §7). */
private var morningStretchPlayed = false
private const val RING_STROKE_DP = 4f

private val TAP_LINES = listOf(
    R.string.folio_sprig_tap_1, R.string.folio_sprig_tap_2, R.string.folio_sprig_tap_3, R.string.folio_sprig_tap_4,
)

/**
 * Home's hero (design spec §5): a greeting, Sprig inside a ring that fills with today's
 * spending (neutral, amber from 90%), "Spent today" counting up, and Sprig's line. Tap Sprig for a
 * hop and a friendly line; long-press for one sentence on today's number.
 */
@Composable
internal fun TodayHero(
    greeting: String,
    spent: BigDecimal,
    perDay: BigDecimal?,
    currency: String,
    modifier: Modifier = Modifier,
    crown: Boolean = false,
    /** The clock Sprig's sleepy hour reads; tests pin it. */
    now: LocalTime = LocalTime.now(),
    /** Bumped on each live save; [cashIncome] says which way the money went. */
    cashTrigger: Int = 0,
    cashIncome: Boolean = false,
    /** A day finished under: coins rain gently behind Sprig. */
    coinRain: Boolean = false,
    onCoinRainDone: () -> Unit = {},
) {
    val mood = sprigMoodFor(spent, perDay, now)
    val progress = perDay?.takeIf { it.signum() > 0 }
        ?.let { spent.divide(it, 4, RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f) } ?: 0f
    val nearLimit = perDay != null && progress >= 0.9f
    val animate = rememberAnimationsEnabled()
    val ring = remember { Animatable(if (animate) 0f else progress) }
    LaunchedEffect(progress, animate) { if (animate) ring.animateTo(progress, tween(550)) else ring.snapTo(progress) }
    val hop = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var override by remember { mutableStateOf<String?>(null) }
    val tapLines = TAP_LINES.map { stringResource(it) }
    val explain = explainToday(spent, perDay, currency)
    LaunchedEffect(override) { if (override != null) { delay(3_000); override = null } }

    val track = MaterialTheme.colorScheme.outlineVariant
    val fill = if (nearLimit) MaterialTheme.colorScheme.overBudget else MaterialTheme.colorScheme.onSurfaceVariant
    val accessory = when {
        mood == SprigMood.Sleepy -> SprigAccessory.Nightcap
        crown -> SprigAccessory.Crown
        else -> null
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(Modifier.padding(Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                CashWallet(trigger = cashTrigger, income = cashIncome)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(top = Spacing.sm)
                    .size(168.dp)
                    .semantics {
                        role = Role.Button
                        contentDescription = explain
                        onClick { override = explain; true }
                    }
                    .pointerInput(explain) {
                        detectTapGestures(
                            onTap = {
                                override = tapLines.random()
                                if (animate) scope.launch {
                                    hop.animateTo(-14f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                                    hop.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow))
                                }
                            },
                            onLongPress = { override = explain },
                        )
                    },
            ) {
                Canvas(Modifier.size(168.dp)) {
                    val stroke = RING_STROKE_DP.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
                    drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                    if (ring.value > 0f) {
                        drawArc(fill, -90f, 360f * ring.value, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                }
                // Behind Sprig: drawn first, inside the ring.
                com.pennywiseai.tracker.ui.components.celebration.Celebration(
                    play = coinRain,
                    onFinished = onCoinRainDone,
                    modifier = Modifier.size(168.dp),
                )
                Sprig(
                    mood = mood,
                    size = 120.dp,
                    accessory = accessory,
                    // Mornings: one stretch the first time Home shows today.
                    stretch = now.hour < MORNING_HOUR && !morningStretchPlayed.also { morningStretchPlayed = true },
                    modifier = Modifier.graphicsLayer { translationY = hop.value },
                )
            }
            Text(
                text = stringResource(R.string.folio_home_spent_today),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing.md),
            )
            AnimatedMoney(
                amount = spent,
                currency = currency,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            val lineColor = when (mood) {
                SprigMood.Sad, SprigMood.VerySad, SprigMood.Nervous -> MaterialTheme.colorScheme.overBudget
                SprigMood.Happy -> MaterialTheme.colorScheme.success
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Text(
                text = override ?: leftLine(mood, spent, perDay, currency),
                style = MaterialTheme.typography.bodyLarge,
                color = if (override != null) MaterialTheme.colorScheme.onSurface else lineColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}

/** "Good evening, Bilal"; just "Good evening" before a name is set. */
@Composable
internal fun greetingFor(hour: Int, name: String): String {
    val part = stringResource(
        when (hour) {
            in 5..11 -> R.string.folio_greeting_morning
            in 12..16 -> R.string.folio_greeting_afternoon
            else -> R.string.folio_greeting_evening
        },
    )
    val first = name.trim().substringBefore(' ')
    return if (first.isBlank() || first == "User") part else stringResource(R.string.folio_greeting_named, part, first)
}

/** "Rs 1,150 left for today" while under, otherwise Sprig's line for the mood. */
@Composable
private fun leftLine(mood: SprigMood, spent: BigDecimal, perDay: BigDecimal?, currency: String): String {
    val left = perDay?.minus(spent)
    return if (left != null && left.signum() > 0 && mood != SprigMood.Calm) {
        stringResource(R.string.folio_home_left_for_today, CurrencyFormatter.formatCurrency(left, currency))
    } else {
        stringResource(mood.line())
    }
}

/** One sentence on today's number, for a long press (and TalkBack). */
@Composable
private fun explainToday(spent: BigDecimal, perDay: BigDecimal?, currency: String): String {
    val spentText = CurrencyFormatter.formatCurrency(spent, currency)
    return if (perDay == null) {
        stringResource(R.string.folio_sprig_explain_no_daily, spentText)
    } else {
        stringResource(R.string.folio_sprig_explain, spentText, CurrencyFormatter.formatCurrency(perDay, currency))
    }
}
