package com.vknxworks.adctrl.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.adctrl.R
import com.vknxworks.adctrl.container
import com.vknxworks.adctrl.ui.nav.LocalNavigator
import com.vknxworks.adctrl.ui.nav.YouRoute
import com.vknxworks.adctrl.ui.theme.CtrlColors
import com.vknxworks.adctrl.ui.theme.CtrlShapes
import com.vknxworks.adctrl.ui.theme.Gutter

// ---------- Top bars ----------

/** Top bar for pushed screens: a 44dp round back button and the title. */
@Composable
fun ScreenTopBar(
    title: String,
    showBack: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val nav = LocalNavigator.current
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = Gutter, end = Gutter, top = 12.dp, bottom = 8.dp).heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            CtrlSquareButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), onClick = nav::back)
            Spacer(Modifier.width(14.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = textLines(1),
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        actions()
    }
}

/**
 * The top of a main tab, as in every Ctrl app: the app's name small and muted, the tab's name below it,
 * then any [trailing] actions and the profile picture on the right.
 */
@Composable
fun TabTitle(
    title: String,
    modifier: Modifier = Modifier,
    showProfile: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            CtrlWordmark()
            Text(title, style = MaterialTheme.typography.headlineMedium, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
        }
        trailing()
        if (showProfile) {
            Spacer(Modifier.width(4.dp))
            ProfileButton()
        }
    }
}

/**
 * The profile picture: a 44dp circle; tapping it opens the You page with servers, Settings and
 * About (there is no settings tab). Shows the first letter of the active server's name, or the series'
 * placeholder picture when it doesn't start with a letter, and a small accent square while connected.
 */
@Composable
fun ProfileButton() {
    val nav = LocalNavigator.current
    val c = LocalContext.current.container
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val connection by c.sessions.connection.collectAsStateWithLifecycle()
    val initial = active?.server?.initial
    val label = stringResource(R.string.you_title)
    val connected = connection.status != null && connection.error == null
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Surface(
            onClick = { nav.navigate(YouRoute) },
            shape = CtrlShapes.Avatar,
            color = CtrlColors.Raised,
            contentColor = CtrlColors.Text,
            border = ControlBorder,
            modifier = Modifier.size(44.dp).semantics { contentDescription = label },
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (initial.isNullOrBlank()) {
                    Icon(Icons.Outlined.AccountCircle, null, Modifier.size(22.dp))
                } else {
                    Text(initial.take(1).uppercase(), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (connected) {
            Box(
                Modifier.align(Alignment.BottomEnd).size(12.dp).clip(CtrlShapes.Dot)
                    .background(CtrlColors.Accent).border(2.dp, CtrlColors.Background, CtrlShapes.Dot),
            )
        }
    }
}

// ---------- Grouped lists (settings, account, detail pages) ----------

/**
 * A group of related rows (Ctrl Tonal): each row is its own rounded block, 3dp apart, with large outer
 * corners on the group and small inner ones between rows. An optional label sits above it.
 */
@Composable
fun Group(
    title: String? = null,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp)) {
        if (title != null) {
            CtrlLabel(title, Modifier.padding(start = 16.dp, bottom = 4.dp))
        }
        // The rows sit in one rounded block; each row cuts a 3dp gap with small rounded corners above
        // itself (the first one's is hidden), so they read as separate blocks.
        Surface(
            shape = GroupShape,
            color = CtrlColors.Surface,
            border = null,
            modifier = Modifier.fillMaxWidth(),
        ) {
            CompositionLocalProvider(LocalSegmented provides true) {
                Column(Modifier.hideFirstDivider(GroupGap), content = content)
            }
        }
        if (footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            )
        }
    }
}

@Composable
fun GroupRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = CtrlColors.Muted,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    showChevron: Boolean = false,
    subtitleMaxLines: Int = 12,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (LocalSegmented.current) Modifier.segmentGap() else Modifier.topDivider())
            .heightIn(min = 64.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            // Ctrl Tonal: row icons sit in a circle one tone up, in the accent.
            val tint = if (iconTint == CtrlColors.Muted) CtrlColors.AccentText else iconTint
            Box(Modifier.size(40.dp).clip(CtrlShapes.Avatar).background(CtrlColors.Raised), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(20.dp), tint = tint)
            }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = titleColor, maxLines = 12, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = subtitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else if (showChevron) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = CtrlColors.Muted)
        }
    }
}

@Composable
fun GroupSwitch(title: String, subtitle: String? = null, checked: Boolean, icon: ImageVector? = null, onChange: (Boolean) -> Unit) {
    // A switch's explanation is read before turning it on or off: never cut short (large text, long translations).
    GroupRow(title, subtitle, icon, subtitleMaxLines = Int.MAX_VALUE, onClick = { onChange(!checked) }) {
        CtrlSwitch(checked, onCheckedChange = onChange)
    }
}

/** A row showing the current value; tapping opens a sheet to pick another. */
@Composable
fun <T> GroupChoice(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    icon: ImageVector? = null,
    onPick: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second.orEmpty()
    GroupRow(title, current, icon, showChevron = true, onClick = { open = true })
    if (open) {
        ChoiceSheet(title, options, selected, onDismiss = { open = false }) { onPick(it); open = false }
    }
}

@Composable
fun <T> ChoiceSheet(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    onDismiss: () -> Unit,
    onPick: (T) -> Unit,
) {
    CtrlSheet(onDismissRequest = onDismiss) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
        LazyColumn(Modifier.navigationBarsPadding(), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(options, key = { it.second }) { (value, label) ->
                val isSel = value == selected
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(value) }.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (isSel) Icon(Icons.Outlined.Check, stringResource(R.string.selected), tint = CtrlColors.AccentText)
                }
            }
        }
    }
}

// ---------- Buttons ----------

/** The one main action on a screen: the strong Ctrl pill. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    CtrlButton(text, onClick, modifier, icon, enabled)
}

// ---------- Empty states ----------

/** Centred icon, title and explanation for a screen with nothing to show yet. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    // Scrolls when large text or a short window doesn't fit it all (it was cut off at the top and behind the tab
    // bar); inside a parent that already scrolls (unbounded height) it has no scrolling of its own.
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxSize()) {
    val minHeight = maxHeight
    val scroll = if (constraints.hasBoundedHeight) {
        Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).heightIn(min = minHeight)
    } else {
        Modifier
    }
    Column(
        Modifier.fillMaxWidth().then(scroll).padding(horizontal = 32.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(CtrlColors.Surface),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(30.dp), tint = CtrlColors.AccentText) }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            action()
        }
    }    }
}

// ---------- Segmented groups ----------

/** The outer corners of a group and the gap and inner corners between its rows. */
private val GroupShape = RoundedCornerShape(24.dp)
val GroupGap = 3.dp
private val GroupInner = 8.dp

/** True inside a [Group]: its rows draw the segment gap instead of a divider line. */
val LocalSegmented = compositionLocalOf { false }

/**
 * The gap above a row in a [Group]: a 3dp strip in the background tone, plus small rounded corners cut
 * into this row's top and the previous row's bottom, so rows look like separate rounded blocks.
 */
@Composable
fun Modifier.segmentGap(): Modifier {
    val bg = CtrlColors.Background
    return drawBehind {
        val g = GroupGap.toPx()
        val r = GroupInner.toPx()
        val w = size.width
        drawRect(bg, Offset.Zero, Size(w, g))
        fun corner(x: Float, y: Float, cx: Float, cy: Float) {
            val square = Path().apply { addRect(Rect(x, y, x + r, y + r)) }
            val circle = Path().apply { addOval(Rect(cx - r, cy - r, cx + r, cy + r)) }
            drawPath(Path.combine(PathOperation.Difference, square, circle), bg)
        }
        // This row's top corners.
        corner(0f, g, r, g + r)
        corner(w - r, g, w - r, g + r)
        // The previous row's bottom corners, just above the gap.
        corner(0f, -r, r, -r)
        corner(w - r, -r, w - r, -r)
    }
}
