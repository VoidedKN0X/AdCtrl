package com.vknxworks.adctrl.ui.theme

import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.adctrl.R

/** One Ctrl / Pulse palette: [CtrlColors.Dark] ("Pulse") or [CtrlColors.Light] ("Pulse Light"). */
@Immutable
data class CtrlPalette(
    val isDark: Boolean,
    val background: Color,
    /** Cards, sheets, dialogs. */
    val surface: Color,
    val raised: Color,
    /** Card borders. */
    val outline: Color,
    /** Borders of controls (avatar, buttons, text fields, the tab bar). */
    val controlOutline: Color,
    val divider: Color,
    val text: Color,
    val muted: Color,
    /** Disabled and stopped states. */
    val disabled: Color,
    /** The accent as text or an icon on this background (the fill is always [CtrlColors.Accent]). */
    val accentText: Color,
    val error: Color,
    val onError: Color,
    val warn: Color,
    /** Progress bar track and fill. */
    val track: Color,
    val trackFill: Color,
    val switchOffTrack: Color,
    val switchOffKnob: Color,
    val pinEmpty: Color,
    /** Bluish highlight for hosts-style rules and rewrites. */
    val info: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    /** The strong fill of main buttons, the selected tab and selected chips (white in dark mode, near-black in light). */
    val strong: Color,
    val onStrong: Color,
    /** The soft accent glow behind the top of every screen. */
    val glow: Color,
    /** The floating tab bar's translucent fill. */
    val bar: Color,
)

/** The palette of the current theme (dark or light, following the device). */
val LocalCtrlColors = staticCompositionLocalOf { CtrlColors.Dark }

/**
 * Ctrl / Pulse: the shared look of the Ctrl series, dark or light following the device. Black (or soft
 * white) background with one glow in the app's colour, borderless cards, a glowing ring as the hero, and
 * white (or black) pills for main actions and the selected tab. The accent is defined once here: [Accent]
 * is the fill (switches, PIN cells, the ring) with [OnAccent] on top, in both themes; [AccentBright] is the
 * light end of the ring's gradient; [AccentText] is the accent as text or icon, darker in light mode.
 * Everything else reads the current palette from [LocalCtrlColors].
 */
object CtrlColors {
    /** The one accent colour. */
    val Accent: Color get() = PulseAccent.fill(Color(0xFF34D399))
    /** The light end of the ring gradient and glows. */
    val AccentBright: Color get() = if (PulseAccent.enabled) lerp(Accent, Color.White, 0.45f) else Color(0xFFA7F3D0)
    /** Text and icons on top of the accent, in both themes. */
    val OnAccent = Color(0xFF03140D)
    /** The accent as text or icons on light backgrounds (#34D399 is too pale on white). */
    private val AccentInk: Color get() = PulseAccent.ink(Color(0xFF0B7A5C))

    val Dark get() = CtrlPalette(
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF111215),
        raised = Color(0xFF1A1B1F),
        outline = Color(0xFF1C1D22),
        controlOutline = Color(0xFF26272D),
        divider = Color(0xFF1C1D22),
        text = Color(0xFFF4F5F7),
        muted = Color(0xFF8E929B),
        disabled = Color(0xFF7A7E87),
        accentText = PulseAccent.fill(Color(0xFF6EE7B7)),
        error = Color(0xFFFB7185),
        onError = Color(0xFF000000),
        warn = Color(0xFFFBBF24),
        track = Color(0xFF1F2025),
        trackFill = PulseAccent.fill(Color(0xFF6EE7B7)),
        switchOffTrack = Color(0xFF26272D),
        switchOffKnob = Color(0xFF8E929B),
        pinEmpty = Color(0xFF2E2F35),
        info = Color(0xFF7DD3FC),
        errorContainer = Color(0xFF2A1218),
        onErrorContainer = Color(0xFFFFC9D2),
        strong = Color(0xFFF4F5F7),
        onStrong = Color(0xFF000000),
        glow = Accent,
        bar = Color(0xE61C1D22),
    )

    val Light get() = CtrlPalette(
        isDark = false,
        background = Color(0xFFF3F4F7),
        surface = Color(0xFFFFFFFF),
        raised = Color(0xFFE9EBEF),
        outline = Color(0xFFE6E8EC),
        controlOutline = Color(0xFFD9DCE2),
        divider = Color(0xFFECEEF1),
        text = Color(0xFF111216),
        muted = Color(0xFF5E626C),
        disabled = Color(0xFF747882),
        accentText = AccentInk,
        error = Color(0xFFD12B4A),
        onError = Color(0xFFFFFFFF),
        warn = Color(0xFF9A6200),
        track = Color(0xFFE3E6EA),
        trackFill = AccentInk,
        switchOffTrack = Color(0xFFDADDE3),
        switchOffKnob = Color(0xFF747882),
        pinEmpty = Color(0xFFCDD1D8),
        info = Color(0xFF1F63B0),
        errorContainer = Color(0xFFFCE4E8),
        onErrorContainer = Color(0xFF6B1022),
        strong = Color(0xFF111216),
        onStrong = Color(0xFFFFFFFF),
        glow = Accent,
        bar = Color(0xEBFFFFFF),
    )

    val current: CtrlPalette @Composable @ReadOnlyComposable get() = LocalCtrlColors.current

    val AccentText: Color @Composable @ReadOnlyComposable get() = current.accentText
    val Background: Color @Composable @ReadOnlyComposable get() = current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = current.surface
    val Raised: Color @Composable @ReadOnlyComposable get() = current.raised
    val Outline: Color @Composable @ReadOnlyComposable get() = current.outline
    val ControlOutline: Color @Composable @ReadOnlyComposable get() = current.controlOutline
    val Divider: Color @Composable @ReadOnlyComposable get() = current.divider
    val Text: Color @Composable @ReadOnlyComposable get() = current.text
    val Muted: Color @Composable @ReadOnlyComposable get() = current.muted
    val Disabled: Color @Composable @ReadOnlyComposable get() = current.disabled
    val Error: Color @Composable @ReadOnlyComposable get() = current.error
    val Warn: Color @Composable @ReadOnlyComposable get() = current.warn
    val Track: Color @Composable @ReadOnlyComposable get() = current.track
    val TrackFill: Color @Composable @ReadOnlyComposable get() = current.trackFill
    val SwitchOff: Color @Composable @ReadOnlyComposable get() = current.switchOffTrack
    val SwitchOffKnob: Color @Composable @ReadOnlyComposable get() = current.switchOffKnob
    val PinEmpty: Color @Composable @ReadOnlyComposable get() = current.pinEmpty
    val Strong: Color @Composable @ReadOnlyComposable get() = current.strong
    val OnStrong: Color @Composable @ReadOnlyComposable get() = current.onStrong
    val Glow: Color @Composable @ReadOnlyComposable get() = current.glow
    val Bar: Color @Composable @ReadOnlyComposable get() = current.bar
}

/** Corner radii of the series. */
object CtrlShapes {
    val Card = RoundedCornerShape(22.dp)
    val Hero = RoundedCornerShape(30.dp)
    /** Text fields. */
    val Control = RoundedCornerShape(16.dp)
    /** Buttons, chips, the tab bar and its selected tab. */
    val Pill = RoundedCornerShape(percent = 50)
    val Avatar = RoundedCornerShape(percent = 50)
    val Badge = RoundedCornerShape(10.dp)
    val Dot = RoundedCornerShape(percent = 50)
}

private fun scheme(p: CtrlPalette): ColorScheme {
    // Material's primary is used for text-like accents (text buttons, radio buttons, spinners, the time
    // picker), so it is the accent text colour; the Ctrl components fill with CtrlColors.Accent themselves.
    val primary = p.accentText
    val onPrimary = if (p.isDark) CtrlColors.OnAccent else Color.White
    return (if (p.isDark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = CtrlColors.Accent,
        onPrimaryContainer = CtrlColors.OnAccent,
        // Snackbar actions sit on the inverse surface: the dark theme's inverse is light, so it needs the deep accent.
        inversePrimary = if (p.isDark) CtrlColors.Light.accentText else CtrlColors.Accent,
        secondary = p.text,
        onSecondary = p.background,
        secondaryContainer = p.raised,
        onSecondaryContainer = p.text,
        tertiary = p.info,
        onTertiary = p.background,
        tertiaryContainer = p.raised,
        onTertiaryContainer = p.text,
        background = p.background,
        onBackground = p.text,
        surface = p.background,
        onSurface = p.text,
        surfaceVariant = p.raised,
        onSurfaceVariant = p.muted,
        surfaceTint = Color.Transparent,
        surfaceBright = p.surface,
        surfaceDim = p.background,
        surfaceContainerLowest = p.background,
        surfaceContainerLow = p.surface,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surface,
        surfaceContainerHighest = p.raised,
        inverseSurface = p.text,
        inverseOnSurface = p.background,
        outline = p.controlOutline,
        outlineVariant = p.divider,
        error = p.error,
        onError = p.onError,
        errorContainer = p.errorContainer,
        onErrorContainer = p.onErrorContainer,
        scrim = Color.Black,
    )
}

private val DarkScheme get() = scheme(CtrlColors.Dark)
private val LightScheme get() = scheme(CtrlColors.Light)

/** Instrument Sans: all UI text, headings and numbers. */
val InstrumentSans = FontFamily(
    Font(R.font.instrument_sans_regular, FontWeight.Normal),
    Font(R.font.instrument_sans_medium, FontWeight.Medium),
    Font(R.font.instrument_sans_semibold, FontWeight.SemiBold),
    Font(R.font.instrument_sans_bold, FontWeight.Bold),
)

/** Tabular figures, so numbers that change don't jump around. */
private const val TNUM = "tnum"

/** JetBrains Mono: only for code-like text the user types or reads exactly (rules, upstreams, IDs). */
val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
)

private fun style(size: Int, line: Int, weight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = InstrumentSans,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.em,
)

private val AppTypography = Typography(
    displayLarge = style(56, 58, 600, -0.045),
    displayMedium = style(44, 48, 600, -0.04),
    displaySmall = style(36, 40, 600, -0.035),
    headlineLarge = style(30, 36, 600, -0.02),
    headlineMedium = style(26, 32, 600, -0.015),
    headlineSmall = style(22, 28, 600, -0.01),
    titleLarge = style(20, 26, 600, -0.01),
    titleMedium = style(17, 24, 600),
    titleSmall = style(15, 20, 600),
    bodyLarge = style(16, 23, 400),
    bodyMedium = style(14, 20, 400),
    bodySmall = style(13, 18, 400),
    labelLarge = style(15, 20, 600),
    labelMedium = style(13, 16, 500),
    labelSmall = style(12, 15, 500),
)

/** The styles that Material's type scale has no slot for. */
object CtrlType {
    /** Section headers: sentence case, 15sp semibold (colour set by the caller, muted by default). */
    val Label = TextStyle(fontFamily = InstrumentSans, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
    /** The app name above each tab's title. */
    val Wordmark = TextStyle(fontFamily = InstrumentSans, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
    /** Small data readouts: times, IDs, counts in lists. */
    val Data = TextStyle(fontFamily = InstrumentSans, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, fontFeatureSettings = TNUM)
    /** Trailing status words and numbers in lists. */
    val Status = TextStyle(fontFamily = InstrumentSans, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = TNUM)
    /** The big number inside the hero ring. */
    val Hero = TextStyle(fontFamily = InstrumentSans, fontSize = 72.sp, lineHeight = 72.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.045).em, fontFeatureSettings = TNUM)
    /** Numbers in the metric cards. */
    val Metric = TextStyle(fontFamily = InstrumentSans, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.02).em, fontFeatureSettings = TNUM)
    /** PIN pad digits. */
    val Key = TextStyle(fontFamily = InstrumentSans, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = TNUM)
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(9.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

/** Horizontal page margin used everywhere. */
val Gutter = 20.dp

/**
 * Ctrl / Pulse follows the device: dark when the phone is in dark mode, light otherwise. There is no
 * theme choice in the app and no wallpaper (dynamic) colours.
 */
@Composable
fun AdCtrlTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val pulseContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.remember(pulseContext.resources.configuration) { PulseAccent.load(pulseContext); 0 }
    val palette = if (dark) CtrlColors.Dark else CtrlColors.Light
    CompositionLocalProvider(LocalCtrlColors provides palette) {
        MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, typography = AppTypography, shapes = AppShapes, content = content)
    }
}

/** Health colours for status icons, dots and the attention list, for the current theme. */
object Health {
    val ok: Color @Composable @ReadOnlyComposable get() = CtrlColors.AccentText
    val warn: Color @Composable @ReadOnlyComposable get() = CtrlColors.Warn
    val critical: Color @Composable @ReadOnlyComposable get() = CtrlColors.Error
    val idle: Color @Composable @ReadOnlyComposable get() = CtrlColors.Disabled
}
