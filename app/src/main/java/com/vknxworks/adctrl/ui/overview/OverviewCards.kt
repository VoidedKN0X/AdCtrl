package com.vknxworks.adctrl.ui.overview

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import com.vknxworks.adctrl.ui.components.CtrlFilterChip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vknxworks.adctrl.ui.components.GroupRow
import com.vknxworks.adctrl.ui.components.Group
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.tween
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vknxworks.adctrl.R
import com.vknxworks.adctrl.data.api.Stats
import com.vknxworks.adctrl.data.api.TopEntry
import com.vknxworks.adctrl.data.overview.AttentionItem
import com.vknxworks.adctrl.data.overview.Severity
import com.vknxworks.adctrl.data.overview.StatsRange
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.adctrl.ui.components.CardBorder
import com.vknxworks.adctrl.ui.components.CtrlCard
import com.vknxworks.adctrl.ui.components.IslandShapes
import com.vknxworks.adctrl.ui.components.IslandSparkline
import com.vknxworks.adctrl.ui.components.glass
import com.vknxworks.adctrl.ui.components.CtrlHeroRing
import com.vknxworks.adctrl.ui.components.CtrlLabel
import com.vknxworks.adctrl.ui.components.CtrlProgress
import com.vknxworks.adctrl.ui.theme.CtrlColors
import com.vknxworks.adctrl.ui.theme.CtrlShapes
import com.vknxworks.adctrl.ui.theme.CtrlType
import com.vknxworks.adctrl.ui.components.ChartSeries
import com.vknxworks.adctrl.ui.components.LineChart
import com.vknxworks.adctrl.ui.components.formatCount
import com.vknxworks.adctrl.ui.components.formatCountdown
import com.vknxworks.adctrl.ui.components.formatMs
import com.vknxworks.adctrl.ui.components.percent
import com.vknxworks.adctrl.ui.components.textLines
import com.vknxworks.adctrl.ui.theme.Gutter
import com.vknxworks.adctrl.ui.theme.Health

/** A section with a label above it, like the settings groups; no box (Pulse). */
@Composable
fun OverviewCard(title: String?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 6.dp)) {
        if (title != null) {
            CtrlLabel(title, Modifier.padding(start = 16.dp, bottom = 4.dp))
        }
        // Ctrl Tonal: the content sits in a solid rounded card one tone above the background.
        Surface(shape = CtrlShapes.Card, color = CtrlColors.Surface, border = null, modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

// ---------- Attention ----------

@Composable
fun AttentionCard(items: List<AttentionItem>, now: Long) {
    OverviewCard(stringResource(R.string.attention_title)) {
        Column(Modifier.padding(vertical = 4.dp)) {
            items.forEachIndexed { i, item ->
                if (i > 0) HorizontalDivider(color = CtrlColors.Outline)
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.Top) {
                    SeverityIcon(item.severity)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(attentionTitle(item, now), style = MaterialTheme.typography.bodyLarge)
                        attentionDetail(item)?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun attentionTitle(item: AttentionItem, now: Long): String = when (item) {
    AttentionItem.ProtectionOff -> stringResource(R.string.att_protection_off)
    is AttentionItem.Paused -> stringResource(R.string.att_paused, formatCountdown(item.until - now))
    AttentionItem.FilteringOff -> stringResource(R.string.att_filtering_off)
    is AttentionItem.ListsNotUpdating -> pluralStringResource(R.plurals.att_lists_failing, item.lists.size, item.lists.size)
    is AttentionItem.UpdateAvailable -> stringResource(R.string.att_update, item.version)
    AttentionItem.StatsOff -> stringResource(R.string.att_stats_off)
}

@Composable
private fun attentionDetail(item: AttentionItem): String? = when (item) {
    AttentionItem.ProtectionOff -> stringResource(R.string.att_protection_off_detail)
    is AttentionItem.ListsNotUpdating -> stringResource(R.string.att_lists_failing_detail, item.lists.take(5).joinToString(", ") { it.name.ifBlank { it.url } })
    is AttentionItem.UpdateAvailable -> stringResource(if (item.canAutoupdate) R.string.att_update_detail else R.string.att_update_manual)
    AttentionItem.FilteringOff -> stringResource(R.string.att_filtering_off_detail)
    AttentionItem.StatsOff -> stringResource(R.string.att_stats_off_detail)
    is AttentionItem.Paused -> null
}

/** Severity icons differ in shape as well as colour, and carry a label for screen readers. */
@Composable
private fun SeverityIcon(severity: Severity) {
    val (icon, tint, label) = when (severity) {
        Severity.CRITICAL -> Triple(Icons.Outlined.Error, Health.critical, R.string.sev_critical)
        Severity.WARNING -> Triple(Icons.Outlined.Warning, Health.warn, R.string.sev_warning)
        Severity.INFO -> Triple(Icons.Outlined.Info, CtrlColors.Muted, R.string.sev_info)
    }
    Icon(icon, stringResource(label), Modifier.size(20.dp), tint = tint)
}

// ---------- Range ----------

@Composable
fun RangeChips(available: List<StatsRange>, selected: StatsRange, wholeRetentionLabel: String?, onPick: (StatsRange) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (available.isEmpty() && wholeRetentionLabel != null) {
            CtrlFilterChip(selected = true, onClick = {}, label = { Text(wholeRetentionLabel) })
        }
        available.forEach { r ->
            CtrlFilterChip(selected = r == selected, onClick = { onPick(r) }, label = { Text(stringResource(rangeLabel(r))) })
        }
    }
}

fun rangeLabel(r: StatsRange): Int = when (r) {
    StatsRange.DAY -> R.string.range_24h
    StatsRange.WEEK -> R.string.range_7d
    StatsRange.MONTH -> R.string.range_30d
    StatsRange.QUARTER -> R.string.range_90d
}

// ---------- Numbers ----------

/**
 * The Ctrl Tonal hero: a rounded card with the share of queries blocked by filters as one big, light
 * number (one decimal), "x of y queries" under it, a small state chip, and a chart of blocked queries
 * over the period that draws itself in, from the accent into the second hue, with tick marks along the
 * bottom and a softly pulsing dot at "now".
 */
@Composable
fun BlockedHeroCard(stats: Stats, rangeLabel: String?, protection: ProtectionState) {
    val total = stats.numDnsQueries
    val blocked = stats.numBlockedFiltering
    val share = if (total > 0) blocked.toDouble() * 100 / total else 0.0
    // The number counts up to its value when it first shows or changes.
    val shown by animateFloatAsState(share.toFloat(), animationSpec = tween(900, easing = FastOutSlowInEasing), label = "hero-share")
    val number = String.format(java.util.Locale.getDefault(), "%.1f", shown)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter, vertical = 6.dp)
            .clip(CtrlShapes.Hero)
            .background(CtrlColors.Surface)
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                listOfNotNull(stringResource(R.string.hero_blocked), rangeLabel).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = CtrlColors.Muted,
                // More lines at large text or in a longer language rather than a cut caption.
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            ProtectionChip(protection)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(number, style = CtrlType.Hero.copy(fontSize = 76.sp, lineHeight = 78.sp, fontWeight = FontWeight.Light, letterSpacing = (-0.035).em), color = CtrlColors.Text)
            Text("%", style = CtrlType.Hero.copy(fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.em), color = CtrlColors.Muted, modifier = Modifier.padding(bottom = 10.dp, start = 4.dp))
        }
        Text(
            stringResource(R.string.hero_blocked_of, formatCount(blocked), formatCount(total)).replace('\n', ' '),
            style = MaterialTheme.typography.bodyMedium,
            color = CtrlColors.Muted,
        )
        val points = stats.blockedFiltering.map { it.toDouble() }
        if (points.size >= 2) {
            Spacer(Modifier.height(14.dp))
            TonalChart(points, Modifier.fillMaxWidth().height(112.dp))
        } else {
            Spacer(Modifier.height(4.dp))
        }
    }
}

/**
 * The hero's chart: a smooth line from the accent into the second hue over a soft fill, drawn in from the
 * left; a tick for every point along the bottom (taller every sixth) and a pulsing dot on the last point.
 */
@Composable
private fun TonalChart(values: List<Double>, modifier: Modifier = Modifier) {
    val a = CtrlColors.Fill
    val b = CtrlColors.Second
    val tick = CtrlColors.Muted.copy(alpha = 0.45f)
    // The chart draws itself in when it first shows. Only while that animation is running is it cut off:
    // if the animation never gets to run (the screen is set up before it's shown at app start, or the
    // app lock covers it), the chart is simply drawn whole instead of staying hidden.
    val reveal = remember(values.size) { Animatable(0f) }
    LaunchedEffect(values.size) { reveal.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }
    val pulse = rememberBriefPulse(periodMs = 1600)
    Box(modifier) {
    Canvas(Modifier.matchParentSize()) {
        val ticks = 12.dp.toPx()
        val h = size.height - ticks - 4.dp.toPx()
        val max = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
        val min = values.minOrNull() ?: 0.0
        val span = (max - min).takeIf { it > 0 } ?: 1.0
        val pad = 6.dp.toPx()
        val step = size.width / (values.size - 1)
        val pts = values.mapIndexed { i, v -> Offset(i * step, pad + (h - pad * 2) * (1f - ((v - min) / span).toFloat())) }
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
            lineTo(size.width, h)
            lineTo(0f, h)
            close()
        }
        val shown = if (reveal.isRunning) reveal.value else 1f
        clipRect(right = size.width * shown + 8.dp.toPx()) {
            drawPath(area, Brush.verticalGradient(0f to a.copy(alpha = 0.22f), 1f to Color.Transparent, endY = h))
            drawPath(line, Brush.horizontalGradient(listOf(a, b)), style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
        }
        // Tick marks: one per point, taller every sixth.
        val y0 = h + 4.dp.toPx()
        for (i in pts.indices) {
            val tall = i % 6 == 0 || i == pts.lastIndex
            drawLine(tick, Offset(pts[i].x, y0), Offset(pts[i].x, y0 + if (tall) ticks else ticks * 0.55f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
        }
        if (shown >= 1f) drawCircle(b, 5.dp.toPx(), pts.last())
    }
    // The pulsing ring at "now" is its own small layer: while it pulses only this layer is drawn again, never
    // the chart, and at rest nothing is drawn again at all.
    if (!reveal.isRunning) Canvas(Modifier.matchParentSize().graphicsLayer()) {
        val p = pulse.value
        if (p <= 0f) return@Canvas
        val ticks = 12.dp.toPx()
        val h = size.height - ticks - 4.dp.toPx()
        val max = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
        val min = values.minOrNull() ?: 0.0
        val span = (max - min).takeIf { it > 0 } ?: 1.0
        val pad = 6.dp.toPx()
        val last = Offset(size.width, pad + (h - pad * 2) * (1f - ((values.last() - min) / span).toFloat()))
        drawCircle(b.copy(alpha = 0.35f * (1f - p)), 5.dp.toPx() + 9.dp.toPx() * p, last)
    }
    }
}

/**
 * A pulse from 0 to 1 every [periodMs] that runs for [seconds] each time the screen appears or the app comes
 * back, then rests at 0. A pulse that never stops would redraw (and re-blur what lies over it) sixty times a
 * second for as long as the page is open, which costs battery for nothing new to see. Read its value while
 * drawing, not while composing.
 */
@Composable
private fun rememberBriefPulse(periodMs: Int, seconds: Int = 5): Animatable<Float, androidx.compose.animation.core.AnimationVector1D> {
    val anim = remember { Animatable(0f) }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
            try {
                repeat((seconds * 1000 / periodMs).coerceAtLeast(1)) {
                    anim.snapTo(0f)
                    anim.animateTo(1f, tween(periodMs, easing = LinearEasing))
                }
            } finally {
                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) { anim.snapTo(0f) }
            }
        }
    }
    return anim
}

/** The small state chip in the hero: "live" with a pulsing halo while protected, otherwise the state in its colour. */
@Composable
private fun ProtectionChip(state: ProtectionState) {
    val (label, tint) = when (state) {
        ProtectionState.On -> R.string.hero_live to CtrlColors.Fill
        is ProtectionState.Paused -> R.string.state_paused to Health.warn
        ProtectionState.Off -> R.string.state_off to Health.critical
        ProtectionState.Unknown -> R.string.state_waiting to Health.idle
    }
    // Breathes for a few seconds when the page appears, then rests (see rememberBriefPulse); drawn in its own layer.
    val halo = rememberBriefPulse(periodMs = 2400)
    Row(
        Modifier.height(28.dp).clip(CtrlShapes.Pill).background(CtrlColors.Raised).padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(15.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(15.dp).graphicsLayer()) {
                // 0.15 at rest, up to 0.45 and back once per period.
                val x = halo.value
                val alpha = if (state == ProtectionState.On) 0.15f + 0.30f * (1f - kotlin.math.abs(2f * x - 1f)).let { if (x <= 0f) 0f else it } else 0.2f
                drawCircle(tint.copy(alpha = alpha))
            }
            Box(Modifier.size(7.dp).clip(CtrlShapes.Pill).background(tint))
        }
        Spacer(Modifier.width(6.dp))
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = CtrlColors.Muted, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
    }
}

/** The other numbers (Ctrl Tonal): one segmented list, an icon in a circle on the left and the value on the right. */
@Composable
fun StatsGrid(stats: Stats) {
    val context = LocalContext.current
    val rows = listOf(
        Triple(Icons.Outlined.Search, stringResource(R.string.stat_queries), formatCount(stats.numDnsQueries)),
        Triple(Icons.Outlined.Bolt, stringResource(R.string.stat_avg_time), formatMs(context, stats.avgProcessingTime)),
        Triple(Icons.Outlined.BugReport, stringResource(R.string.stat_safebrowsing), formatCount(stats.numReplacedSafebrowsing)),
        Triple(Icons.Outlined.VisibilityOff, stringResource(R.string.stat_parental), formatCount(stats.numReplacedParental)),
        Triple(Icons.Outlined.Shield, stringResource(R.string.stat_safesearch), formatCount(stats.numReplacedSafesearch)),
    )
    Group {
        rows.forEach { (icon, label, value) ->
            GroupRow(label, icon = icon) {
                Text(value, style = CtrlType.Status.copy(fontSize = 17.sp), color = CtrlColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 17.sp, stepSize = 1.sp))
            }
        }
    }
}

/** Queries and blocked queries over time, one point per hour or day as AdGuard Home reports them. */
@Composable
fun QueriesChart(stats: Stats, now: Long) {
    val n = stats.dnsQueries.size
    if (n < 2) return
    val unit = stats.unitSeconds
    val lastStart = (now / 1000) / unit * unit
    val times = List(n) { i -> lastStart - (n - 1 - i) * unit }
    fun values(list: List<Long>): List<Double?> = List(n) { i -> list.getOrNull(i)?.toDouble() }
    OverviewCard(stringResource(R.string.chart_title)) {
        LineChart(
            times = times,
            series = listOf(
                ChartSeries(stringResource(R.string.chart_queries), values(stats.dnsQueries)),
                ChartSeries(stringResource(R.string.chart_blocked), values(stats.blockedFiltering)),
            ),
            format = { formatCount(it.toLong()) },
            modifier = Modifier.padding(16.dp),
        )
    }
}

// ---------- Top lists ----------

/** A top list: name, number and a bar relative to the first entry. */
@Composable
fun TopListCard(
    title: String,
    entries: List<TopEntry>,
    empty: String,
    format: (TopEntry) -> String,
    label: (TopEntry) -> String = { it.key },
    onClick: ((TopEntry) -> Unit)? = null,
) {
    OverviewCard(title) {
        Column(Modifier.padding(vertical = 6.dp)) {
            if (entries.isEmpty()) {
                Text(empty, style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted, modifier = Modifier.padding(16.dp))
            }
            val max = entries.maxOfOrNull { it.value }?.takeIf { it > 0 } ?: 1.0
            entries.forEachIndexed { i, e ->
                Column(
                    Modifier.fillMaxWidth()
                        .then(if (onClick != null) Modifier.clickable { onClick(e) } else Modifier)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text((i + 1).toString().padStart(2, '0'), style = CtrlType.Data, color = CtrlColors.Muted, modifier = Modifier.width(28.dp))
                        Text(label(e), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = textLines(1), overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(12.dp))
                        Text(format(e), style = CtrlType.Data, color = CtrlColors.Muted)
                    }
                    Spacer(Modifier.height(6.dp))
                    CtrlProgress((e.value / max).toFloat().coerceIn(0.02f, 1f), Modifier.padding(start = 28.dp), color = if (i == 0) CtrlColors.Accent else CtrlColors.TrackFill)
                }
            }
        }
    }
}

/** Upstreams with their number of responses and average response time. */
@Composable
fun UpstreamsCard(stats: Stats) {
    val context = LocalContext.current
    val responses = TopEntry.parse(stats.topUpstreamsResponses)
    val times = TopEntry.parse(stats.topUpstreamsAvgTime).associate { it.key to it.value }
    TopListCard(
        title = stringResource(R.string.top_upstreams),
        entries = responses.take(TOP_COUNT),
        empty = stringResource(R.string.top_empty),
        format = { e ->
            val t = times[e.key]
            if (t != null) context.getString(R.string.dot_pair, formatCount(e.value.toLong()), formatMs(context, t)) else formatCount(e.value.toLong())
        },
    )
}

const val TOP_COUNT = 10
