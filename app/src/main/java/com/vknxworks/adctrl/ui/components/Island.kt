package com.vknxworks.adctrl.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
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

/** The fill of a card (Ctrl Tonal: the surface tone, solid). */
val glassFill: Color
    @Composable @ReadOnlyComposable get() = CtrlColors.Surface

/**
 * The fill of the frosted header and tab bar: the highest tone, see-through so the blur shows, or
 * solid with "Reduce transparency".
 */
val glassBarFill: Color
    @Composable @ReadOnlyComposable get() = if (PulseAccent.reduceTransparency) CtrlColors.Bar else CtrlColors.Bar.copy(alpha = 0.42f)

/** A faint top edge on frosted bars, so they read as a separate layer. */
val glassEdge: Color
    @Composable @ReadOnlyComposable get() = if (CtrlColors.current.isDark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.6f)

/**
 * A card (the name is from Ctrl Island): a solid rounded block in the surface tone (or [fill]),
 * clipped to [shape]. Put it before padding so the content sits inside.
 */
fun Modifier.glass(shape: Shape = IslandShapes.Island, fill: Color? = null): Modifier = composed {
    val f = fill ?: glassFill
    this.clip(shape).background(f, shape)
}

/**
 * How strongly frosted surfaces blur (Haze): the header and tab bar over the screen content.
 */
@Composable
fun frostStyle(fill: Color = glassBarFill): dev.chrisbanes.haze.HazeStyle =
    dev.chrisbanes.haze.HazeStyle(backgroundColor = CtrlColors.Background, tints = listOf(dev.chrisbanes.haze.HazeTint(fill)), blurRadius = 44.dp, noiseFactor = 0f)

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
