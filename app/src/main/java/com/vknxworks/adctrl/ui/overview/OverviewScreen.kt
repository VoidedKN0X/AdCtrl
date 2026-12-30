package com.vknxworks.adctrl.ui.overview

import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vknxworks.adctrl.ui.theme.EggKind
import com.vknxworks.adctrl.ui.theme.rememberEgg
import androidx.compose.foundation.lazy.rememberLazyListState
import com.vknxworks.adctrl.ui.theme.PulseAccent
import com.vknxworks.adctrl.ui.components.frostStyle
import androidx.compose.ui.unit.sp
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.HazeState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.adctrl.R
import com.vknxworks.adctrl.ShortcutAction
import com.vknxworks.adctrl.data.timed.ClientPause
import com.vknxworks.adctrl.data.timed.TimedWorker
import com.vknxworks.adctrl.container
import com.vknxworks.adctrl.ui.lock.lockCovering
import com.vknxworks.adctrl.data.api.AghError
import com.vknxworks.adctrl.data.api.AghVersion
import com.vknxworks.adctrl.data.api.QueryFilter
import com.vknxworks.adctrl.data.api.TopEntry
import com.vknxworks.adctrl.data.queries.QuerySearch
import com.vknxworks.adctrl.ui.nav.LocalNavigator
import com.vknxworks.adctrl.ui.nav.ClientRoute
import com.vknxworks.adctrl.ui.nav.QueriesRoute
import com.vknxworks.adctrl.data.overview.Attention
import com.vknxworks.adctrl.data.overview.PauseDuration
import com.vknxworks.adctrl.data.overview.StatsRange
import com.vknxworks.adctrl.ui.components.ConfirmDialog
import com.vknxworks.adctrl.ui.components.ConnectionBanner
import com.vknxworks.adctrl.ui.components.LocalBottomClearance
import com.vknxworks.adctrl.ui.components.PollWhileVisible
import com.vknxworks.adctrl.ui.components.StaleBanner
import com.vknxworks.adctrl.ui.components.ProfileButton
import com.vknxworks.adctrl.ui.theme.CtrlColors
import com.vknxworks.adctrl.ui.theme.CtrlType
import com.vknxworks.adctrl.ui.theme.Gutter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import com.vknxworks.adctrl.ui.components.errorMessage
import com.vknxworks.adctrl.ui.components.formatCount
import com.vknxworks.adctrl.ui.components.textLines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val POLL_MS = 30_000L

private enum class Pending { CLEAR_CACHE, UPDATE }

/** The only summary screen: protection first, then what needs attention, statistics and server info. */
@Composable
fun OverviewScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val state by c.overview.state.collectAsStateWithLifecycle()
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val connection by c.sessions.connection.collectAsStateWithLifecycle()
    val servers by c.sessions.servers.collectAsStateWithLifecycle()
    val server = active?.server
    val snap = state.snapshot.takeIf { it.serverId == server?.id }
    val readOnly = server?.readOnly == true

    var refreshing by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var pauseSheet by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<Pending?>(null) }
    val snackbar = remember { SnackbarHostState() }

    // The "Pause protection" launcher shortcut opens the pause menu here, after unlocking. Nothing
    // changes until a duration is picked, and "Confirm changes" still asks before it's sent.
    val shortcut by c.pendingShortcut.collectAsStateWithLifecycle()
    val covered = lockCovering(c.vault)
    LaunchedEffect(shortcut, covered) {
        if (shortcut != ShortcutAction.PAUSE || covered) return@LaunchedEffect
        c.pendingShortcut.value = null
        if (server != null && !readOnly) pauseSheet = true
    }

    PollWhileVisible(server?.id, POLL_MS) {
        c.overview.refresh()
        c.overview.state.value.error == null
    }

    // A one-second clock for the pause countdown; when it runs out, the status is fetched again.
    // Only while the screen is visible: in the background nobody sees the countdown, so the phone isn't woken
    // every second for it; back in front it starts again at the right time.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val clockOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(state.pausedUntil, clockOwner) {
        if (state.pausedUntil <= 0) return@LaunchedEffect
        clockOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            while (true) {
                now = System.currentTimeMillis()
                if (now >= state.pausedUntil) {
                    c.overview.refreshStatus()
                    break
                }
                delay(1_000)
            }
        }
    }

    val status = snap?.status
    val protection = when {
        status == null -> ProtectionState.Unknown
        status.protectionEnabled -> ProtectionState.On
        state.pausedUntil > now -> ProtectionState.Paused(state.pausedUntil - now)
        else -> ProtectionState.Off
    }
    val attention = remember(snap, state.pausedUntil, now / 1000) { snap?.let { Attention.compute(it, state.pausedUntil, now) }.orEmpty() }

    // Client pauses that have ended but are still in the custom rules (the phone was off, or AdCtrl was
    // locked with its passwords sealed when the job ran): removed now, as the user set up when pausing.
    val userRules = snap?.filtering?.userRules
    LaunchedEffect(server?.id, userRules) {
        val s = server ?: return@LaunchedEffect
        if (s.readOnly || userRules == null) return@LaunchedEffect
        if (ClientPause.find(userRules).none { it.untilMs <= System.currentTimeMillis() }) return@LaunchedEffect
        runCatching { TimedWorker.endClientPauses(c.sessions.timedClient(s)) }.onSuccess { next ->
            // None left: the password copy kept for the pause-end job goes, and so does a "couldn't end" notification.
            withContext(Dispatchers.IO) {
                com.vknxworks.adctrl.data.timed.PauseSecrets.afterPausesChanged(c.context, s.id, next)
                com.vknxworks.adctrl.data.timed.PauseStuck.cancel(c.context, s.id)
            }
            c.overview.refresh(force = false)
        }
    }

    /** Opens the Queries tab filtered by a domain or client from a top list. */
    fun openQueries(search: QuerySearch) {
        c.appScope.launch { c.queries.setSearch(search) }
        nav.tab(QueriesRoute)
    }

    fun report(e: Throwable) {
        scope.launch { snackbar.showSnackbar(errorMessage(context, e, server?.host.orEmpty())) }
    }

    fun changeProtection(pause: PauseDuration?, all: Boolean) {
        busy = true
        scope.launch {
            val result = c.overview.setProtection(pause, all)
            busy = false
            val failed = result.failed
            when {
                failed.size == 1 && !all -> report(failed.first().second)
                failed.isNotEmpty() -> snackbar.showSnackbar(
                    com.vknxworks.adctrl.ui.components.failedOnSome(context, R.string.protection_failed_some, failed),
                )
                all -> snackbar.showSnackbar(context.getString(if (pause == null) R.string.resumed_all else R.string.paused_all))
            }
        }
    }

    fun runAction(action: Pending) {
        busy = true
        scope.launch {
            try {
                when (action) {
                    Pending.CLEAR_CACHE -> {
                        c.overview.clearCache()
                        snackbar.showSnackbar(context.getString(R.string.cache_cleared))
                    }
                    Pending.UPDATE -> {
                        c.overview.startUpdate()
                        snackbar.showSnackbar(context.getString(R.string.update_started))
                    }
                }
            } catch (e: AghError) {
                report(e)
            } finally {
                busy = false
            }
        }
    }

    // Ctrl Tonal: the header is frosted and the cards scroll under it (Haze), unless "Reduce transparency" is on.
    val headerHaze = remember { HazeState() }
    val density = LocalDensity.current
    var headerHeight by remember { mutableStateOf(0.dp) }
    val pullState = rememberPullToRefreshState()
    val listState = rememberLazyListState()
    com.vknxworks.adctrl.ui.nav.ScrollToTopOnReselect(com.vknxworks.adctrl.ui.nav.OverviewRoute, listState)
    // Easter egg: opening the Overview at 04:04 in the morning.
    val egg404 = rememberEgg()
    val text404 = stringResource(R.string.egg_404)
    LaunchedEffect(Unit) {
        val now = java.time.LocalTime.now()
        if (now.hour == 4 && now.minute == 4) egg404.fire(text404, EggKind.Note)
    }
    Box(Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = {
                    refreshing = true
                    c.sessions.tryAgain()
                    scope.launch {
                        c.overview.refresh(force = true)
                        refreshing = false
                    }
                },
                state = pullState,
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullState,
                        isRefreshing = refreshing,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = headerHeight),
                    )
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                val statsVersion = status?.version?.let { AghVersion.parse(it) }
                val interval = snap?.statsConfig?.interval ?: 0
                val available = if (statsVersion?.statsRecent == true && interval > 0) StatsRange.entries.filter { it.ms <= interval } else emptyList()
                val days = (interval / 86_400_000L).toInt()
                val hours = (interval / 3_600_000L).toInt()
                val whole = when {
                    interval <= 0 -> null
                    days >= 1 -> pluralStringResource(R.plurals.range_last_days, days, days)
                    else -> pluralStringResource(R.plurals.range_last_hours, hours, hours)
                }
                val heroRange = if (available.isNotEmpty()) stringResource(rangeLabel(state.range)) else whole
                // The list keeps its place by item key, so when the hero card shows up after the first frame
                // (the saved Overview is still loading at app start) it would land above the visible part and
                // the screen would open scrolled past the chart. Open at the very top instead, once, as long
                // as nothing has been scrolled yet.
                val hasHero = snap?.stats != null
                LaunchedEffect(hasHero) {
                    if (hasHero && listState.firstVisibleItemIndex <= 1 && !listState.isScrollInProgress) listState.scrollToItem(0)
                }
                val scheduledPause = if (server != null && !readOnly && AghVersion.parse(server.version).protectionDuration) rememberScheduledPause(server.id) else null
                scheduledPause?.let { ScheduledPauseDialog(it, server?.name.orEmpty()) }
                LazyColumn(Modifier.fillMaxSize().hazeSource(headerHaze), state = listState, contentPadding = PaddingValues(top = headerHeight + 4.dp, bottom = LocalBottomClearance.current + 16.dp)) {
                    snap?.stats?.let { heroStats ->
                        item(key = "hero") { BlockedHeroCard(heroStats, heroRange, protection) }
                    }
                    item(key = "protection") {
                        ProtectionCard(
                            state = protection,
                            serverName = server?.name.orEmpty(),
                            readOnly = readOnly,
                            busy = busy,
                            onPause = { pauseSheet = true },
                            onResume = { changeProtection(null, all = false) },
                        )
                    }
                    scheduledPause?.let { item(key = "scheduled-pause") { ScheduledPauseCard(it) } }
                    if (attention.isNotEmpty()) {
                        item(key = "attention") { AttentionCard(attention, now) }
                    }
                    if (snap != null && snap.stats != null) {
                        val stats = snap.stats
                        item(key = "range") { RangeChips(available, state.range, whole, c.overview::setRange) }
                        item(key = "grid") { StatsGrid(stats) }
                        item(key = "chart") { QueriesChart(stats, snap.updatedAt) }
                        item(key = "top-queried") {
                            TopListCard(
                                stringResource(R.string.top_queried),
                                TopEntry.parse(stats.topQueriedDomains).take(TOP_COUNT),
                                stringResource(R.string.top_empty),
                                format = { formatCount(it.value.toLong()) },
                                onClick = { e -> openQueries(QuerySearch(text = e.key)) },
                            )
                        }
                        item(key = "top-blocked") {
                            TopListCard(
                                stringResource(R.string.top_blocked),
                                TopEntry.parse(stats.topBlockedDomains).take(TOP_COUNT),
                                stringResource(R.string.top_empty),
                                format = { formatCount(it.value.toLong()) },
                                onClick = { e -> openQueries(QuerySearch(text = e.key, filter = QueryFilter.BLOCKED)) },
                            )
                        }
                        item(key = "top-clients") {
                            TopListCard(
                                stringResource(R.string.top_clients),
                                TopEntry.parse(stats.topClients).take(TOP_COUNT),
                                stringResource(R.string.top_empty),
                                format = { formatCount(it.value.toLong()) },
                                onClick = { e -> openQueries(QuerySearch(client = e.key)) },
                            )
                        }
                        item(key = "top-upstreams") { UpstreamsCard(stats) }
                    }
                    if (snap != null && snap.status != null) {
                        item(key = "info") {
                            ServerInfoCard(
                                snap = snap,
                                readOnly = readOnly,
                                busy = busy,
                                onClearCache = { pending = Pending.CLEAR_CACHE },
                                onCheckUpdate = {
                                    busy = true
                                    scope.launch {
                                        c.overview.refresh(force = true)
                                        busy = false
                                        val v = c.overview.state.value.snapshot.versionInfo
                                        val cur = c.overview.state.value.snapshot.status?.version
                                        snackbar.showSnackbar(
                                            if (v != null && v.newVersion.isNotBlank() && v.newVersion != cur) context.getString(R.string.update_available, v.newVersion)
                                            else context.getString(R.string.up_to_date),
                                        )
                                    }
                                },
                                onUpdate = { pending = Pending.UPDATE },
                            )
                        }
                    }
                }
            }
        val frost = if (PulseAccent.reduceTransparency) Modifier.background(CtrlColors.Background) else Modifier.hazeEffect(headerHaze, style = frostStyle(CtrlColors.Background.copy(alpha = 0.55f)))
        Column(
            Modifier
                .fillMaxWidth()
                .onSizeChanged { headerHeight = with(density) { it.height.toDp() } }
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .then(frost)
                .statusBarsPadding(),
        ) {
            OverviewHeader(
                serverName = server?.name.orEmpty(),
                online = connection.status != null && connection.error == null,
            )
            val err = state.error
            if (connection.error != null) {
                ConnectionBanner()
            } else if (err != null && snap != null && snap.updatedAt > 0) {
                StaleBanner(snap.updatedAt, err, server?.host.orEmpty()) { c.sessions.tryAgain(); scope.launch { c.overview.refresh(force = false) } }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = LocalBottomClearance.current + 8.dp))
    }

    if (pauseSheet) {
        PauseSheet(
            writableServers = servers.count { !it.readOnly },
            onDismiss = { pauseSheet = false },
            onPick = { d, all ->
                pauseSheet = false
                changeProtection(d, all)
            },
        )
    }
    when (pending) {
        Pending.CLEAR_CACHE -> ConfirmDialog(
            title = stringResource(R.string.clear_cache_confirm_title),
            body = stringResource(R.string.clear_cache_confirm_body, server?.name.orEmpty()),
            confirmLabel = stringResource(R.string.clear_cache_confirm),
            onDismiss = { pending = null },
            onConfirm = { pending = null; runAction(Pending.CLEAR_CACHE) },
            danger = false,
            icon = Icons.Outlined.CleaningServices,
        )
        Pending.UPDATE -> ConfirmDialog(
            title = stringResource(R.string.update_confirm_title, snap?.versionInfo?.newVersion.orEmpty()),
            body = stringResource(R.string.update_confirm_body, server?.name.orEmpty()),
            confirmLabel = stringResource(R.string.update_confirm),
            onDismiss = { pending = null },
            onConfirm = { pending = null; runAction(Pending.UPDATE) },
            icon = Icons.Outlined.SystemUpdate,
        )
        null -> Unit
    }
}

/**
 * The top of the Overview, as in every Ctrl app: a small muted status line ("AdGuard Home · online"),
 * the server's name below it and the profile picture on the right, then the AdGuard Home version.
 */
@Composable
private fun OverviewHeader(serverName: String, online: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(start = Gutter, end = 16.dp, top = 12.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.tab_overview),
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                maxLines = textLines(1),
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (online) serverName else stringResource(R.string.overview_status_line, stringResource(R.string.overview_offline)),
                style = MaterialTheme.typography.bodySmall,
                color = if (online) CtrlColors.Muted else CtrlColors.Error,
                maxLines = textLines(1),
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(4.dp))
        ProfileButton()
    }
}
