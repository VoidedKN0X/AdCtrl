package com.vknxworks.adctrl.ui.components

import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.composed
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.vknxworks.adctrl.R
import com.vknxworks.adctrl.container
import com.vknxworks.adctrl.ui.lock.LocalOverLock
import com.vknxworks.adctrl.ui.lock.findActivity
import com.vknxworks.adctrl.ui.lock.lockCovering
import com.vknxworks.adctrl.ui.theme.CtrlColors
import com.vknxworks.adctrl.ui.theme.CtrlShapes
import com.vknxworks.adctrl.ui.theme.CtrlType
import com.vknxworks.adctrl.ui.theme.PulseAccent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

// Ctrl / Pulse components shared by every screen: cards, the hero ring, the floating tab bar,
// the switch, buttons, text fields, dialogs and sheets.

/** Pulse cards have no border (depth comes from the fill); kept as a value so callers don't change. */
val CardBorder: BorderStroke? @Composable @ReadOnlyComposable get() = null

/** Pulse controls have no border either. */
val ControlBorder: BorderStroke? @Composable @ReadOnlyComposable get() = null

// ---------- Type helpers ----------

/** The app's name, small and muted above each tab's title. */
@Composable
fun CtrlWordmark(modifier: Modifier = Modifier) {
    Text(stringResource(R.string.app_name), style = CtrlType.Wordmark, color = CtrlColors.Muted, modifier = modifier, maxLines = 1)
}

/** A section label: sentence case, semibold, muted. */
@Composable
fun CtrlLabel(text: String, modifier: Modifier = Modifier, color: Color = CtrlColors.Muted) {
    Text(text, style = CtrlType.Label, color = color, modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** An 8dp round status dot. */
@Composable
fun CtrlDot(color: Color, modifier: Modifier = Modifier, size: Int = 8) {
    Box(modifier.size(size.dp).clip(CtrlShapes.Dot).background(color))
}

// ---------- Cards ----------

/** A card (Ctrl Island): a glass island by default; pass [color] for a solid fill instead. */
@Composable
fun CtrlCard(
    modifier: Modifier = Modifier,
    border: BorderStroke? = CardBorder,
    color: Color = Color.Transparent,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    val look = if (color == Color.Transparent) Modifier.glass() else Modifier
    Surface(shape = IslandShapes.Island, color = if (color == Color.Transparent) Color.Transparent else color, contentColor = CtrlColors.Text, border = border, modifier = modifier.then(look)) {
        Column(Modifier.padding(contentPadding), verticalArrangement = verticalArrangement, content = content)
    }
}

/**
 * The Pulse hero: one glowing ring showing [fraction] (0..1) in the accent gradient, with [content]
 * (usually a big number and a label) centred inside. A blurred copy of the ring underneath gives it a soft glow.
 */
@Composable
fun CtrlHeroRing(
    fraction: Float,
    modifier: Modifier = Modifier,
    size: Dp = 236.dp,
    stroke: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sweep by animateFloatAsState(fraction.coerceIn(0f, 1f) * 360f, animationSpec = tween(900), label = "ring")
    val dark = CtrlColors.current.isDark
    // The ring's track sits just above the background, so it reads as a groove rather than a border.
    val track = if (dark) Color(0xFF16171B) else Color(0xFFE6E8EC)
    val brush = Brush.sweepGradient(0f to CtrlColors.Accent, 0.5f to CtrlColors.AccentBright, 1f to CtrlColors.Accent)
    fun DrawScope.arc(paint: Brush, alpha: Float = 1f) {
        val w = stroke.toPx()
        val inset = w / 2 + 8.dp.toPx()
        val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
        rotate(-90f) { drawArc(paint, 0f, sweep, false, Offset(inset, inset), arcSize, alpha = alpha, style = Stroke(w, cap = StrokeCap.Round)) }
    }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        // Glow: a blurred copy of the ring underneath (RenderEffect blur, Android 12 and up).
        if (sweep > 0f) {
            Canvas(Modifier.matchParentSize().blur(14.dp, BlurredEdgeTreatment.Unbounded)) {
                arc(brush, alpha = if (dark) 0.55f else 0.35f)
            }
        }
        Canvas(Modifier.matchParentSize()) {
            val w = stroke.toPx()
            val inset = w / 2 + 8.dp.toPx()
            drawArc(track, 0f, 360f, false, Offset(inset, inset), Size(this.size.width - inset * 2, this.size.height - inset * 2), style = Stroke(w))
            if (sweep > 0f) arc(brush)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = stroke * 2), content = content)
    }
}

/**
 * The Island glows behind a full-window element (the app root). [color] is the main hue; the second
 * hue is [CtrlColors.Accent2]. Elements that don't fill the window use [pulseBackground] instead.
 */
fun Modifier.pulseGlow(color: Color, dark: Boolean): Modifier = composed {
    val b = CtrlColors.Accent2
    val bg = MaterialTheme.colorScheme.background
    drawBehind { islandBackdrop(bg, color, b, dark, Offset.Zero, Size.Zero) }
}

/**
 * What shows behind the status bar: the screen's background with the same accent glow as [pulseGlow],
 * slightly see-through and fading out just below the clock, so the top of the screen follows the theme
 * instead of a flat black (or white) strip, and lists scroll softly under it. Put it last in the root Box.
 */
@Composable
fun BoxScope.PulseStatusBar(glow: Color, dark: Boolean) {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    if (top <= 0.dp) return
    val fade = 18.dp
    val bg = MaterialTheme.colorScheme.background
    val b = CtrlColors.Accent2
    var window by remember { mutableStateOf(Size.Zero) }
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .height(top + fade)
            .onGloballyPositioned {
                val s = it.findRootCoordinates().size
                window = Size(s.width.toFloat(), s.height.toFloat())
            }
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawBehind {
                islandBackdrop(bg.copy(alpha = 0.92f), glow, b, dark, Offset.Zero, window)
                // Solid under the status bar, then a soft fade into the screen.
                val solid = top.toPx() / size.height
                drawRect(
                    Brush.verticalGradient(0f to Color.Black, solid to Color.Black, 1f to Color.Transparent),
                    blendMode = BlendMode.DstIn,
                )
            },
    )
}

/**
 * Hides the top divider of the first row in a card: every row draws a 1dp line above itself, and this
 * moves the content up by that line inside the card's clip, so lines only show between rows.
 */
fun Modifier.hideFirstDivider(): Modifier = layout { measurable, constraints ->
    val line = 1.dp.roundToPx()
    val p = measurable.measure(constraints)
    val h = (p.height - line).coerceAtLeast(0)
    layout(p.width, h) { p.place(0, -line) }
}

/** Draws the 1dp list divider above a row. */
@Composable
fun Modifier.topDivider(color: Color = if (CtrlColors.current.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f)): Modifier = drawBehind {
    drawRect(color, Offset.Zero, Size(size.width, 1.dp.toPx()))
}

/** An 8dp progress bar with round ends. */
@Composable
fun CtrlProgress(fraction: Float, modifier: Modifier = Modifier, color: Color = CtrlColors.TrackFill) {
    Box(modifier.fillMaxWidth().height(8.dp).clip(CtrlShapes.Pill).background(CtrlColors.Track)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().clip(CtrlShapes.Pill).background(color))
    }
}

// ---------- Controls ----------

/**
 * The Ctrl switch: a 52x32dp pill with a round 24dp knob. Accent track and dark knob when on,
 * grey when off. Still a switch for TalkBack.
 */
@Composable
fun CtrlSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    val track by animateColorAsState(if (checked) CtrlColors.Accent else CtrlColors.SwitchOff, label = "switch-track")
    val track2 by animateColorAsState(if (checked) CtrlColors.Accent2 else CtrlColors.SwitchOff, label = "switch-track2")
    val knob by animateColorAsState(if (checked) Color.White else CtrlColors.SwitchOffKnob, label = "switch-knob")
    val x by animateDpAsState(if (checked) 20.dp else 0.dp, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium), label = "switch-x")
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onValueChange = {
                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                onCheckedChange(it)
            },
        )
    } else {
        Modifier
    }
    Box(modifier.minimumInteractiveComponentSize().then(toggle), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .alpha(if (enabled) 1f else 0.4f)
                .size(width = 52.dp, height = 32.dp)
                .clip(CtrlShapes.Pill)
                .background(Brush.linearGradient(listOf(track, track2)))
                .padding(4.dp),
        ) {
            Box(Modifier.offset(x = x).size(24.dp).clip(CtrlShapes.Pill).background(knob))
        }
    }
}

/** The main action: a strong pill (white in dark mode, near-black in light), 56dp tall. */
@Composable
fun CtrlButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 56.dp),
        shape = CtrlShapes.Pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = CtrlColors.Strong,
            contentColor = CtrlColors.OnStrong,
            disabledContainerColor = CtrlColors.Raised,
            disabledContentColor = CtrlColors.Disabled,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** A secondary action: a raised pill without a border. */
@Composable
fun CtrlSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 44.dp),
        shape = CtrlShapes.Pill,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CtrlColors.Raised,
            contentColor = CtrlColors.Text,
            disabledContainerColor = CtrlColors.Raised,
            disabledContentColor = CtrlColors.Disabled,
        ),
        border = ControlBorder,
        content = content,
    )
}

/** A text-only action in the accent. */
@Composable
fun CtrlTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    TextButton(onClick = onClick, modifier = modifier, enabled = enabled, shape = CtrlShapes.Pill, content = content)
}

/** A 44dp round icon button with the same look as the profile picture (back, actions). */
@Composable
fun CtrlSquareButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = CtrlColors.Text,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CtrlShapes.Avatar,
        color = CtrlColors.Raised,
        contentColor = tint,
        border = ControlBorder,
        modifier = modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription, Modifier.size(20.dp).alpha(if (enabled) 1f else 0.4f))
        }
    }
}

/** A filter chip: a pill, strong fill when selected. */
@Composable
fun CtrlFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = modifier,
        shape = CtrlShapes.Pill,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = CtrlColors.Surface,
            labelColor = CtrlColors.Text,
            selectedContainerColor = CtrlColors.Strong,
            selectedLabelColor = CtrlColors.OnStrong,
            selectedLeadingIconColor = CtrlColors.OnStrong,
            selectedTrailingIconColor = CtrlColors.OnStrong,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color.Transparent,
            selectedBorderColor = Color.Transparent,
        ),
    )
}

/** A text field: surface fill, faint border, 16dp corners, accent border and cursor when focused. */
@Composable
fun CtrlTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        minLines = minLines,
        shape = CtrlShapes.Control,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CtrlColors.Surface,
            unfocusedContainerColor = CtrlColors.Surface,
            disabledContainerColor = CtrlColors.Surface,
            errorContainerColor = CtrlColors.Surface,
            focusedBorderColor = CtrlColors.AccentText,
            unfocusedBorderColor = CtrlColors.ControlOutline,
            disabledBorderColor = CtrlColors.Outline,
            cursorColor = CtrlColors.AccentText,
            focusedLabelColor = CtrlColors.AccentText,
            unfocusedLabelColor = CtrlColors.Muted,
            focusedLeadingIconColor = CtrlColors.Muted,
            unfocusedLeadingIconColor = CtrlColors.Muted,
            focusedTrailingIconColor = CtrlColors.Muted,
            unfocusedTrailingIconColor = CtrlColors.Muted,
            focusedPlaceholderColor = CtrlColors.Muted,
            unfocusedPlaceholderColor = CtrlColors.Muted,
        ),
    )
}

// ---------- Dialogs and sheets ----------

/**
 * Whether a dialog or sheet (each its own window) may be shown now. Not while the lock, PIN or "Confirm
 * changes" screen covers the app: a window would sit on top of it, readable and usable. It comes back
 * as it was once the app is unlocked. And never on an activity that is finishing or gone (the app being
 * closed or swiped away), where Android refuses a new window and the app would crash.
 */
@Composable
private fun windowAllowed(): Boolean {
    val context = LocalContext.current
    if (!LocalOverLock.current && lockCovering(context.container.vault)) return false
    val activity = context.findActivity() ?: return true
    return !activity.isFinishing && !activity.isDestroyed
}

/** A dialog: surface fill, 30dp corners. Same slots as Material's AlertDialog. */
@Composable
fun CtrlAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    if (!windowAllowed()) return
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier,
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = CtrlShapes.Hero,
        containerColor = CtrlColors.Surface,
        iconContentColor = CtrlColors.AccentText,
        titleContentColor = CtrlColors.Text,
        textContentColor = CtrlColors.Muted,
        tonalElevation = 0.dp,
    )
}

/** A bottom sheet: surface fill and 26dp top corners, no outline (the scrim separates it; a border modifier would be drawn before the sheet's offset). */
@Composable
fun CtrlSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!windowAllowed()) return
    val shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = shape,
        // A sheet is its own window, so nothing behind it can be blurred: a near-solid panel in the glass colours.
        containerColor = if (CtrlColors.current.isDark) Color(0xFF16171B) else Color(0xFFFAFAFC),
        contentColor = CtrlColors.Text,
        tonalElevation = 0.dp,
        content = content,
    )
}

// ---------- Bottom navigation ----------

/**
 * Space taken at the bottom of the screen by the floating tab bar. Scrolling screens add it to their
 * bottom content padding, so their last items can scroll clear of the bar.
 */
val LocalBottomClearance = compositionLocalOf { 0.dp }

data class TabItem(val label: String, val icon: ImageVector)

/**
 * The floating tab bar: a 60dp pill as wide as its tabs, centred, translucent with a soft shadow. The
 * selected tab is a strong pill (white in dark mode) with its icon and name; the others show only their icon.
 */
@Composable
fun CtrlBottomBar(
    items: List<TabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val shape = CtrlShapes.Pill
    val haze = LocalHaze.current
    val solid = PulseAccent.reduceTransparency
    val fill = glassBarFill
    // Real blur of what scrolls underneath (Haze), unless "Reduce transparency" is on.
    val blur = if (haze != null && !solid) {
        Modifier.hazeEffect(haze, style = HazeStyle(backgroundColor = CtrlColors.Background, tints = listOf(HazeTint(fill)), blurRadius = 24.dp, noiseFactor = 0f))
    } else {
        Modifier.background(fill)
    }
    Box(modifier.fillMaxWidth().padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .shadow(24.dp, shape, ambientColor = Color.Black.copy(alpha = 0.4f), spotColor = Color.Black.copy(alpha = 0.4f))
                .height(60.dp)
                .clip(shape)
                .then(blur)
                .border(1.dp, glassEdge, shape)
                .padding(horizontal = 6.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { i, item ->
                val selected = i == selectedIndex
                val select = Modifier.selectable(
                    selected = selected,
                    onClick = {
                        if (!selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(i)
                    },
                    role = Role.Tab,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                )
                if (selected) {
                    // Ctrl Island: the selected tab is a pill tinted with the two hues, its icon and name in the light accent.
                    val ink = if (CtrlColors.current.isDark) CtrlColors.AccentBright else CtrlColors.AccentText
                    Row(
                        Modifier
                            .height(48.dp)
                            .clip(shape)
                            .background(Brush.linearGradient(listOf(CtrlColors.Accent.copy(alpha = 0.26f), CtrlColors.Accent2.copy(alpha = 0.16f))))
                            .then(select)
                            .animateContentSize(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow))
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(item.icon, null, Modifier.size(20.dp), tint = ink)
                        Spacer(Modifier.width(8.dp))
                        Text(item.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ink, maxLines = 1)
                    }
                } else {
                    Box(Modifier.size(width = 52.dp, height = 48.dp).clip(shape).then(select), contentAlignment = Alignment.Center) {
                        Icon(item.icon, item.label, Modifier.size(22.dp), tint = CtrlColors.Muted)
                    }
                }
            }
        }
    }
}

/**
 * The screen background with the accent glow, placed against the whole window: any full-screen page,
 * scaffold, header or lock screen that used to paint the plain background paints this instead, so the
 * glow is the same everywhere and lines up with the root's, with no seams, while still hiding whatever
 * scrolls underneath.
 */
fun Modifier.pulseBackground(): Modifier = islandBackground()
