// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.ui.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Folio's brand colours for things that aren't Material roles: Sprig, coins and notes,
 * income amounts (docs/design/folio-design.md §2). Green is a spice: use it only there.
 */
object FolioColors {
    /** Folio green on dark surfaces. */
    val GreenDark = Color(0xFF22C55E)

    /** Folio green on light surfaces (fills and large shapes; text uses the primary role). */
    val GreenLight = Color(0xFF16A34A)

    /** Sprig's leaves: a shade deeper than its body. */
    val LeafDark = Color(0xFF16A34A)
    val LeafLight = Color(0xFF15803D)

    /** Close to or over today's amount. */
    val Amber = Color(0xFFF59E0B)
    val AmberText = Color(0xFFB45309)

    val Gold = Color(0xFFFBBF24)
    val Ink = Color(0xFF0E0F11)

    // Kept for callers from M1-M3.
    val Green = GreenLight
    val BrightGreen = GreenDark
}

/**
 * Folio's palette: a neutral zinc canvas with green only on the primary action, the selected
 * tab icon and income (spec §2). Every container role is neutral, so components that tint
 * with primaryContainer or secondaryContainer stay grey.
 *
 * Light primary is #166534, darker than the brand #16A34A: primary is also text (links, text
 * buttons) and `PaletteContrastTest` requires 4.5:1 on every surface. #16A34A is used for fills
 * through [FolioColors].
 */
internal object FolioColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFF22C55E),
        onPrimary = Color(0xFF052E16),
        primaryContainer = Color(0xFF1F2024),
        onPrimaryContainer = Color(0xFFF4F4F5),
        secondary = Color(0xFFA1A1AA),
        onSecondary = Color(0xFF0E0F11),
        // The nav bar's selection pill: neutral, with a green selected icon.
        secondaryContainer = Color(0xFF2A2B30),
        onSecondaryContainer = Color(0xFF22C55E),
        tertiary = Color(0xFFF59E0B),
        onTertiary = Color(0xFF1C1206),
        tertiaryContainer = Color(0xFF1F2024),
        onTertiaryContainer = Color(0xFFF4F4F5),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF0E0F11),
        onBackground = Color(0xFFF4F4F5),
        surface = Color(0xFF0E0F11),
        onSurface = Color(0xFFF4F4F5),
        surfaceVariant = Color(0xFF1F2024),
        onSurfaceVariant = Color(0xFFA1A1AA),
        outline = Color(0xFF71717A),
        outlineVariant = Color(0xFF2A2B30),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFFF4F4F5),
        inverseOnSurface = Color(0xFF18181B),
        inversePrimary = Color(0xFF166534),
        surfaceDim = Color(0xFF0E0F11),
        surfaceBright = Color(0xFF2A2B30),
        surfaceContainerLowest = Color(0xFF0A0A0C),
        surfaceContainerLow = Color(0xFF141518),
        surfaceContainer = Color(0xFF17181B),
        surfaceContainerHigh = Color(0xFF1F2024),
        surfaceContainerHighest = Color(0xFF26272C),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF166534),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF4F4F5),
        onPrimaryContainer = Color(0xFF18181B),
        secondary = Color(0xFF52525B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE4E4E7),
        onSecondaryContainer = Color(0xFF166534),
        tertiary = Color(0xFFB45309),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFF4F4F5),
        onTertiaryContainer = Color(0xFF18181B),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        background = Color(0xFFFAFAF9),
        onBackground = Color(0xFF18181B),
        surface = Color(0xFFFAFAF9),
        onSurface = Color(0xFF18181B),
        surfaceVariant = Color(0xFFF4F4F5),
        onSurfaceVariant = Color(0xFF66666E),
        outline = Color(0xFF8E8E96),
        outlineVariant = Color(0xFFE4E4E7),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFF27272A),
        inverseOnSurface = Color(0xFFF4F4F5),
        inversePrimary = Color(0xFF22C55E),
        surfaceDim = Color(0xFFE9E9EB),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFF4F4F5),
        surfaceContainerHighest = Color(0xFFEDEDEF),
    )
}
