// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.presentation.more

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Webhook
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.navigation3.runtime.NavKey
import com.pennywiseai.tracker.R
import com.pennywiseai.tracker.data.preferences.FolioSettings
import com.pennywiseai.tracker.navigation.Categories
import com.pennywiseai.tracker.navigation.ImportStatement
import com.pennywiseai.tracker.navigation.Loans
import com.pennywiseai.tracker.navigation.ManageAccounts
import com.pennywiseai.tracker.navigation.NetWorth
import com.pennywiseai.tracker.navigation.RecurringTransactions
import com.pennywiseai.tracker.navigation.Reimbursements
import com.pennywiseai.tracker.navigation.Review
import com.pennywiseai.tracker.navigation.Rules
import com.pennywiseai.tracker.navigation.Settings
import com.pennywiseai.tracker.navigation.SettingsPage
import com.pennywiseai.tracker.navigation.SettingsSection
import com.pennywiseai.tracker.navigation.SpendCalendar
import com.pennywiseai.tracker.navigation.Subscriptions
import com.pennywiseai.tracker.navigation.TransactionGroups
import com.pennywiseai.tracker.navigation.Webhooks
import com.pennywiseai.tracker.ui.components.PennyWiseScaffold
import com.pennywiseai.tracker.ui.theme.Spacing

/** One row on More: a screen to open by key, or an action (Insights, Ask Sprig). */
private data class MoreRow(
    @StringRes val title: Int,
    @StringRes val subtitle: Int,
    val icon: ImageVector,
    val key: NavKey? = null,
    val action: (() -> Unit)? = null,
    /** Shown only with Settings → Show advanced features on. */
    val advanced: Boolean = false,
)

/**
 * Folio's More tab: everything beyond Home, Activity and Budgets, grouped and plainly
 * named. Nothing here is new; each row opens an existing screen.
 */
@Composable
fun MoreScreen(onNavigate: (NavKey) -> Unit, onOpenInsights: () -> Unit, onOpenAssistant: () -> Unit) {
    val groups = listOf(
        R.string.folio_more_group_understand to listOf(
            MoreRow(R.string.folio_more_insights, R.string.folio_more_insights_sub, Icons.Default.Insights, action = onOpenInsights),
            MoreRow(R.string.folio_more_assistant, R.string.folio_more_assistant_sub, Icons.Default.AutoAwesome, action = onOpenAssistant, advanced = true),
            MoreRow(R.string.folio_more_reports, R.string.folio_more_reports_sub, Icons.Default.Assessment, Review(), advanced = true),
            MoreRow(R.string.folio_more_calendar, R.string.folio_more_calendar_sub, Icons.Default.CalendarMonth, SpendCalendar),
        ),
        R.string.folio_more_group_money to listOf(
            MoreRow(R.string.folio_more_accounts, R.string.folio_more_accounts_sub, Icons.Default.AccountBalance, ManageAccounts),
            MoreRow(R.string.folio_more_net_worth, R.string.folio_more_net_worth_sub, Icons.AutoMirrored.Filled.ShowChart, NetWorth()),
            MoreRow(R.string.folio_more_subscriptions, R.string.folio_more_subscriptions_sub, Icons.Default.Subscriptions, Subscriptions()),
            MoreRow(R.string.folio_more_recurring, R.string.folio_more_recurring_sub, Icons.Default.Repeat, RecurringTransactions),
            MoreRow(R.string.folio_more_loans, R.string.folio_more_loans_sub, Icons.Default.Handshake, Loans, advanced = true),
            MoreRow(R.string.folio_more_groups, R.string.folio_more_groups_sub, Icons.AutoMirrored.Filled.CallSplit, TransactionGroups, advanced = true),
            MoreRow(R.string.folio_more_reimbursements, R.string.folio_more_reimbursements_sub, Icons.Default.Payments, Reimbursements, advanced = true),
        ),
        R.string.folio_more_group_tools to listOf(
            MoreRow(R.string.folio_more_rules, R.string.folio_more_rules_sub, Icons.Default.Rule, Rules, advanced = true),
            MoreRow(R.string.folio_more_categories, R.string.folio_more_categories_sub, Icons.Default.Category, Categories),
            MoreRow(R.string.folio_more_import, R.string.folio_more_import_sub, Icons.Default.UploadFile, ImportStatement, advanced = true),
            MoreRow(R.string.folio_more_webhooks, R.string.folio_more_webhooks_sub, Icons.Default.Webhook, Webhooks, advanced = true),
        ),
        R.string.folio_more_group_app to listOf(
            MoreRow(R.string.folio_more_backup, R.string.folio_more_backup_sub, Icons.Default.Backup, SettingsPage(SettingsSection.DATA), advanced = true),
            MoreRow(R.string.folio_more_settings, R.string.folio_more_settings_sub, Icons.Default.Settings, Settings),
        ),
    )
    val showAdvanced by FolioSettings.rememberShowAdvanced()
    PennyWiseScaffold(title = stringResource(R.string.folio_more_title)) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        ) {
            groups.forEach { (title, allRows) ->
                val rows = allRows.filter { showAdvanced || !it.advanced }
                if (rows.isEmpty()) return@forEach
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(start = Spacing.sm, top = Spacing.md, bottom = Spacing.xs)
                        .semantics { heading() },
                )
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column {
                        rows.forEach { row ->
                            ListItem(
                                headlineContent = { Text(stringResource(row.title)) },
                                supportingContent = { Text(stringResource(row.subtitle)) },
                                leadingContent = { Icon(row.icon, contentDescription = null) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable {
                                    row.action?.invoke() ?: row.key?.let(onNavigate)
                                },
                            )
                        }
                    }
                }
            }
            if (!showAdvanced) {
                Text(
                    text = stringResource(R.string.folio_more_advanced_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(Spacing.md),
                )
            }
        }
    }
}
