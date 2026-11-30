// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
package com.pennywiseai.tracker.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Folio's own switches, apart from upstream's preferences so merges stay clean. Not part of
 * backups on purpose: a view setting, and the backup format stays upstream's.
 */
object FolioSettings {
    private const val FILE = "folio_settings"
    private const val SHOW_ADVANCED = "show_advanced_features"
    private const val LKR_MARKER = "lkr_marker"

    /** How Sri Lankan rupees are written: "Rs" (default), "LKR" or "රු". */
    val lkrMarkers = listOf("Rs", "LKR", "රු")

    fun lkrMarker(context: Context): String = prefs(context).getString(LKR_MARKER, null) ?: "Rs"

    /** Saves the choice and applies it to every amount formatted from now on. */
    fun setLkrMarker(context: Context, marker: String) {
        prefs(context).edit().putString(LKR_MARKER, marker).apply()
        com.pennywiseai.tracker.utils.CurrencyFormatter.lkrMarker = marker
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Off for new installs: advanced tools stay out of the way until asked for. */
    fun showAdvanced(context: Context): Boolean = prefs(context).getBoolean(SHOW_ADVANCED, false)

    fun setShowAdvanced(context: Context, show: Boolean) {
        prefs(context).edit().putBoolean(SHOW_ADVANCED, show).apply()
    }

    /** The switch as Compose state, kept live when it changes on another screen. */
    @Composable
    fun rememberShowAdvanced(): MutableState<Boolean> {
        val context = LocalContext.current
        val state = remember { mutableStateOf(showAdvanced(context)) }
        DisposableEffect(context) {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { p, key ->
                if (key == SHOW_ADVANCED) state.value = p.getBoolean(SHOW_ADVANCED, false)
            }
            val p = prefs(context)
            p.registerOnSharedPreferenceChangeListener(listener)
            onDispose { p.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        return state
    }
}
