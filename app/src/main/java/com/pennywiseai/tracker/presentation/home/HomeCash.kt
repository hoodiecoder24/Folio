// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.pennywiseai.tracker.data.events.TransactionEvents
import com.pennywiseai.tracker.ui.animations.rememberAnimationsEnabled
import com.pennywiseai.tracker.ui.theme.colorscheme.FolioColors
import com.pennywiseai.tracker.ui.theme.isDark
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.cos

/** Live saves (SMS, manual, chat) while the app is open: the only things that move the wallet. */
@HiltViewModel
class CashEventsViewModel @Inject constructor(events: TransactionEvents) : ViewModel() {
    val saved = events.saved
}

/** How long a wallet moment lasts (design spec §7: 300–600 ms). */
private const val CASH_MS = 560

/**
 * A small wallet in the hero card's corner (design spec §6): a coin flips out of it when money
 * goes out, green notes drop into it when money comes in. Plays once per [trigger] change, on
 * real saves only; still with animations off.
 */
@Composable
internal fun CashWallet(trigger: Int, income: Boolean, modifier: Modifier = Modifier) {
    val animate = rememberAnimationsEnabled()
    val t = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger > 0 && animate) {
            t.snapTo(0f)
            t.animateTo(1f, tween(CASH_MS, easing = FastOutSlowInEasing))
        }
    }
    val green = if (MaterialTheme.colorScheme.isDark) FolioColors.GreenDark else FolioColors.GreenLight
    val walletTint = MaterialTheme.colorScheme.onSurfaceVariant
    Box(modifier.size(40.dp), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = walletTint, modifier = Modifier.size(22.dp))
        if (t.value < 1f) {
            Canvas(Modifier.size(40.dp)) {
                val p = t.value
                val fade = (1f - p) * 2f
                scale(size.minDimension / 40f, pivot = Offset.Zero) {
                    if (income) {
                        // Three notes drop in, staggered.
                        for (i in 0..2) {
                            val local = ((p - i * 0.15f) / 0.7f).coerceIn(0f, 1f)
                            val y = -14f + local * 30f
                            if (local in 0.01f..0.99f) {
                                drawRoundRect(green, topLeft = Offset(12f + i * 3f, y), size = Size(14f, 8f), cornerRadius = CornerRadius(2f, 2f), alpha = (1f - local).coerceIn(0f, 1f) + 0.2f)
                            }
                        }
                    } else {
                        // A coin pops up and flips (its width follows the spin), then fades.
                        val y = 18f - p * 26f
                        val flip = abs(cos(p * 3f * Math.PI)).toFloat().coerceAtLeast(0.15f)
                        val w = 12f * flip
                        drawOval(FolioColors.Gold, topLeft = Offset(20f - w / 2f, y - 6f), size = Size(w, 12f), alpha = fade.coerceIn(0f, 1f))
                        drawOval(Color(0xFFD97706), topLeft = Offset(20f - w / 2f, y - 6f), size = Size(w, 12f), style = Stroke(1.2f), alpha = fade.coerceIn(0f, 1f))
                    }
                }
            }
        }
    }
}
