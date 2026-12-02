package com.vknxworks.adctrl.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * "Colour from wallpaper" (Settings, off by default): when on, the accent, glow and ring take the
 * wallpaper's colour (Material You) instead of the app's own; black, white and the cards stay Pulse.
 * Kept in its own small preferences file; [load] runs from the theme before any colour is read.
 */
object PulseAccent {
    private const val FILE = "pulse"
    private const val KEY = "wallpaper_accent"
    private var prefs: SharedPreferences? = null
    var enabled by mutableStateOf(false)
        private set
    private var dark by mutableStateOf<Color?>(null)
    private var light by mutableStateOf<Color?>(null)

    fun load(context: Context) {
        val p = prefs ?: context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).also {
            prefs = it
            enabled = it.getBoolean(KEY, false)
        }
        dark = runCatching { dynamicDarkColorScheme(context).primary }.getOrNull()
        light = runCatching { dynamicLightColorScheme(context).primary }.getOrNull()
        if (p.getBoolean(KEY, false) != enabled) enabled = p.getBoolean(KEY, false)
    }

    fun set(on: Boolean) {
        enabled = on
        prefs?.edit()?.putBoolean(KEY, on)?.apply()
    }

    /** The accent as a fill (and as text in dark mode). */
    fun fill(base: Color): Color = if (enabled) dark ?: base else base
    /** The accent as text or icons on light backgrounds. */
    fun ink(base: Color): Color = if (enabled) light ?: base else base
}
