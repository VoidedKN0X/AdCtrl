package com.vknxworks.adctrl.ui.components

import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.vknxworks.adctrl.ui.theme.CtrlColors
import com.vknxworks.adctrl.ui.theme.PulseAccent
import dev.chrisbanes.haze.HazeState

// Ctrl Island: the shared kit of the Island design. Kept free of AdCtrl's own code so it can move to a
// shared Ctrl UI library used by every app of the series.
//
// - The backdrop: true black (or the light background) with three soft glows in the app's two hues,
//   placed against the whole window so every screen lines up.
// - Glass: islands with a faint white fill, a hairline edge and a soft shine along the top. With
//   "Reduce transparency" on they become solid panels.
// - The live island: a black pill around the front camera that shows what's happening right now.

object IslandShapes {
    /** Cards, grouped lists and the hero. */
    val Island = RoundedCornerShape(28.dp)
    /** Small tiles and chips inside islands. */
    val Tile = RoundedCornerShape(12.dp)
}

/** The Haze state of the screen content, so the floating tab bar can blur what scrolls under it; null where nothing is blurred. */
val LocalHaze = staticCompositionLocalOf<HazeState?> { null }

/** The fill of a glass island (or the solid panel that replaces it with "Reduce transparency"). */
val glassFill: Color
    @Composable @ReadOnlyComposable get() {
        val dark = CtrlColors.current.isDark
        return when {
            PulseAccent.reduceTransparency -> if (dark) Color(0xFF141519) else Color.White
            dark -> Color.White.copy(alpha = 0.055f)
            else -> Color.White.copy(alpha = 0.66f)
        }
    }

/** The fill of floating bars: a little more solid than islands, so icons stay readable over any content. */
val glassBarFill: Color
    @Composable @ReadOnlyComposable get() {
        val dark = CtrlColors.current.isDark
        return when {
            PulseAccent.reduceTransparency -> if (dark) Color(0xFF1A1B20) else Color.White
            dark -> Color(0xFF1C1D22).copy(alpha = 0.62f)
            else -> Color.White.copy(alpha = 0.78f)
        }
    }

/** The hairline around glass. */
val glassEdge: Color
    @Composable @ReadOnlyComposable get() = if (CtrlColors.current.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

/**
 * A glass island: [glassFill], a 1dp hairline and a soft shine along the top edge, clipped to [shape].
 * Put it before padding so the content sits inside.
 */
fun Modifier.glass(shape: Shape = IslandShapes.Island, fill: Color? = null): Modifier = composed {
    val dark = CtrlColors.current.isDark
    val f = fill ?: glassFill
    val edge = glassEdge
    val shine = if (dark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.8f)
    val solid = PulseAccent.reduceTransparency
    this
        .clip(shape)
        .background(f, shape)
        .drawBehind {
            if (!solid) {
                val h = 28.dp.toPx().coerceAtMost(size.height)
                drawRect(Brush.verticalGradient(0f to shine, 1f to Color.Transparent, endY = h), size = Size(size.width, h))
            }
        }
        .border(1.dp, edge, shape)
}

/** A glass island holding a column of content, 18dp inside its edges. */
@Composable
fun IslandCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.glass().padding(contentPadding), verticalArrangement = verticalArrangement, content = content)
}

// ---------- Backdrop ----------

/** One soft round glow. */
private fun DrawScope.glowBlob(color: Color, alpha: Float, center: Offset, radius: Float) {
    if (radius <= 0f) return
    drawCircle(Brush.radialGradient(0f to color.copy(alpha = alpha), 1f to Color.Transparent, center = center, radius = radius), radius = radius, center = center)
}

/**
 * The Island backdrop: [bg], then three glows in the two hues placed against the window (top left in
 * [a], right in [b], a faint one at the bottom in [a]). [origin] is where this element sits in the window and
 * [window] the window's size, so pieces of the backdrop drawn by different elements line up without seams.
 */
fun DrawScope.islandBackdrop(bg: Color, a: Color, b: Color, dark: Boolean, origin: Offset, window: Size) {
    drawRect(bg)
    val w = if (window.width > 0f) window.width else size.width
    val h = if (window.height > 0f) window.height else size.height
    val k = if (dark) 1f else 0.5f
    clipRect {
        glowBlob(a, 0.40f * k, Offset(w * 0.30f, h * 0.10f) - origin, w * 0.66f)
        glowBlob(b, 0.22f * k, Offset(w * 0.88f, h * 0.38f) - origin, w * 0.52f)
        glowBlob(a, 0.12f * k, Offset(w * 0.60f, h * 1.00f) - origin, w * 0.62f)
    }
}

/** Paints the Island backdrop behind this element, lined up with the rest of the window. */
fun Modifier.islandBackground(): Modifier = composed {
    val bg = MaterialTheme.colorScheme.background
    val a = CtrlColors.Glow
    val b = CtrlColors.Accent2
    val dark = CtrlColors.current.isDark
    var origin by remember { mutableStateOf(Offset.Zero) }
    var window by remember { mutableStateOf(Size.Zero) }
    this
        .onGloballyPositioned {
            origin = it.positionInWindow()
            val s = it.findRootCoordinates().size
            window = Size(s.width.toFloat(), s.height.toFloat())
        }
        .drawBehind { islandBackdrop(bg, a, b, dark, origin, window) }
}

// ---------- Small pieces ----------

/** The round gradient dot at the start of the live island and status chips. */
@Composable
fun IslandOrb(color: Color, modifier: Modifier = Modifier, size: Int = 22, content: @Composable BoxScope.() -> Unit = {}) {
    val light = androidx.compose.ui.graphics.lerp(color, Color.White, 0.45f)
    Box(
        modifier.size(size.dp).clip(CircleShape).background(Brush.linearGradient(listOf(light, color))),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/**
 * A small sparkline: the area under [values] fades from the accent to nothing, the line runs from the
 * second hue to the light accent, and the last point gets a dot.
 */
@Composable
fun IslandSparkline(values: List<Double>, modifier: Modifier = Modifier) {
    if (values.size < 2) return
    val a = CtrlColors.Accent
    val b = CtrlColors.Accent2
    val bright = CtrlColors.AccentBright
    Canvas(modifier) {
        val max = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
        val pad = 5.dp.toPx()
        val step = size.width / (values.size - 1)
        val pts = values.mapIndexed { i, v -> Offset(i * step, pad + (size.height - pad * 2) * (1f - (v / max).toFloat())) }
        val line = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) {
                val p = pts[i - 1]
                val q = pts[i]
                val mx = (p.x + q.x) / 2
                cubicTo(mx, p.y, mx, q.y, q.x, q.y)
            }
        }
        val area = Path().apply {
            addPath(line)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(area, Brush.verticalGradient(0f to a.copy(alpha = 0.40f), 1f to Color.Transparent))
        drawPath(line, Brush.horizontalGradient(listOf(b, bright)), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(bright, 4.dp.toPx(), pts.last())
    }
}

// ---------- The live island ----------

/**
 * The live island: a black pill around the front camera (or at the top centre on phones without a
 * cutout) that grows to show what's happening while [visible]. The camera sits in the middle of the
 * pill: [leading] goes to its left and [trailing] to its right, each half the same width so the camera
 * stays centred, and nothing is ever drawn over the lens. Springs open and closed; tapping it runs
 * [onClick]. Put it last in a full-window Box so it draws over everything.
 */
@Composable
fun BoxScope.LiveIsland(
    visible: Boolean,
    onClick: () -> Unit,
    onClickLabel: String,
    glow: Color = CtrlColors.Glow,
    leading: @Composable RowScope.() -> Unit,
    trailing: @Composable RowScope.() -> Unit,
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val cutout = remember(view.width, view.height) { topCutout(view) }
    val camW = with(density) { (cutout?.width() ?: 0).toDp() }
    val camH = with(density) { (cutout?.height() ?: 0).toDp() }
    val height = maxOf(34.dp, camH + 10.dp)
    val gap = maxOf(16.dp, camW + 12.dp)
    Box(
        Modifier
            .align(Alignment.TopStart)
            .layout { m, c ->
                val p = m.measure(Constraints())
                val cx = cutout?.exactCenterX()?.toInt() ?: (c.maxWidth / 2)
                val cy = cutout?.exactCenterY()?.toInt() ?: (statusTop.roundToPx() / 2)
                layout(c.maxWidth, (cy + p.height / 2).coerceAtLeast(0)) { p.place(cx - p.width / 2, cy - p.height / 2) }
            },
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow), initialScale = 0.6f),
            exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) + scaleOut(spring(stiffness = Spring.StiffnessMedium), targetScale = 0.6f),
        ) {
            Row(
                Modifier
                    .height(height)
                    .drawBehind {
                        // A faint halo in the accent, so the black pill reads against the black backdrop.
                        val r = size.height / 2
                        val o = 3.dp.toPx()
                        drawRoundRect(glow.copy(alpha = 0.10f), Offset(-o, -o), Size(size.width + o * 2, size.height + o * 2), CornerRadius(r + o))
                    }
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, glow.copy(alpha = 0.22f), CircleShape)
                    .clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
                    .animateContentSize(spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow))
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Two equal halves around the camera keep the lens in the middle of the pill.
                Layout(
                    content = {
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically, content = leading)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, content = trailing)
                    },
                ) { measurables, _ ->
                    val loose = Constraints()
                    val l = measurables[0].measure(loose)
                    val t = measurables[1].measure(loose)
                    val half = maxOf(l.width, t.width, 64.dp.roundToPx())
                    val g = gap.roundToPx()
                    val h = maxOf(l.height, t.height)
                    layout(half * 2 + g, h) {
                        l.place(0, (h - l.height) / 2)
                        t.place(half * 2 + g - t.width, (h - t.height) / 2)
                    }
                }
            }
        }
    }
}

/** The camera cutout at the top of the screen, in window pixels; null when there is none. */
private fun topCutout(view: View): android.graphics.Rect? {
    val cut = view.rootWindowInsets?.displayCutout ?: return null
    return cut.boundingRects.firstOrNull { it.top <= cut.safeInsetTop && it.width() < view.width / 2 && !it.isEmpty }
}
