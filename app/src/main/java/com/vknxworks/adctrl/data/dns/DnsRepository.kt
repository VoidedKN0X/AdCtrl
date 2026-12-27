package com.vknxworks.adctrl.data.dns

import com.vknxworks.adctrl.data.api.AghError
import com.vknxworks.adctrl.data.api.AghVersion
import com.vknxworks.adctrl.data.api.BlockingMode
import com.vknxworks.adctrl.data.api.Change
import com.vknxworks.adctrl.data.api.DnsSettings
import com.vknxworks.adctrl.data.api.RetentionConfig
import com.vknxworks.adctrl.data.api.UpstreamMode
import com.vknxworks.adctrl.data.api.UpstreamSyntax
import com.vknxworks.adctrl.data.api.UpstreamTest
import com.vknxworks.adctrl.data.api.getWhole
import com.vknxworks.adctrl.data.api.texts
import com.vknxworks.adctrl.data.server.Sessions
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/** How AdGuard Home answers: blocked names, the limit per client, and what it adds to or leaves out of queries. */
data class DnsAnswers(
    val blocking: BlockingMode,
    val ipv4: String,
    val ipv6: String,
    /** Null when the server doesn't have this setting. */
    val blockedTtl: Long?,
    val rateLimit: Long,
    val dnssec: Boolean,
    val clientSubnet: Boolean,
    val disableIpv6: Boolean,
) {
    /** The dns_config fields that differ from [before]: what wasn't changed isn't sent. */
    fun changesFrom(before: DnsAnswers): JsonObject = buildJsonObject {
        // The addresses only count with "custom IP", and AdGuard Home wants all three together then.
        val custom = blocking == BlockingMode.CUSTOM_IP
        if (blocking != before.blocking || (custom && (ipv4 != before.ipv4 || ipv6 != before.ipv6))) {
            put("blocking_mode", blocking.api)
            if (custom) {
                put("blocking_ipv4", ipv4)
                put("blocking_ipv6", ipv6)
            }
        }
        if (blockedTtl != null && blockedTtl != before.blockedTtl) put("blocked_response_ttl", blockedTtl)
        if (rateLimit != before.rateLimit) put("ratelimit", rateLimit)
        if (dnssec != before.dnssec) put("dnssec_enabled", dnssec)
        if (clientSubnet != before.clientSubnet) put("edns_cs_enabled", clientSubnet)
        if (disableIpv6 != before.disableIpv6) put("disable_ipv6", disableIpv6)
    }

    companion object {
        fun from(d: DnsSettings) = DnsAnswers(
            blocking = BlockingMode.from(d.blockingMode),
            ipv4 = d.blockingIpv4,
            ipv6 = d.blockingIpv6,
            blockedTtl = d.blockedTtl,
            rateLimit = d.rateLimit,
            dnssec = d.dnssec,
            clientSubnet = d.clientSubnet,
            disableIpv6 = d.disableIpv6,
        )

        private val IPV4 = Regex("""(25[0-5]|2[0-4]\d|1?\d?\d)(\.(25[0-5]|2[0-4]\d|1?\d?\d)){3}""")

        fun isIpv4(s: String): Boolean = IPV4.matches(s)

        /** Close enough to catch a typing mistake; AdGuard Home checks it itself. */
        fun isIpv6(s: String): Boolean =
            s.count { it == ':' } in 2..7 && s.all { it == ':' || it.isDigit() || it.lowercaseChar() in 'a'..'f' } && s.split(':').all { it.length <= 4 }
    }
}

/** The DNS settings AdCtrl edits, as typed: one server per line, comments kept. */
data class DnsEdit(
    val upstreams: List<String>,
    val bootstrap: List<String>,
    val fallback: List<String>,
    val privateRdns: List<String>,
    val usePrivateRdns: Boolean,
    val mode: UpstreamMode,
    val cacheEnabled: Boolean,
    val cacheSize: Long,
    val cacheTtlMin: Long,
    val cacheTtlMax: Long,
    val cacheOptimistic: Boolean,
    val answers: DnsAnswers,
) {
    companion object {
        fun from(d: DnsSettings) = DnsEdit(
            upstreams = d.upstreamDns,
            bootstrap = d.bootstrapDns,
            fallback = d.fallbackDns,
            privateRdns = d.localPtrUpstreams,
            usePrivateRdns = d.usePrivatePtrResolvers,
            mode = UpstreamMode.from(d.upstreamMode),
            cacheEnabled = d.cacheEnabled ?: (d.cacheSize > 0),
            cacheSize = d.cacheSize,
            cacheTtlMin = d.cacheTtlMin,
            cacheTtlMax = d.cacheTtlMax,
            cacheOptimistic = d.cacheOptimistic,
            answers = DnsAnswers.from(d),
        )

        private fun clean(list: List<String>) = UpstreamSyntax.lines(list.joinToString("\n"))
    }

    /** The lists that aren't as [before] any more, by their name in dns_info and dns_config: what they were and what they are to be. */
    fun listsChangedFrom(before: DnsSettings): Map<String, Pair<List<String>, List<String>>> = buildMap {
        // An empty list of upstreams is only possible when the server reads them from a file: leave it as it is.
        if (upstreams.isNotEmpty()) put("upstream_dns", clean(before.upstreamDns) to upstreams)
        put("bootstrap_dns", clean(before.bootstrapDns) to bootstrap)
        put("fallback_dns", clean(before.fallbackDns) to fallback)
        put("local_ptr_upstreams", clean(before.localPtrUpstreams) to privateRdns)
    }.filterValues { (was, new) -> was != new }

    /** The dns_config fields that differ from [before], with the lists made from those in [now], the server's dns_info. */
    fun changesFrom(before: DnsSettings, now: JsonObject, v: AghVersion): JsonObject = buildJsonObject {
        val was = from(before)
        listsChangedFrom(before).forEach { (key, change) ->
            putJsonArray(key) { Change.list(change.first, change.second, clean(now.texts(key))).forEach { add(JsonPrimitive(it)) } }
        }
        if (usePrivateRdns != was.usePrivateRdns) put("use_private_ptr_resolvers", usePrivateRdns)
        if (mode != was.mode) put("upstream_mode", if (mode == UpstreamMode.LOAD_BALANCE && !v.loadBalanceMode) "" else mode.api)
        if (v.cacheToggle) {
            if (cacheEnabled != was.cacheEnabled) put("cache_enabled", cacheEnabled)
            if (cacheSize != was.cacheSize) put("cache_size", cacheSize)
        } else if (cacheEnabled != was.cacheEnabled || cacheSize != was.cacheSize) {
            // Before 0.107.64 a size of 0 is what turns the cache off.
            put("cache_size", if (cacheEnabled) cacheSize else 0L)
        }
        if (cacheTtlMin != was.cacheTtlMin) put("cache_ttl_min", cacheTtlMin)
        if (cacheTtlMax != was.cacheTtlMax) put("cache_ttl_max", cacheTtlMax)
        if (cacheOptimistic != was.cacheOptimistic) put("cache_optimistic", cacheOptimistic)
        answers.changesFrom(was.answers).forEach { (k, x) -> put(k, x) }
    }
}

/**
 * Upstream DNS, cache, query log and statistics settings of the active server, and clearing the query log
 * and statistics. Every change goes through the active server's client, so read-only mode and "Confirm
 * changes" apply as for any other change.
 */
class DnsRepository(private val sessions: Sessions) {

    private fun client() = sessions.active.value?.client ?: throw AghError.Unreachable(null)

    private fun version() = AghVersion.parse(sessions.active.value?.server?.version.orEmpty())

    suspend fun load(): DnsSettings = client().get("dns_info", DnsSettings.serializer())

    /** POST /control/dns_config with only what differs from [before], the settings the page was filled with; everything else stays as it is. */
    suspend fun apply(e: DnsEdit, before: DnsSettings) {
        val c = client()
        c.beforeChange()
        val lists = e.listsChangedFrom(before)
        // A list goes as a whole: your change is made to the one the server has now.
        val now = if (lists.isEmpty()) JsonObject(emptyMap()) else c.getWhole("dns_info", *lists.keys.toTypedArray())
        val body = e.changesFrom(before, now, version())
        if (body.isNotEmpty()) c.post("dns_config", body)
    }

    /**
     * POST /control/test_upstream_dns with the settings as typed (not yet saved). It only tests, so it
     * works in read-only mode too. Returns each server's result.
     */
    suspend fun test(e: DnsEdit): List<UpstreamTest> {
        val body = buildJsonObject {
            putJsonArray("upstream_dns") { UpstreamSyntax.entries(e.upstreams).forEach { add(JsonPrimitive(it)) } }
            putJsonArray("bootstrap_dns") { UpstreamSyntax.entries(e.bootstrap).forEach { add(JsonPrimitive(it)) } }
            putJsonArray("fallback_dns") { UpstreamSyntax.entries(e.fallback).forEach { add(JsonPrimitive(it)) } }
            if (e.usePrivateRdns) {
                putJsonArray("private_upstream") { UpstreamSyntax.entries(e.privateRdns).forEach { add(JsonPrimitive(it)) } }
            }
        }
        val result = client().postRead("test_upstream_dns", body)
        return (result as? JsonObject)?.let(UpstreamTest::parse).orEmpty()
    }

    suspend fun queryLogConfig(): RetentionConfig = client().get("querylog/config", RetentionConfig.serializer())

    suspend fun statsConfig(): RetentionConfig = client().get("stats/config", RetentionConfig.serializer())

    /**
     * Changes the query log's switch, retention or IP anonymising: only what is given. The whole configuration is read
     * first and sent back with that changed, so the ignored domains and the rest stay exactly as they are.
     */
    suspend fun setQueryLog(enabled: Boolean? = null, intervalMs: Long? = null, anonymize: Boolean? = null) {
        val c = client()
        c.beforeChange()
        val now = c.getWhole("querylog/config", "enabled", "interval", "anonymize_client_ip", "ignored")
        c.put("querylog/config/update", retention(now, enabled, intervalMs, anonymize))
    }

    /** Changes the statistics' switch or retention, keeping the ignored domains as they are. */
    suspend fun setStats(enabled: Boolean? = null, intervalMs: Long? = null) {
        val c = client()
        c.beforeChange()
        c.put("stats/config/update", retention(c.getWhole("stats/config", "enabled", "interval", "ignored"), enabled, intervalMs, null))
    }

    /** POST /control/querylog_clear: removes every query log entry on the server. */
    suspend fun clearQueryLog() {
        client().post("querylog_clear")
    }

    /** POST /control/stats_reset: sets every statistic on the server back to zero. */
    suspend fun resetStats() {
        client().post("stats_reset")
    }

    companion object {
        /** [now] with only what is given changed. AdGuard Home doesn't take null for "no ignored domains". */
        internal fun retention(now: JsonObject, enabled: Boolean?, intervalMs: Long?, anonymize: Boolean?): JsonObject {
            val m = now.toMutableMap()
            when (now["ignored"]) {
                is JsonArray -> Unit
                is JsonNull -> m["ignored"] = JsonArray(emptyList())
                else -> throw AghError.Incomplete()
            }
            enabled?.let { m["enabled"] = JsonPrimitive(it) }
            intervalMs?.let { m["interval"] = JsonPrimitive(it) }
            anonymize?.let { m["anonymize_client_ip"] = JsonPrimitive(it) }
            return JsonObject(m)
        }

        const val HOUR_MS = 3_600_000L
        const val DAY_MS = 24 * HOUR_MS

        /** The retention choices of AdGuard Home's own web interface. */
        val QUERY_LOG_RETENTION = listOf(6 * HOUR_MS, DAY_MS, 7 * DAY_MS, 30 * DAY_MS, 90 * DAY_MS)
        val STATS_RETENTION = listOf(DAY_MS, 7 * DAY_MS, 30 * DAY_MS, 90 * DAY_MS)
    }
}
