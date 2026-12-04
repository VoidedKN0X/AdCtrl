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
    /** Ctrl Tonal: the accent as a fill (switches, the selected tab, charts) and what sits on it. */
    val accent: Color,
    val onAccent: Color,
    /** A deeper block of the accent (the protection card, the selected tab's pill) and its text. */
    val accentContainer: Color,
    val onAccentContainer: Color,
    /** The second hue: the far end of charts and gradients. */
    val accent2: Color,
)

/** The palette of the current theme (dark or light, following the device). */
val LocalCtrlColors = staticCompositionLocalOf { CtrlColors.Dark }

/**
 * Ctrl Tonal: the shared look of the Ctrl series, dark or light following the device. Deep, near-black
 * tones taken from the wallpaper (or from the app's own colour), solid rounded cards one tone up, the
 * accent as a fill with its own text colour on top, and a frosted header and tab bar that blur what
 * scrolls under them. The palette is built in [palette]; components read it through the composable
 * getters ([Fill], [Container], [Surface] and so on). [Accent], [Accent2] and [AccentBright] are the
 * older non-composable accent values, kept for code outside composition.
 */
object CtrlColors {
    /** The one accent colour. */
    val Accent: Color get() = PulseAccent.fill(Color(0xFF34D399))
    /** Ctrl Island's second hue: the other glow and the far end of gradients. */
    val Accent2: Color get() = PulseAccent.second(Color(0xFF22D3EE))
    /** The light end of the ring gradient and glows. */
    val AccentBright: Color get() = if (PulseAccent.enabled) lerp(Accent, Color.White, 0.45f) else Color(0xFFA7F3D0)
    /** Text and icons on top of the accent, in both themes. */
    val OnAccent = Color(0xFF03140D)
    /** The accent as text or icons on light backgrounds (#34D399 is too pale on white). */
    private val AccentInk: Color get() = PulseAccent.ink(Color(0xFF0B7A5C))

    /** The app's own colour: the seed of every tone when wallpaper colours are off or unavailable. */
    private val Seed = Color(0xFF34D399)

    val Dark: CtrlPalette get() = palette(PulseAccent.tonal(Seed, true), true)

    val Light: CtrlPalette get() = palette(PulseAccent.tonal(Seed, false), false)

    /** Ctrl Tonal: every colour of a theme from its tones. */
    private fun palette(t: Tonal, dark: Boolean) = CtrlPalette(
        isDark = dark,
        background = t.background,
        surface = t.surface,
        raised = t.raised,
        outline = t.raised,
        controlOutline = t.highest,
        divider = t.raised,
        text = t.text,
        muted = t.muted,
        disabled = t.muted.copy(alpha = 0.7f),
        accentText = t.primary,
        error = if (dark) Color(0xFFFFB4AB) else Color(0xFFBA1A1A),
        onError = if (dark) Color(0xFF690005) else Color.White,
        warn = if (dark) Color(0xFFFBCB6B) else Color(0xFF8A5A00),
        track = t.raised,
        trackFill = t.primary,
        switchOffTrack = t.highest,
        switchOffKnob = t.muted,
        pinEmpty = t.highest,
        info = if (dark) Color(0xFF9CCAFF) else Color(0xFF1F63B0),
        errorContainer = if (dark) Color(0xFF93000A) else Color(0xFFFFDAD6),
        onErrorContainer = if (dark) Color(0xFFFFDAD6) else Color(0xFF410002),
        strong = t.primary,
        onStrong = t.onPrimary,
        glow = t.primary,
        bar = t.highest,
        accent = t.primary,
        onAccent = t.onPrimary,
        accentContainer = t.primaryContainer,
        onAccentContainer = t.onPrimaryContainer,
        accent2 = t.tertiary,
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
    val Fill: Color @Composable @ReadOnlyComposable get() = current.accent
    val OnFill: Color @Composable @ReadOnlyComposable get() = current.onAccent
    val Container: Color @Composable @ReadOnlyComposable get() = current.accentContainer
    val OnContainer: Color @Composable @ReadOnlyComposable get() = current.onAccentContainer
    val Second: Color @Composable @ReadOnlyComposable get() = current.accent2
}

/** Corner radii of the series. */
object CtrlShapes {
    val Card = RoundedCornerShape(28.dp)
    val Hero = RoundedCornerShape(32.dp)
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
    val onPrimary = p.onAccent
    return (if (p.isDark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = p.accentContainer,
        onPrimaryContainer = p.onAccentContainer,
        // Snackbar actions sit on the inverse surface: the dark theme's inverse is light, so it needs the deep accent.
        inversePrimary = if (p.isDark) CtrlColors.Light.accentText else CtrlColors.Dark.accentText,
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
        surfaceContainerHigh = p.raised,
        surfaceContainerHighest = p.controlOutline,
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

/** The phone's own system font (Roboto, or the manufacturer's): all UI text and headings. */
val SystemSans: FontFamily = FontFamily.Default

/** Tabular figures, so numbers that change don't jump around. */
private const val TNUM = "tnum"

/** JetBrains Mono: only for code-like text the user types or reads exactly (rules, upstreams, IDs). */
val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
)

private fun style(size: Int, line: Int, weight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = SystemSans,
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
    val Label = TextStyle(fontFamily = SystemSans, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
    /** The app name above each tab's title. */
    val Wordmark = TextStyle(fontFamily = SystemSans, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
    /** Small data readouts: times, IDs, counts in lists. */
    val Data = TextStyle(fontFamily = SystemSans, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, fontFeatureSettings = TNUM)
    /** Trailing status words and numbers in lists. */
    val Status = TextStyle(fontFamily = SystemSans, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = TNUM)
    /** The big number inside the hero ring. */
    val Hero = TextStyle(fontFamily = SystemSans, fontSize = 72.sp, lineHeight = 72.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.045).em, fontFeatureSettings = TNUM)
    /** Numbers in the metric cards. */
    val Metric = TextStyle(fontFamily = SystemSans, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.02).em, fontFeatureSettings = TNUM)
    /** PIN pad digits. */
    val Key = TextStyle(fontFamily = SystemSans, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = TNUM)
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Horizontal page margin used everywhere (Ctrl Tonal: 16dp, so cards run wide). */
val Gutter = 16.dp

/**
 * Ctrl Tonal follows the device: dark when the phone is in dark mode, light otherwise. The tones come
 * from the wallpaper unless "Colour from wallpaper" is turned off in Settings.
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
