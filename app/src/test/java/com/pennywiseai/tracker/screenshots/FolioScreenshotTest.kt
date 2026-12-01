// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.screenshots

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pennywiseai.tracker.data.preferences.ThemeStyle
import com.pennywiseai.tracker.presentation.analytics.CategoryData
import com.pennywiseai.tracker.presentation.home.CashWallet
import com.pennywiseai.tracker.presentation.home.MonthCategoryCard
import com.pennywiseai.tracker.presentation.home.TodayHero
import com.pennywiseai.tracker.presentation.more.MoreScreen
import com.pennywiseai.tracker.presentation.onboarding.BalancesStep
import com.pennywiseai.tracker.presentation.onboarding.OnBoardingStep
import com.pennywiseai.tracker.presentation.onboarding.OnBoardingUiState
import com.pennywiseai.tracker.presentation.onboarding.PaydayStep
import com.pennywiseai.tracker.presentation.onboarding.SprigHeader
import com.pennywiseai.tracker.presentation.transactions.ActivityCompactTotals
import com.pennywiseai.tracker.presentation.transactions.FilteredTotals
import com.pennywiseai.tracker.presentation.transactions.NeedCategoryBanner
import com.pennywiseai.tracker.ui.components.cards.TransactionAvatar
import com.pennywiseai.tracker.ui.components.sprig.SprigAccessory
import com.pennywiseai.tracker.ui.components.sprig.SprigMood
import com.pennywiseai.tracker.ui.components.sprig.drawSprig
import com.pennywiseai.tracker.ui.components.sprig.restPose
import com.pennywiseai.tracker.ui.components.sprig.sprigColors
import com.pennywiseai.tracker.ui.theme.PennyWiseTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.math.BigDecimal

/**
 * Renders Folio's screens and Sprig in light and dark with fake data into
 * docs/design/screens/ (docs/design/folio-design.md §9). Record with:
 *   gradlew :app:testFdroidDebugUnitTest --tests "*FolioScreenshotTest*" -Proborazzi.test.record=true
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class FolioScreenshotTest(private val dark: Boolean) {

    @get:Rule
    val compose = createComposeRule()

    private fun shot(name: String, atMs: Long = 1_000, content: @Composable () -> Unit) {
        // Sprig and the counters animate; a frozen clock captures a still frame without waiting forever.
        compose.mainClock.autoAdvance = false
        compose.setContent {
            PennyWiseTheme(darkTheme = dark, themeStyle = ThemeStyle.DYNAMIC) {
                // A Surface, like the app's screens, so text gets the theme's content colour.
                androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() }
            }
        }
        compose.mainClock.advanceTimeBy(atMs)
        compose.onRoot().captureRoboImage("../docs/design/screens/$name-${if (dark) "dark" else "light"}.png")
    }

    /** Home's top: Today and the category donut, with made-up figures. */
    @Test
    fun homeToday() = shot("home-today") {
        Column(Modifier.padding(16.dp)) {
            TodayHero(greeting = "Good afternoon, Alex", spent = BigDecimal("1250"), perDay = BigDecimal("3000"), currency = "LKR", now = NOON)
            Spacer(Modifier.height(12.dp))
            MonthCategoryCard(
                categories = DEMO_CATEGORIES,
                total = BigDecimal("54350"),
                currency = "LKR",
                onCategory = {},
                onSeeAll = {},
            )
        }
    }

    /** The hero when today has gone over its amount: calm amber, Sprig sad but kind. */
    @Test
    fun homeOver() = shot("home-over") {
        Column(Modifier.padding(16.dp)) {
            TodayHero(greeting = "Good afternoon, Alex", spent = BigDecimal("3400"), perDay = BigDecimal("3000"), currency = "LKR", now = NOON)
        }
    }

    /** Activity's top: compact totals, the sorting banner, and the quiet "?" badge. */
    @Test
    fun activityTop() = shot("activity-top") {
        Column(Modifier.padding(16.dp)) {
            ActivityCompactTotals(FilteredTotals(income = BigDecimal("85000"), expenses = BigDecimal("12400")), "LKR")
            Spacer(Modifier.height(12.dp))
            NeedCategoryBanner(count = 8, onClick = {})
            Spacer(Modifier.height(12.dp))
            Row {
                TransactionAvatar(merchantName = "Unknown shop", category = "Others")
                Spacer(Modifier.size(12.dp))
                TransactionAvatar(merchantName = "Cafe", category = "Food & Dining")
            }
        }
    }

    /** Cash moments caught mid-flight: a coin out, notes in, and a celebration burst. */
    @Test
    fun cashMoments() = shot("cash-moments", atMs = 280) {
        Box(Modifier.fillMaxSize()) {
            Row(Modifier.padding(24.dp)) {
                CashWallet(trigger = 1, income = false, modifier = Modifier.size(96.dp))
                Spacer(Modifier.size(24.dp))
                CashWallet(trigger = 1, income = true, modifier = Modifier.size(96.dp))
            }
            com.pennywiseai.tracker.ui.components.celebration.Celebration(play = true, onFinished = {}, modifier = Modifier.fillMaxSize())
        }
    }

    /** Onboarding's new steps with a made-up account. */
    @Test
    fun onboardingBalance() = shot("onboarding-balance") {
        val account = com.pennywiseai.tracker.data.database.entity.AccountBalanceEntity(
            bankName = "Demo Bank", accountLast4 = "1234", balance = BigDecimal.ZERO,
            timestamp = java.time.LocalDateTime.of(2026, 1, 1, 9, 0), currency = "LKR",
        )
        val state = OnBoardingUiState(
            currentStep = OnBoardingStep.BALANCES, balanceAccounts = listOf(account), balanceInput = "48750",
        )
        Column {
            SprigHeader(state)
            BalancesStep(state, onKey = {})
        }
    }

    @Test
    fun onboardingPayday() = shot("onboarding-payday") {
        val state = OnBoardingUiState(currentStep = OnBoardingStep.PAYDAY, paydayDay = 25)
        Column {
            SprigHeader(state)
            PaydayStep(state, onSelect = {})
        }
    }

    /** Budgets: one on track, one over (calm amber, never red). */
    @Test
    fun budgets() = shot("budgets") {
        fun spending(name: String, limit: String, actual: String, pct: Float) =
            com.pennywiseai.tracker.data.repository.BudgetGroupSpending(
                group = com.pennywiseai.tracker.data.database.entity.BudgetWithCategories(
                    com.pennywiseai.tracker.data.database.entity.BudgetEntity(
                        name = name,
                        limitAmount = BigDecimal(limit),
                        periodType = com.pennywiseai.tracker.data.database.entity.BudgetPeriodType.MONTHLY,
                        startDate = java.time.LocalDate.of(2026, 11, 1),
                        endDate = java.time.LocalDate.of(2026, 11, 30),
                    ),
                    emptyList(),
                ),
                categorySpending = emptyList(),
                totalBudget = BigDecimal(limit),
                totalActual = BigDecimal(actual),
                remaining = BigDecimal(limit) - BigDecimal(actual),
                percentageUsed = pct,
                dailyAllowance = BigDecimal("2100"),
                daysRemaining = 12,
                daysElapsed = 18,
            )
        Column(Modifier.padding(16.dp)) {
            com.pennywiseai.tracker.ui.components.cards.BudgetCard(spending("Monthly spending", "80000", "54350", 68f), "LKR")
            Spacer(Modifier.height(12.dp))
            com.pennywiseai.tracker.ui.components.cards.BudgetCard(spending("Eating out", "12000", "13400", 112f), "LKR")
        }
    }

    @Test
    fun more() = shot("more") { MoreScreen(onNavigate = {}, onOpenInsights = {}, onOpenAssistant = {}) }

    /** Every Sprig mood's still pose (what shows with animations off), plus accessories. */
    @Test
    fun sprigMoods() = shot("sprig-moods") {
        val poses = SprigMood.entries.map { it.name to it.restPose() } +
            listOf("Crown" to SprigMood.Happy.restPose(SprigAccessory.Crown), "Nightcap" to SprigMood.Sleepy.restPose(SprigAccessory.Nightcap))
        val colors = sprigColors()
        Column(Modifier.padding(16.dp)) {
            poses.chunked(3).forEach { row ->
                Row {
                    row.forEach { (name, pose) ->
                        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(Modifier.size(110.dp)) { scale(size.minDimension / 100f, pivot = Offset.Zero) { drawSprig(pose, colors) } }
                            Text(name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    companion object {
        private val NOON = java.time.LocalTime.NOON

        private fun cat(name: String, amount: String, pct: Float, count: Int) =
            CategoryData(name = name, amount = BigDecimal(amount), percentage = pct, transactionCount = count)

        private val DEMO_CATEGORIES = listOf(
            cat("Food & Dining", "18400", 34f, 22),
            cat("Groceries", "12650", 23f, 9),
            cat("Transportation", "8200", 15f, 14),
            cat("Bills & Utilities", "7600", 14f, 4),
            cat("Shopping", "4300", 8f, 3),
            cat("Others", "3200", 6f, 5),
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0}")
        fun themes() = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }
}
