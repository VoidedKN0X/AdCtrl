package com.vknxworks.adctrl.data.dns

import com.vknxworks.adctrl.data.api.BlockingMode
import com.vknxworks.adctrl.data.api.DnsSettings
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DnsAnswersTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val before = DnsAnswers.from(json.decodeFromString(DnsSettings.serializer(), """{"blocking_mode":"default","ratelimit":20,"blocked_response_ttl":10,"dnssec_enabled":false,"edns_cs_enabled":true}"""))

    @Test
    fun `sends only what changed`() {
        assertTrue(before.changesFrom(before).isEmpty())
        assertEquals("""{"ratelimit":0,"dnssec_enabled":true}""", before.copy(rateLimit = 0, dnssec = true).changesFrom(before).toString())
    }

    @Test
    fun `a custom address goes with both addresses, another mode without`() {
        val custom = before.copy(blocking = BlockingMode.CUSTOM_IP, ipv4 = "192.168.0.10", ipv6 = "fd00::10")
        assertEquals("""{"blocking_mode":"custom_ip","blocking_ipv4":"192.168.0.10","blocking_ipv6":"fd00::10"}""", custom.changesFrom(before).toString())
        assertEquals("""{"blocking_mode":"nxdomain"}""", custom.copy(blocking = BlockingMode.NXDOMAIN).changesFrom(custom).toString())
        assertTrue("addresses don't count in another mode", before.copy(ipv4 = "192.168.0.10").changesFrom(before).isEmpty())
    }

    @Test
    fun `a server without the setting is never sent it`() {
        val old = DnsAnswers.from(json.decodeFromString(DnsSettings.serializer(), "{}"))
        assertNull(old.blockedTtl)
        assertEquals("""{"disable_ipv6":true}""", old.copy(disableIpv6 = true).changesFrom(old).toString())
    }

    @Test
    fun `checks addresses`() {
        listOf("0.0.0.0", "192.168.0.10", "255.255.255.255").forEach { assertTrue(it, DnsAnswers.isIpv4(it)) }
        listOf("", "192.168.0", "256.1.1.1", "fd00::1").forEach { assertFalse(it, DnsAnswers.isIpv4(it)) }
        listOf("::", "::1", "fd00::10", "2001:db8:0:0:0:0:0:1").forEach { assertTrue(it, DnsAnswers.isIpv6(it)) }
        listOf("", "192.168.0.10", "fd00", "fd00::xyz").forEach { assertFalse(it, DnsAnswers.isIpv6(it)) }
    }
}
