package com.vknxworks.adctrl.ui.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.composed
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.window.DialogProperties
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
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
    Text(stringResource(R.string.app_name), style = CtrlType.Wordmark, color = CtrlColors.Muted, modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** A section label: sentence case, semibold, muted. */
@Composable
fun CtrlLabel(text: String, modifier: Modifier = Modifier, color: Color = CtrlColors.Muted) {
    Text(text, style = CtrlType.Label, color = color, modifier = modifier, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
}

/** An 8dp round status dot. */
@Composable
fun CtrlDot(color: Color, modifier: Modifier = Modifier, size: Int = 8) {
    Box(modifier.size(size.dp).clip(CtrlShapes.Dot).background(color))
}

// ---------- Cards ----------

/** A card (Ctrl Tonal): a solid rounded block in the surface tone; pass [color] for another fill. */
@Composable
fun CtrlCard(
    modifier: Modifier = Modifier,
    border: BorderStroke? = CardBorder,
    color: Color = Color.Transparent,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    val fill = if (color == Color.Transparent) CtrlColors.Surface else color
    Surface(shape = CtrlShapes.Card, color = fill, contentColor = CtrlColors.Text, border = border, modifier = modifier) {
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
 * Kept for the app root: Ctrl Tonal has no glows, the root just shows the background tone (painted by
 * the root itself), so this adds nothing.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.pulseGlow(color: Color, dark: Boolean): Modifier = this

/**
 * What shows behind the status bar: the background tone, slightly see-through and fading out just below
 * the clock, so lists scroll softly under it. Put it last in the root Box.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun BoxScope.PulseStatusBar(glow: Color, dark: Boolean) {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    if (top <= 0.dp) return
    val fade = 14.dp
    val bg = MaterialTheme.colorScheme.background
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .height(top + fade)
            .drawBehind {
                val solid = top.toPx() / size.height
                drawRect(Brush.verticalGradient(0f to bg.copy(alpha = 0.94f), solid to bg.copy(alpha = 0.94f), 1f to bg.copy(alpha = 0f)))
            },
    )
}

/**
 * Hides the top divider of the first row in a card: every row draws a 1dp line above itself, and this
 * moves the content up by that line inside the card's clip, so lines only show between rows.
 */
fun Modifier.hideFirstDivider(line: Dp = 1.dp): Modifier = layout { measurable, constraints ->
    val line = line.roundToPx()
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
 * The Ctrl switch (Ctrl Tonal): a 52x32dp pill. On: the accent track with a 24dp knob carrying a tick.
 * Off: a quiet track with a smaller 16dp knob. The knob springs across and grows, and the phone ticks
 * (on) or clicks (off). Still a switch for TalkBack.
 */
@Composable
fun CtrlSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    val track by animateColorAsState(if (checked) CtrlColors.Fill else CtrlColors.SwitchOff, label = "switch-track")
    val knob by animateColorAsState(if (checked) CtrlColors.OnFill else CtrlColors.SwitchOffKnob, label = "switch-knob")
    val x by animateDpAsState(if (checked) 20.dp else 0.dp, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium), label = "switch-x")
    val knobSize by animateDpAsState(if (checked) 24.dp else 16.dp, animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium), label = "switch-size")
    val tick by animateFloatAsState(if (checked) 1f else 0f, animationSpec = tween(180), label = "switch-tick")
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
                .background(track)
                .padding(4.dp),
        ) {
            Box(Modifier.offset(x = x).size(24.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(knobSize).clip(CtrlShapes.Pill).background(knob), contentAlignment = Alignment.Center) {
                    if (tick > 0f) {
                        Icon(Icons.Rounded.Check, null, Modifier.size(14.dp).alpha(tick), tint = track)
                    }
                }
            }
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
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = textLines(1), textAlign = androidx.compose.ui.text.style.TextAlign.Center, overflow = TextOverflow.Ellipsis)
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
    // In a low window (a phone on its side) or with large text, icon, title and text scroll together: with large text the title alone left no room for the text.
    val low = text != null && with(LocalDensity.current) { fontScale >= 1.3f || LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            // Under each other when they don't fit beside each other. Material's own row lets a button of two lines touch the next.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), itemVerticalAlignment = Alignment.CenterVertically) {
                dismissButton?.invoke()
                confirmButton()
            }
        },
        modifier = if (low) modifier.padding(horizontal = 16.dp) else modifier,
        // Wider on a low screen: more of the text is in sight, and a button's words stay together.
        properties = DialogProperties(usePlatformDefaultWidth = !low),
        icon = icon.takeUnless { low },
        title = title.takeUnless { low },
        text = if (low) ({ AllScrolls(icon, title, text) }) else text,
        shape = CtrlShapes.Hero,
        containerColor = CtrlColors.Surface,
        iconContentColor = CtrlColors.AccentText,
        titleContentColor = CtrlColors.Text,
        textContentColor = CtrlColors.Muted,
        tonalElevation = 0.dp,
    )
}

@Composable
private fun AllScrolls(icon: (@Composable () -> Unit)?, title: (@Composable () -> Unit)?, text: (@Composable () -> Unit)?) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = if (icon != null) Alignment.CenterHorizontally else Alignment.Start) {
        icon?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.AccentText, it) }
        title?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) { ProvideTextStyle(MaterialTheme.typography.headlineSmall, it) } }
        // A part of the text that scrolls by itself needs a limit here. A list longer than this one scrolls by itself.
        Box(Modifier.heightIn(max = 4000.dp)) { text?.invoke() }
    }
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
        // Ctrl Tonal: sheets sit one tone above the cards.
        containerColor = CtrlColors.Raised,
        contentColor = CtrlColors.Text,
        tonalElevation = 0.dp,
    ) {
        // Rows in a sheet draw plain dividers, even when the sheet was opened from inside a group.
        CompositionLocalProvider(LocalSegmented provides false) {
            SheetBars()
            content()
        }
    }
}

/** A sheet is a window of its own, and Material sets the colour of its status bar letters only once: they follow a change between light and dark here. */
@Composable
internal fun SheetBars() {
    val view = androidx.compose.ui.platform.LocalView.current
    val dark = com.vknxworks.adctrl.ui.theme.LocalCtrlColors.current.isDark
    androidx.compose.runtime.SideEffect {
        (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { w ->
            androidx.core.view.WindowCompat.getInsetsController(w, view).run { isAppearanceLightStatusBars = !dark; isAppearanceLightNavigationBars = !dark }
        }
    }
}

/** Two more lines with large text, where a title of one line would end in dots. */
@Composable
internal fun textLines(normal: Int): Int = if (LocalDensity.current.fontScale >= 1.3f) normal + 2 else normal

// ---------- Bottom navigation ----------

/**
 * Space taken at the bottom of the screen by the floating tab bar. Scrolling screens add it to their
 * bottom content padding, so their last items can scroll clear of the bar.
 */
val LocalBottomClearance = compositionLocalOf { 0.dp }

data class TabItem(val label: String, val icon: ImageVector)

/**
 * The floating tab bar (Ctrl Tonal): a slim 60dp frosted pill, a little in from the screen edges, that
 * blurs whatever scrolls under it. Every tab shows its icon and a small name; the selected one sits on a
 * soft pill of the accent that grows in from the centre.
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
    val blur = if (haze != null && !solid) Modifier.hazeEffect(haze, style = frostStyle(fill)) else Modifier.background(fill)
    Box(modifier.fillMaxWidth().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .fillMaxWidth()
                .shadow(18.dp, shape, ambientColor = Color.Black.copy(alpha = 0.3f), spotColor = Color.Black.copy(alpha = 0.3f))
                .height(60.dp)
                .clip(shape)
                .then(blur)
                .border(1.dp, glassEdge, shape)
                .padding(horizontal = 6.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
            val tabScale = if (fontScale > 1.3f) 1.3f / fontScale else 1f
            items.forEachIndexed { i, item ->
                val selected = i == selectedIndex
                val pill by animateDpAsState(if (selected) 48.dp else 24.dp, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow), label = "tab-pill")
                val pillAlpha by animateFloatAsState(if (selected) 1f else 0f, animationSpec = tween(200), label = "tab-pill-alpha")
                val ink by animateColorAsState(if (selected) CtrlColors.OnContainer else CtrlColors.Muted, label = "tab-ink")
                val label by animateColorAsState(if (selected) CtrlColors.Text else CtrlColors.Muted, label = "tab-label")
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(shape)
                        .selectable(
                            selected = selected,
                            onClick = {
                                if (!selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(i)
                            },
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(Modifier.size(width = 48.dp, height = 26.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(width = pill, height = 26.dp).alpha(pillAlpha).clip(shape).background(CtrlColors.Container))
                        Icon(item.icon, null, Modifier.size(19.dp), tint = ink)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        item.label,
                        // Tab names grow with the text size only up to 1.3x: the four tabs share one row, and a
                        // bigger name would be cut ("Requêt…") while the page itself already shows it large.
                        fontSize = (11f * tabScale).sp,
                        lineHeight = (13f * tabScale).sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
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
fun Modifier.pulseBackground(): Modifier = composed { background(MaterialTheme.colorScheme.background) }
