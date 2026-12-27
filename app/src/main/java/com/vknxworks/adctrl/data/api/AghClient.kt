package com.vknxworks.adctrl.data.api

import com.vknxworks.adctrl.data.server.PrivateOnlyDns
import com.vknxworks.adctrl.data.server.Server
import com.vknxworks.adctrl.data.server.ServerSecrets
import com.vknxworks.adctrl.data.server.Tls
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager

/** Lenient JSON for AdGuard Home responses: unknown fields ignored, nulls and bad values fall back to defaults. */
/** An answer without JSON in it. Not null: that is how AdGuard Home can write an empty list. */
private val NO_JSON: JsonElement = JsonPrimitive("")

val AghJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    explicitNulls = false
    encodeDefaults = true
}

/**
 * AdGuard Home accepts a change with a body only when Content-Type is exactly "application/json"
 * (internal/home/control.go, ensureContentType); anything else, even with "; charset=utf-8", gets
 * 415. A body built from bytes keeps this header as is (OkHttp adds a charset to String bodies), and
 * a change without a body must have no Content-Type at all.
 */
private val JSON_TYPE = "application/json".toMediaType()

/** Every sign-in may read this. */
private const val STATUS = "status"

/**
 * OkHttp client for one server: normal certificate checks, or only the pinned certificate when the
 * user confirmed a self-signed one (never "trust all"). Plain-HTTP servers only resolve to private
 * addresses ([PrivateOnlyDns]).
 */
fun httpFor(base: OkHttpClient, url: HttpUrl, certPin: String): OkHttpClient {
    if (!url.isHttps) return base.newBuilder().dns(PrivateOnlyDns).build()
    if (certPin.isBlank()) return base
    val tm = Tls.PinnedTrustManager(certPin, Tls.systemTrustManager())
    val ctx = SSLContext.getInstance("TLS").apply { init(null, arrayOf<TrustManager>(tm), null) }
    return base.newBuilder()
        .sslSocketFactory(ctx.socketFactory, tm)
        .hostnameVerifier(Tls.pinnedHostnameVerifier(certPin, url.host))
        .build()
}

/**
 * AdGuard Home REST client: <server>/control/…, signed in with HTTP Basic auth on every request.
 * Never logs requests, responses, the password or addresses with credentials.
 */
class AghClient(
    val server: Server,
    base: OkHttpClient,
    /** The saved password, read when a request is sent: it's sealed while the app lock is locked. */
    private val secrets: () -> ServerSecrets,
    /**
     * Whether the server is in read-only mode right now. Read on every request (not copied from
     * [server] once), so switching read-only on also stops clients a screen is still holding.
     */
    private val isReadOnly: () -> Boolean = { server.readOnly },
    /** Waits while AdCtrl is locked, so nothing is sent without the password (or while you're away). */
    private val awaitUnlocked: suspend () -> Unit = {},
    /**
     * Whether a change asks "Confirm changes" first. Only off for the timed jobs (a scheduled pause, the
     * end of a client's pause), which the user confirmed when setting them up and which run with nobody
     * there to ask.
     */
    private val confirmWrites: Boolean = true,
    /** Stops a refused sign-in from being sent again and again. None while a server is being set up: there you tap for each try. */
    private val gate: SignInGate? = null,
    /** Runs by itself, with nobody waiting for it: asks nothing while the sign-in is known to be refused. */
    private val byItself: Boolean = false,
) {
    /** A client for a server being set up, with the password just typed in. */
    constructor(server: Server, base: OkHttpClient, secrets: ServerSecrets) : this(server, base, { secrets })

    private val baseUrl: HttpUrl = server.url.toHttpUrl()

    /**
     * Made on first use (a request, which runs on a background thread) instead of when the client is
     * created: setting up TLS for a pinned certificate is too slow for the main thread at app start.
     */
    val http: OkHttpClient by lazy { httpFor(base, baseUrl, server.certPin) }

    fun url(path: String, query: List<Pair<String, String>> = emptyList()): HttpUrl {
        val b = baseUrl.newBuilder().addPathSegment("control")
        path.trim('/').split('/').filter { it.isNotEmpty() }.forEach { b.addPathSegment(it) }
        query.forEach { (k, v) -> b.addQueryParameter(k, v) }
        return b.build()
    }

    suspend fun get(path: String, query: Map<String, String> = emptyMap()): JsonElement = call("GET", path, query.toList(), null)

    suspend fun <T> get(path: String, strategy: DeserializationStrategy<T>, query: Map<String, String> = emptyMap()): T =
        decode(strategy, get(path, query))

    /** GET with parameters that may repeat (the query log's "reason"). */
    suspend fun <T> getMulti(path: String, strategy: DeserializationStrategy<T>, query: List<Pair<String, String>>): T =
        decode(strategy, call("GET", path, query, null))

    suspend fun post(path: String, body: JsonElement? = null): JsonElement = call("POST", path, emptyList(), body)

    /**
     * A POST that only reads (AdGuard Home's version check is a POST). Allowed in read-only mode and
     * not behind the app lock, because it changes nothing.
     */
    suspend fun postRead(path: String, body: JsonElement? = null): JsonElement = call("POST", path, emptyList(), body, write = false)

    suspend fun put(path: String, body: JsonElement? = null): JsonElement = call("PUT", path, emptyList(), body)

    /** GET /control/status: also proves the address is AdGuard Home and the sign-in works. */
    suspend fun status(): ServerStatus {
        val s = try {
            get("status", ServerStatus.serializer())
        } catch (e: AghError.Server) {
            if (e.code == 404) throw AghError.NotAdGuard() else throw e
        }
        if (s.version.isBlank()) throw AghError.NotAdGuard()
        return s
    }

    internal fun <T> decode(strategy: DeserializationStrategy<T>, element: JsonElement): T = try {
        AghJson.decodeFromJsonElement(strategy, element)
    } catch (e: SerializationException) {
        throw AghError.NotAdGuard()
    } catch (e: IllegalArgumentException) {
        throw AghError.NotAdGuard()
    }

    /**
     * What every change waits for: not in read-only mode, unlocked, and confirmed. A change that has to read something
     * first calls this before that, so that your PIN isn't asked between reading and sending.
     */
    suspend fun beforeChange() {
        if (isReadOnly()) throw AghError.ReadOnly()
        awaitUnlocked()
        if (confirmWrites && !WriteGuard.check()) throw AghError.Cancelled()
    }

    private suspend fun call(
        method: String,
        path: String,
        query: List<Pair<String, String>>,
        body: JsonElement?,
        write: Boolean = method != "GET",
    ): JsonElement {
        // Read-only mode is enforced here, for every request that could change something, not only by hiding buttons.
        if (write) beforeChange() else awaitUnlocked()
        val round = gate?.round
        val saved = secrets()
        if (saved.unreadable) throw AghError.LoginLost(saved.busy)
        val auth = Credentials.basic(server.username, saved.password, Charsets.UTF_8)
        if (gate == null || round == null) return send(method, path, query, body, write, auth)
        val signIn = SignInGate.SignIn(server.id, server.url, server.username, saved.password, byItself)
        return gate.pass(round, signIn, isStatus(path), { send("GET", STATUS, emptyList(), null, false, auth) }) { send(method, path, query, body, write, auth) }
    }

    private suspend fun send(method: String, path: String, query: List<Pair<String, String>>, body: JsonElement?, write: Boolean, auth: String): JsonElement =
        withContext(Dispatchers.IO) {
            // Everything but a GET goes out once: the library would send it again when the connection ends before the answer.
            val once = when {
                method == "GET" -> null
                body == null -> Once()
                else -> Once(AghJson.encodeToString(JsonElement.serializer(), body).toByteArray(Charsets.UTF_8).toRequestBody(JSON_TYPE))
            }
            val request = Request.Builder()
                .url(url(path, query))
                .method(method, once)
                .header("Authorization", auth)
                .header("Accept", "application/json")
                .build()
            try {
                (if (once != null) http.forChanges() else http).newCall(request).execute().use { parse(it, isStatus(path)) }
            } catch (e: IOException) {
                throw if (write && once?.sent == true && (e !is AghError || e is AghError.Unreachable)) AghError.NoAnswer(e) else AghError.fromIo(e)
            }
        }

    private fun isStatus(path: String) = path.trim('/') == STATUS

    private fun parse(r: Response, status: Boolean): JsonElement {
        val text = try {
            r.body?.string().orEmpty()
        } catch (e: IOException) {
            throw AghError.fromIo(e)
        }
        when {
            r.code in REFUSALS && isAnotherOnes(text, r.header("WWW-Authenticate") != null) -> throw AghError.NotAdGuard()
            r.code == 401 -> throw AghError.Unauthorized()
            // Every sign-in may read the status, so this is about the sign-in or the address.
            status && (r.code == 403 || r.code == 429) -> throw AghError.SignInRefused(detailOf(text))
            r.code == 403 -> throw AghError.Forbidden(detailOf(text))
            r.code in 300..399 -> throw AghError.Redirect(r.header("Location")?.let { loc -> runCatching { r.request.url.resolve(loc)?.host }.getOrNull() })
            !r.isSuccessful -> throw AghError.Server(r.code, detailOf(text))
        }
        if (text.isBlank()) return NO_JSON
        // A web page where JSON was expected: a reverse proxy or another app answered.
        if (text.trimStart().startsWith("<")) throw AghError.NotAdGuard()
        return try {
            AghJson.parseToJsonElement(text)
        } catch (_: SerializationException) {
            // Some actions answer with plain text ("OK"); that's a success, not data.
            NO_JSON
        }
    }

    /** AdGuard Home's own error text, kept short. HTML error pages from a proxy are dropped. */
    private fun detailOf(text: String): String? =
        text.trim().takeIf { it.isNotEmpty() && !it.startsWith("<") }?.take(300)
}

/** Answers that would say something about the sign-in. */
private val REFUSALS = setOf(401, 403, 429)

/**
 * Whether a refusal comes from a proxy or VPN in between. AdGuard Home refuses with nothing or a line of plain text; a web
 * page, JSON or a question for another sign-in isn't its own. Then the saved sign-in isn't what is wrong, and the checks go on.
 */
internal fun isAnotherOnes(text: String, asksForSignIn: Boolean): Boolean = asksForSignIn || text.trimStart().let { it.startsWith("<") || it.startsWith("{") }
