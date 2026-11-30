// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pennywiseai.tracker.data.preferences.ThemeStyle
import com.pennywiseai.tracker.presentation.more.MoreScreen
import com.pennywiseai.tracker.ui.components.mascot.Mascot
import com.pennywiseai.tracker.ui.components.mascot.MascotMood
import com.pennywiseai.tracker.ui.theme.PennyWiseTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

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

    private fun shot(name: String, content: @Composable () -> Unit) {
        // Sprig and the counters animate; a frozen clock captures a still frame without waiting forever.
        compose.mainClock.autoAdvance = false
        compose.setContent {
            PennyWiseTheme(darkTheme = dark, themeStyle = ThemeStyle.DYNAMIC) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
            }
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onRoot().captureRoboImage("../docs/design/screens/$name-${if (dark) "dark" else "light"}.png")
    }

    @Test
    fun more() = shot("more") { MoreScreen(onNavigate = {}, onOpenInsights = {}, onOpenAssistant = {}) }

    @Test
    fun sprigMoods() = shot("sprig-moods") {
        Column(Modifier.padding(24.dp)) {
            MascotMood.entries.forEach { Mascot(size = 120.dp, mood = it) }
        }
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0}")
        fun themes() = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }
}
