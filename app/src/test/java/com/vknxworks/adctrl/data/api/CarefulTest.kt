package com.vknxworks.adctrl.data.api

import com.vknxworks.adctrl.data.clients.ClientsRepository
import com.vknxworks.adctrl.data.dns.DnsEdit
import com.vknxworks.adctrl.data.dns.DnsRepository
import com.vknxworks.adctrl.data.filters.FiltersState
import com.vknxworks.adctrl.data.rules.RulesApi
import com.vknxworks.adctrl.data.server.Server
import com.vknxworks.adctrl.data.server.ServerSecrets
import com.vknxworks.adctrl.data.sync.SyncPlan
import com.vknxworks.adctrl.data.sync.applySync
import com.vknxworks.adctrl.data.sync.readSnapshot
import com.vknxworks.adctrl.data.timed.TimedWorker
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** A change starts from what the server has now, and what is missing from its answer is never "nothing". */
class CarefulTest {
    private val writes = mutableListOf<String>()

    private fun client(answers: Map<String, String>) = AghClient(
        Server(id = "s1", name = "Home", url = "https://adguard.example.test", username = "admin", version = "v0.107.79"),
        OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
            val r = chain.request()
            val path = r.url.encodedPath.removePrefix("/control/")
            if (r.method != "GET") writes += path
            Response.Builder().request(r).protocol(Protocol.HTTP_1_1).code(200).message("x")
                .body((answers[path] ?: "{}").toResponseBody("application/json".toMediaType())).build()
        }).build(),
        ServerSecrets("secret"),
    )

    private fun json(s: String) = AghJson.parseToJsonElement(s) as JsonObject

    private suspend fun incomplete(block: suspend () -> Unit) {
        try {
            block()
        } catch (_: AghError.Incomplete) {
            return
        }
        fail("not refused")
    }

    @Test fun rulesThatAreMissingArentNoRules() = runBlocking {
        for (odd in listOf("{}", "[]", "OK", """{"enabled":true,"filters":[]}""")) incomplete { client(mapOf("filtering/status" to odd)).userRules() }
        // Another shape isn't an answer of AdGuard Home at all.
        try {
            client(mapOf("filtering/status" to """{"user_rules":{"a":1}}""")).userRules(); fail()
        } catch (_: AghError.NotAdGuard) {
        }
        assertEquals(listOf("||a.example^"), client(mapOf("filtering/status" to """{"user_rules":["||a.example^"]}""")).userRules())
        // An empty list, also in the way Go writes one, is a real answer.
        assertEquals(emptyList<String>(), client(mapOf("filtering/status" to """{"user_rules":[]}""")).userRules())
        assertEquals(emptyList<String>(), client(mapOf("filtering/status" to """{"user_rules":null}""")).userRules())
    }

    @Test fun endedPausesAndCopiesWriteNothingWithoutTheRules() = runBlocking {
        val c = client(emptyMap())
        incomplete { TimedWorker.endClientPauses(c) }
        incomplete { applySync(SyncPlan(rules = listOf("||a.example^")), c, AghVersion.parse("v0.107.79")) {} }
        incomplete { readSnapshot(c, AghVersion.parse("v0.107.79")) }
        assertEquals(emptyList<String>(), writes)
        assertTrue(TimedWorker.mayWorkLater(AghError.Incomplete()))
        assertEquals("""{"rules":["a"]}""", RulesApi.setRulesBody(listOf("a")).toString())
    }

    @Test fun rewritesThatCantBeReadArentNone() = runBlocking {
        for (odd in listOf("", " ", "OK", "{}", "[1]", """{"a":[]}""", "<html></html>")) {
            try {
                client(mapOf("rewrite/list" to odd)).rewrites()
            } catch (_: AghError.NotAdGuard) {
                continue
            }
            fail("taken for none: $odd")
        }
        // An empty list, also in the way Go writes one, is a real answer.
        for (none in listOf("[]", "null")) assertTrue(client(mapOf("rewrite/list" to none)).rewrites().isEmpty())
        assertEquals("a.example", client(mapOf("rewrite/list" to """[{"domain":"a.example","answer":"10.0.0.2"}]""")).rewrites().single().domain)
    }

    /** Changes answer "OK" or nothing at all: a success, and never data. */
    @Test fun anAnswerWithoutJsonIsASuccess() = runBlocking {
        for (text in listOf("", "OK", "OK\n")) {
            val c = client(mapOf("filtering/set_rules" to text, "filtering/refresh" to text, "test_upstream_dns" to text))
            c.post("filtering/set_rules", RulesApi.setRulesBody(listOf("a")))
            for (r in listOf(c.post("filtering/refresh"), c.postRead("test_upstream_dns"))) {
                assertTrue(r !is JsonObject)
                try {
                    c.decode(RefreshResult.serializer(), r)
                } catch (_: AghError.NotAdGuard) {
                    continue
                }
                fail()
            }
        }
    }

    @Test fun aListKeepsWhatOthersDid() {
        assertEquals(listOf("a", "b", "new"), Change.list(listOf("a", "x"), listOf("a", "new"), listOf("a", "x", "b")))
        assertEquals(listOf("b", "a"), Change.list(listOf("a", "b"), listOf("b", "a"), listOf("a", "b")))
        assertEquals(listOf("c"), Change.list(listOf("a"), listOf("a"), listOf("c")))
        assertEquals(listOf("a", "b"), Change.list(listOf("a"), listOf("a", "b"), listOf("a", "b")))
    }

    @Test fun anObjectKeepsWhatAdCtrlDoesntKnow() {
        val was = json("""{"name":"TV","ids":["10.0.0.5"],"filtering_enabled":false,"safe_search":{"enabled":false,"bing":true}}""")
        val now = json("""{"name":"TV","ids":["10.0.0.5","10.0.0.6"],"filtering_enabled":false,"upstreams_cache_size":4096,"tags":["device_tv"],"safe_search":{"enabled":false,"bing":false,"new_engine":true}}""")
        val new = json("""{"name":"TV","ids":["10.0.0.7"],"filtering_enabled":true,"safe_search":{"enabled":true,"bing":true}}""")
        assertEquals(
            json("""{"name":"TV","ids":["10.0.0.6","10.0.0.7"],"filtering_enabled":true,"upstreams_cache_size":4096,"tags":["device_tv"],"safe_search":{"enabled":true,"bing":false,"new_engine":true}}"""),
            Change.objects(was, new, now),
        )
        assertEquals(now, Change.objects(was, was, now))
        // A day without a pause is a key that isn't there.
        assertEquals(json("""{"time_zone":"Local","tue":{"start":1,"end":2}}"""), Change.objects(json("""{"time_zone":"Local","mon":{"start":1,"end":2}}"""), json("""{"time_zone":"Local"}"""), json("""{"time_zone":"Local","mon":{"start":1,"end":2},"tue":{"start":1,"end":2}}""")))
    }

    @Test fun dnsSendsOnlyWhatChanged() = runBlocking {
        val v = AghVersion.parse("v0.107.79")
        val before = DnsSettings(upstreamDns = listOf("9.9.9.9", "", "# mine"), bootstrapDns = listOf("9.9.9.10"), cacheSize = 4194304, cacheEnabled = true)
        val page = DnsEdit.from(before).copy(upstreams = listOf("9.9.9.9", "# mine"))
        val none = JsonObject(emptyMap())
        assertEquals("{}", page.changesFrom(before, none, v).toString())
        assertEquals("""{"cache_size":100}""", page.copy(cacheSize = 100).changesFrom(before, none, v).toString())
        val edit = page.copy(upstreams = listOf("9.9.9.9", "# mine", "1.1.1.1"))
        assertEquals(setOf("upstream_dns"), edit.listsChangedFrom(before).keys)
        assertEquals("""{"upstream_dns":["9.9.9.9","8.8.8.8","1.1.1.1"]}""", edit.changesFrom(before, json("""{"upstream_dns":["9.9.9.9","8.8.8.8"]}"""), v).toString())
        assertEquals("""{"fallback_dns":["1.1.1.1"]}""", page.copy(fallback = listOf("1.1.1.1")).changesFrom(before, json("""{"fallback_dns":null}"""), v).toString())
        incomplete { edit.changesFrom(before, none, v) }
        // Before 0.107.64 the size also switches the cache.
        assertEquals("""{"cache_size":0}""", page.copy(cacheEnabled = false).changesFrom(before, none, AghVersion.parse("v0.107.60")).toString())
    }

    @Test fun theLastAllowedClientStays() = runBlocking {
        val only = AccessList(allowedClients = listOf("10.0.0.5"), blockedHosts = listOf("version.bind"))
        try {
            ClientsRepository.accessChange(only, listOf("10.0.0.5"), block = true); fail()
        } catch (_: AghError.LastAllowed) {
        }
        assertEquals("allowed_clients" to listOf("10.0.0.6"), ClientsRepository.accessChange(only.copy(allowedClients = listOf("10.0.0.5", "10.0.0.6")), listOf("10.0.0.5"), true))
        assertEquals("allowed_clients" to listOf("10.0.0.5", "10.0.0.7"), ClientsRepository.accessChange(only, listOf("10.0.0.7"), false))
        val open = AccessList(disallowedClients = listOf("10.0.0.5"))
        assertEquals("disallowed_clients" to emptyList<String>(), ClientsRepository.accessChange(open, listOf("10.0.0.5"), false))
    }

    @Test fun savingRulesWithNothingTypedCountsFromTheListShown() {
        val shown = FiltersState(filtering = FilteringStatus(userRules = listOf("a")))
        assertEquals(listOf("a"), shown.rulesFrom)
        assertEquals(emptyList<String>(), FiltersState().rulesFrom)
        // A list that was loaded again while you type doesn't count.
        assertEquals(listOf("a"), shown.copy(rulesBase = listOf("a"), filtering = FilteringStatus(userRules = listOf("a", "b"))).rulesFrom)
    }

    @Test fun retentionKeepsTheRest() = runBlocking {
        val now = json("""{"enabled":true,"interval":86400000,"anonymize_client_ip":true,"ignored":["a.example"],"ignored_enabled":true}""")
        assertEquals("""{"enabled":false,"interval":86400000,"anonymize_client_ip":true,"ignored":["a.example"],"ignored_enabled":true}""", DnsRepository.retention(now, false, null, null).toString())
        assertEquals("""{"enabled":true,"interval":5,"ignored":[]}""", DnsRepository.retention(json("""{"enabled":true,"interval":1,"ignored":null}"""), null, 5, null).toString())
        incomplete { DnsRepository.retention(json("""{"enabled":true,"interval":1}"""), true, null, null) }
        incomplete { client(mapOf("querylog/config" to """{"enabled":true}""")).getWhole("querylog/config", "enabled", "interval") }
    }
}
