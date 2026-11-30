// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pennywiseai.tracker.R
import com.pennywiseai.tracker.domain.model.BudgetCycle
import com.pennywiseai.tracker.ui.components.celebration.Celebration
import com.pennywiseai.tracker.ui.components.mascot.Mascot
import com.pennywiseai.tracker.ui.components.mascot.MascotMood
import com.pennywiseai.tracker.ui.theme.PennyWiseText
import com.pennywiseai.tracker.ui.theme.Spacing
import com.pennywiseai.tracker.utils.CurrencyFormatter
import java.text.DecimalFormat

/** Sprig above every step after Welcome, in a mood that fits it. Decorative only. */
@Composable
internal fun SprigHeader(uiState: OnBoardingUiState, modifier: Modifier = Modifier) {
    val mood = when (uiState.currentStep) {
        OnBoardingStep.SMS_SCAN -> if (uiState.isScanning) MascotMood.Thinking else MascotMood.Happy
        OnBoardingStep.ACCOUNT_SETUP, OnBoardingStep.PAYDAY, OnBoardingStep.PROFILE -> MascotMood.Happy
        else -> MascotMood.Calm
    }
    Box(modifier.fillMaxWidth().padding(top = Spacing.md), contentAlignment = Alignment.Center) {
        Mascot(size = 72.dp, mood = mood)
    }
}

/** One account at a time: its current balance on a big keypad, or Skip. */
@Composable
internal fun BalancesStep(uiState: OnBoardingUiState, onKey: (Char) -> Unit) {
    val account = uiState.balanceAccounts.getOrNull(uiState.balanceIndex) ?: return
    val currency = CurrencyFormatter.resolveAccountCurrency(
        sourceType = account.sourceType,
        storedCurrency = account.currency,
        bankName = account.bankName,
    )
    val name = account.alias?.takeIf { it.isNotBlank() } ?: "${account.bankName} ••${account.accountLast4}"
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Spacing.md))
        Text(
            text = stringResource(R.string.folio_onboarding_balance_title, name),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(
                R.string.folio_onboarding_balance_progress,
                uiState.balanceIndex + 1,
                uiState.balanceAccounts.size,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.lg))
        Text(
            // The same marker as every other amount (Rs, LKR or රු, from Settings).
            text = "${CurrencyFormatter.getCurrencySymbol(currency)} ${groupDigits(uiState.balanceInput.ifEmpty { "0" })}",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = if (uiState.balanceInput.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            // Large font sizes shrink the amount to fit rather than cutting it off.
            autoSize = TextAutoSize.StepBased(PennyWiseText.autoSizeFloor, MaterialTheme.typography.displaySmall.fontSize),
        )
        Spacer(Modifier.height(Spacing.lg))
        BalanceKeypad(onKey)
    }
}

@Composable
private fun BalanceKeypad(onKey: (Char) -> Unit) {
    val backspace = stringResource(R.string.folio_onboarding_keypad_backspace)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
        listOf("123", "456", "789", ".0<").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
                row.forEach { key ->
                    FilledTonalButton(
                        onClick = { onKey(key) },
                        // Neutral keys: green is for the one main button (design spec §2).
                        colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .then(if (key == '<') Modifier.semantics { contentDescription = backspace } else Modifier),
                    ) {
                        if (key == '<') {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = null)
                        } else {
                            Text(key.toString(), style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
            }
        }
    }
}

/** "1250000.5" → "1,250,000.5": groups the whole part, keeps what was typed after the point. */
private fun groupDigits(input: String): String {
    val whole = input.substringBefore('.')
    val grouped = whole.toBigIntegerOrNull()?.let { DecimalFormat("#,##0").format(it) } ?: whole
    return if ('.' in input) grouped + "." + input.substringAfter('.') else grouped
}

/** Which day salary comes: 1 to 31, or the last working day. Sets the budget cycle. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PaydayStep(uiState: OnBoardingUiState, onSelect: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Spacing.md))
        Text(
            text = stringResource(R.string.folio_onboarding_payday_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.folio_onboarding_payday_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.xs),
        )
        Spacer(Modifier.height(Spacing.lg))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            maxItemsInEachRow = 7,
            modifier = Modifier.fillMaxWidth(),
        ) {
            (1..31).forEach { day ->
                DayChoice(
                    label = day.toString(),
                    selected = uiState.paydayDay == day,
                    onClick = { onSelect(day) },
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        Spacer(Modifier.height(Spacing.md))
        DayChoice(
            label = stringResource(R.string.folio_onboarding_payday_last_working_day),
            selected = uiState.paydayDay == BudgetCycle.LAST_WORKING_DAY,
            onClick = { onSelect(BudgetCycle.LAST_WORKING_DAY) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
        )
        Spacer(Modifier.height(Spacing.lg))
    }
}

@Composable
private fun DayChoice(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = if (label.length <= 2) CircleShape else MaterialTheme.shapes.large,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        modifier = modifier.selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Sprig cheers with a burst of confetti, then Finish goes Home. */
@Composable
internal fun DoneStep() {
    var celebrate by rememberSaveable { mutableStateOf(true) }
    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Mascot(size = 160.dp, mood = MascotMood.Happy, alive = true)
            Spacer(Modifier.height(Spacing.lg))
            Text(
                text = stringResource(R.string.folio_onboarding_done_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.folio_onboarding_done_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.sm),
            )
        }
        Celebration(play = celebrate, onFinished = { celebrate = false }, modifier = Modifier.fillMaxSize())
    }
}
