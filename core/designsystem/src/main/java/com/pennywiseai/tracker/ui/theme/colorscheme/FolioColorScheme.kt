// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.ui.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Folio's brand colours, for code that needs them outside the Material roles (coins, Sprig). */
object FolioColors {
    val Green = Color(0xFF16A34A)
    val BrightGreen = Color(0xFF22C55E)
    val Mint = Color(0xFFECFDF5)
    val NightMint = Color(0xFF0B1F14)
    val Gold = Color(0xFFFBBF24)
    val Amber = Color(0xFFF59E0B)
}

/**
 * Folio's default palette: friendly greens on soft mint, gold in tertiary for coins.
 *
 * Light primary is #166534, two shades darker than the brand #16A34A: primary is also
 * text and icon colour on every container surface, and PaletteContrastTest asks 4.5:1.
 */
internal object FolioColorScheme : BaseColorScheme() {

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF166534),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFBBF7D0),
        onPrimaryContainer = Color(0xFF052E16),
        secondary = Color(0xFF166534),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD1FAE5),
        onSecondaryContainer = Color(0xFF064E3B),
        tertiary = Color(0xFF92400E),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFBBF24),
        onTertiaryContainer = Color(0xFF451A03),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        background = Color(0xFFECFDF5),
        onBackground = Color(0xFF10231A),
        surface = Color(0xFFECFDF5),
        onSurface = Color(0xFF10231A),
        surfaceVariant = Color(0xFFD1E7DB),
        onSurfaceVariant = Color(0xFF3F5247),
        outline = Color(0xFF6B7F73),
        outlineVariant = Color(0xFFC2D6CA),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFF1E2E25),
        inverseOnSurface = Color(0xFFE9F7EF),
        inversePrimary = Color(0xFF4ADE80),
        surfaceDim = Color(0xFFD3E5DA),
        surfaceBright = Color(0xFFF7FEFA),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF3FCF7),
        surfaceContainer = Color(0xFFE6F6ED),
        surfaceContainerHigh = Color(0xFFDFF2E7),
        surfaceContainerHighest = Color(0xFFD7EEE1),
    )

    override val darkScheme = darkColorScheme(
        primary = Color(0xFF4ADE80),
        onPrimary = Color(0xFF053B1C),
        primaryContainer = Color(0xFF15803D),
        onPrimaryContainer = Color(0xFFDCFCE7),
        secondary = Color(0xFF22C55E),
        onSecondary = Color(0xFF052E16),
        secondaryContainer = Color(0xFF14532D),
        onSecondaryContainer = Color(0xFFBBF7D0),
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF3B2600),
        tertiaryContainer = Color(0xFF78500A),
        onTertiaryContainer = Color(0xFFFDE68A),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF0B1F14),
        onBackground = Color(0xFFDCEFE3),
        surface = Color(0xFF0B1F14),
        onSurface = Color(0xFFDCEFE3),
        surfaceVariant = Color(0xFF2E4237),
        onSurfaceVariant = Color(0xFFB8CCBF),
        outline = Color(0xFF82978A),
        outlineVariant = Color(0xFF2E4237),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFFDCEFE3),
        inverseOnSurface = Color(0xFF1A2D22),
        inversePrimary = Color(0xFF166534),
        surfaceDim = Color(0xFF0B1F14),
        surfaceBright = Color(0xFF2A3F33),
        surfaceContainerLowest = Color(0xFF07160E),
        surfaceContainerLow = Color(0xFF112619),
        surfaceContainer = Color(0xFF152B1E),
        surfaceContainerHigh = Color(0xFF1D3427),
        surfaceContainerHighest = Color(0xFF263F31),
    )
}
