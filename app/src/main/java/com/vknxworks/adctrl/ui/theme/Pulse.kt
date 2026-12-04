package com.vknxworks.adctrl.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * The Ctrl Island look settings, kept in their own small preferences file; [load] runs from the theme
 * before any colour is read.
 *
 * - "Colour from wallpaper" (on by default in Island): the two accent hues come from the wallpaper
 *   (Material You primary and tertiary) instead of the app's own.
 * - "Reduce transparency" (off by default): the frosted header and tab bar become solid and nothing is
 *   blurred, for readability and battery.
 * - "Live countdown" (on by default): while protection is paused for a set time, a live notification
 *   counts down in the status bar (Android 16 Live Updates).
 */
object PulseAccent {
    private const val FILE = "pulse"
    private const val KEY = "wallpaper_accent"
    private const val KEY_SOLID = "reduce_transparency"
    private const val KEY_LIVE = "live_countdown"
    private var prefs: SharedPreferences? = null
    var enabled by mutableStateOf(true)
        private set
    var reduceTransparency by mutableStateOf(false)
        private set
    var liveCountdown by mutableStateOf(true)
        private set
    private var dark by mutableStateOf<Color?>(null)
    private var light by mutableStateOf<Color?>(null)
    private var dark2 by mutableStateOf<Color?>(null)
    private var darkScheme by mutableStateOf<ColorScheme?>(null)
    private var lightScheme by mutableStateOf<ColorScheme?>(null)

    fun load(context: Context) {
        val p = prefs ?: context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).also { prefs = it }
        enabled = p.getBoolean(KEY, true)
        reduceTransparency = p.getBoolean(KEY_SOLID, false)
        liveCountdown = p.getBoolean(KEY_LIVE, true)
        runCatching { dynamicDarkColorScheme(context) }.getOrNull()?.let {
            darkScheme = it
            dark = it.primary
            dark2 = it.tertiary
        }
        runCatching { dynamicLightColorScheme(context) }.getOrNull()?.let {
            lightScheme = it
            light = it.primary
        }
    }

    /** Reads only the stored switches (no colours): for code that runs outside the UI, such as notifications. */
    fun loadSwitches(context: Context) {
        val p = prefs ?: context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).also { prefs = it }
        enabled = p.getBoolean(KEY, true)
        reduceTransparency = p.getBoolean(KEY_SOLID, false)
        liveCountdown = p.getBoolean(KEY_LIVE, true)
    }

    fun set(on: Boolean) {
        enabled = on
        prefs?.edit()?.putBoolean(KEY, on)?.apply()
    }

    fun changeReduceTransparency(on: Boolean) {
        reduceTransparency = on
        prefs?.edit()?.putBoolean(KEY_SOLID, on)?.apply()
    }

    fun changeLiveCountdown(on: Boolean) {
        liveCountdown = on
        prefs?.edit()?.putBoolean(KEY_LIVE, on)?.apply()
    }

    /** The accent as a fill (and as text in dark mode). */
    fun fill(base: Color): Color = if (enabled) dark ?: base else base
    /** The second hue of the glow and gradients. */
    fun second(base: Color): Color = if (enabled) dark2 ?: base else base
    /** The accent as text or icons on light backgrounds. */
    fun ink(base: Color): Color = if (enabled) light ?: base else base

    /** Ctrl Tonal's tones: the wallpaper's when that's on and available, otherwise worked out from [seed]. */
    fun tonal(seed: Color, isDark: Boolean): Tonal {
        val scheme = if (enabled) (if (isDark) darkScheme else lightScheme) else null
        return if (scheme != null) Tonal.from(scheme, isDark) else Tonal.fromSeed(seed, isDark)
    }
}
