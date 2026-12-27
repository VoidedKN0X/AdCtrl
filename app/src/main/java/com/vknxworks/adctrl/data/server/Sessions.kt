package com.vknxworks.adctrl.data.server

import com.vknxworks.adctrl.data.api.AghClient
import com.vknxworks.adctrl.data.api.AghError
import com.vknxworks.adctrl.data.api.AghVersion
import com.vknxworks.adctrl.data.api.SignInGate
import com.vknxworks.adctrl.data.api.ServerStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** The active server and its API client. */
class ActiveServer(val server: Server, val client: AghClient)

/** The active server's last status: what it runs, and whether it can be reached right now. */
data class Connection(
    val status: ServerStatus? = null,
    val version: AghVersion? = null,
    val loading: Boolean = true,
    val error: AghError? = null,
)

/**
 * Keeps the list of servers, which one is active, an API client for it and its status.
 * Switching servers rebuilds the client; any change to a server (address, certificate, read-only) does too.
 */
class Sessions(
    private val store: ServerStore,
    private val baseHttp: OkHttpClient,
    private val scope: CoroutineScope,
    /** The app lock is locked: the passwords are sealed, and requests wait until it's unlocked. */
    private val locked: StateFlow<Boolean>,
    /** The servers that refused the sign-in, kept for the checks in the background. */
    refused: MutableSet<String>,
) {
    /** Decrypted passwords, kept in memory only while unlocked (see [forgetSecrets]). */
    private val secretCache = ConcurrentHashMap<String, ServerSecrets>()

    val servers: StateFlow<List<Server>> = store.servers

    /** After a refused sign-in nothing is sent with it by itself any more. */
    private val gate = SignInGate(refused)

    /** You tapped Retry or Check now, pulled down to refresh, saved the sign-in: it may be tried once more. */
    fun tryAgain() = gate.again()

    /** The app has been on the screen since it started, not only a check or job of its own. */
    private val shown = MutableStateFlow(false)

    /** You opened the app: the same, unless that was asked a moment ago. [anew]: not when Android only brings the page back. */
    fun appOpened(anew: Boolean) {
        if (anew) gate.opened()
        shown.value = true
    }

    /** Bumped when the password changes without other server settings changing, so the client is rebuilt. */
    private val revision = MutableStateFlow(0)

    /**
     * The client last made, with the server settings and revision it was made for. The value [active]
     * starts with is reused when the flow below reaches the same server, so the app starts with one
     * client instead of two.
     */
    @Volatile
    private var built: Triple<Server, Int, ActiveServer>? = null

    private fun activeFor(server: Server, rev: Int): ActiveServer {
        val last = built
        if (last != null && last.first == server && last.second == rev) return last.third
        return ActiveServer(server, clientFor(server)).also { built = Triple(server, rev, it) }
    }

    val active: StateFlow<ActiveServer?> = combine(store.servers, store.activeId, revision) { list, id, rev -> list.firstOrNull { it.id == id } to rev }
        .distinctUntilChanged()
        .map { (server, rev) ->
            if (server == null) {
                built = null
                null
            } else {
                activeFor(server, rev)
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, store.servers.value.firstOrNull { it.id == store.activeId.value }?.let { activeFor(it, revision.value) })

    private val _connection = MutableStateFlow(Connection())
    val connection: StateFlow<Connection> = _connection.asStateFlow()
    private var statusJob: Job? = null

    init {
        scope.launch {
            // Not when Android starts the app for a check or a job: those ask for themselves, and only what they need.
            shown.first { it }
            active.map { it?.server?.let { s -> Triple(s.id, s.url, s.certPin) } to revision.value }
                .distinctUntilChanged()
                .collect { refreshStatus() }
        }
    }

    fun clientFor(server: Server): AghClient = AghClient(
        server,
        baseHttp,
        secrets = { cachedSecrets(server.id) },
        // The saved setting, not this copy of the server: a client made before read-only was
        // switched on must not keep writing.
        isReadOnly = { store.servers.value.firstOrNull { it.id == server.id }?.readOnly ?: server.readOnly },
        awaitUnlocked = { locked.first { !it } },
        gate = gate,
    )

    /**
     * A client for background work (notifications) that reads the password straight from
     * storage and doesn't wait for the app lock: it only works while the password isn't sealed (see
     * [ServerStore.sealedNow]). Reads only; it refuses to send any change.
     */
    fun backgroundClient(server: Server): AghClient = AghClient(
        server,
        baseHttp,
        secrets = { store.secrets(server.id, wait = true) },
        isReadOnly = { true },
        gate = gate,
        byItself = true,
    )

    /**
     * A client for the timed jobs the user set up (a scheduled protection pause, ending a client's pause):
     * like [backgroundClient] it reads the password straight from storage and doesn't wait for the app
     * lock, but it may send the one change it was set up for. Read-only mode still stops it, and it only
     * works while the password isn't sealed.
     */
    fun timedClient(server: Server): AghClient = AghClient(
        server,
        baseHttp,
        secrets = { store.secrets(server.id, wait = true) },
        isReadOnly = { store.servers.value.firstOrNull { it.id == server.id }?.readOnly ?: true },
        confirmWrites = false,
        gate = gate,
        byItself = true,
    )

    /**
     * The client for the job that ends client pauses while the normal password is sealed: the same as
     * [timedClient], but signing in with the copy kept for that job only (see
     * [com.vknxworks.adctrl.data.timed.PauseSecrets]).
     */
    fun pauseEndClient(server: Server, password: String): AghClient = AghClient(
        server,
        baseHttp,
        secrets = { ServerSecrets(password = password) },
        isReadOnly = { store.servers.value.firstOrNull { it.id == server.id }?.readOnly ?: true },
        confirmWrites = false,
        gate = gate,
        byItself = true,
    )

    /** The server's password is sealed with the app lock right now, so nothing can sign in without the PIN. */
    fun sealedNow(id: String): Boolean = store.sealedNow(id)

    private fun cachedSecrets(id: String): ServerSecrets =
        secretCache[id] ?: store.secrets(id, wait = true).also { if (it.password.isNotEmpty() && !locked.value) secretCache[id] = it }

    /** The app locked: drop every decrypted password from memory. */
    fun forgetSecrets() = secretCache.clear()

    /** Reloads the active server's status and version. */
    fun refreshStatus() {
        statusJob?.cancel()
        val current = active.value
        if (current == null) {
            _connection.value = Connection(loading = false)
            return
        }
        _connection.value = _connection.value.copy(loading = true)
        statusJob = scope.launch {
            // The secure storage is sometimes busy right after the phone starts: asked again by itself for a while.
            for (wait in listOf(2_000L, 10_000L, 60_000L, 0L)) {
                val error = loadStatus(current) ?: break
                if (wait == 0L || (error as? AghError.LoginLost)?.busy != true) break
                delay(wait)
            }
        }
    }

    private suspend fun loadStatus(current: ActiveServer): AghError? = try {
        val status = current.client.status()
        val version = AghVersion.parse(status.version)
        if (status.version != current.server.version) {
            store.update(current.server.id) { it.copy(version = status.version) }
        }
        _connection.value = Connection(
            status = status,
            version = version,
            loading = false,
            error = if (version.supported) null else AghError.TooOld(status.version),
        )
        null
    } catch (e: AghError) {
        _connection.value = _connection.value.copy(loading = false, error = e)
        e
    }

    /** A screen fetched the active server's status itself: share it, so the connection card stays current. */
    fun reportStatus(serverId: String, status: ServerStatus) {
        if (active.value?.server?.id != serverId) return
        val version = AghVersion.parse(status.version)
        _connection.value = Connection(status, version, loading = false, error = if (version.supported) null else AghError.TooOld(status.version))
    }

    /** A screen's request to the active server failed in a way that affects the whole connection. */
    fun reportError(serverId: String, e: AghError) {
        if (active.value?.server?.id != serverId) return
        if (e is AghError.ReadOnly || e is AghError.Cancelled || e is AghError.Server || e is AghError.Forbidden || e is AghError.Incomplete || e is AghError.Gone || e is AghError.LastAllowed || e is AghError.RulesChanged) return
        _connection.value = _connection.value.copy(loading = false, error = e)
    }

    /** Throws when the password can't be saved; nothing changed then. */
    fun add(server: Server, secrets: ServerSecrets): Server {
        val saved = if (server.id.isBlank()) server.copy(id = UUID.randomUUID().toString()) else server
        store.saveSecrets(saved.id, secrets)
        secretCache.remove(saved.id)
        tryAgain()
        store.save(saved)
        store.setActive(saved.id)
        // Editing a server can leave its settings unchanged but its password new: rebuild the client either way.
        revision.value++
        return saved
    }

    fun switchTo(id: String) = store.setActive(id)

    /** See [ServerStore.remove]. */
    fun remove(id: String): Boolean = store.remove(id).also { secretCache.remove(id) }

    fun setReadOnly(id: String, readOnly: Boolean) = store.update(id) { it.copy(readOnly = readOnly) }

    fun secrets(id: String): ServerSecrets = store.secrets(id)
}
