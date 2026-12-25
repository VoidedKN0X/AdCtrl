package com.vknxworks.adctrl.data.api

import com.vknxworks.adctrl.data.server.Server
import com.vknxworks.adctrl.data.server.ServerSecrets
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/** A stand-in AdGuard Home (this computer only) that takes a change and hangs up without an answer: it must have come once. */
class OnceTest {
    private val taken = CopyOnWriteArrayList<String>()

    @Test
    fun everyChangeWithoutAnAnswerGoesOutOnce() {
        ServerSocket(0, 20, InetAddress.getLoopbackAddress()).use { listener ->
            thread(isDaemon = true) {
                runCatching {
                    while (true) {
                        val s = listener.accept()
                        thread(isDaemon = true) { runCatching { s.use(::serve) } }
                    }
                }
            }
            val server = Server(id = "s1", name = "Home", url = "http://127.0.0.1:${listener.localPort}", username = "admin", allowHttp = true)
            val client = AghClient(server, OkHttpClient(), ServerSecrets("made-up"))
            val changes = mapOf<String, suspend () -> Unit>(
                "POST update" to { client.post("update") },
                "POST add_url" to { client.post("filtering/add_url", JsonObject(emptyMap())) },
                "PUT settings" to { client.put("safesearch/settings", JsonObject(emptyMap())) },
            )
            runBlocking {
                for ((name, change) in changes) {
                    // Answered first: the connection is kept, which is when the library repeats a request.
                    client.get("status")
                    val e = runCatching { change() }.exceptionOrNull()
                    assertTrue("$name: $e", e is AghError.NoAnswer)
                }
            }
            assertEquals(changes.keys.toList(), taken)
        }
    }

    private fun serve(s: Socket) {
        val input = s.getInputStream()
        while (true) {
            val head = StringBuilder()
            while (!head.endsWith("\r\n\r\n")) { val b = input.read(); if (b < 0) return; head.append(b.toChar()) }
            input.readNBytes(Regex("(?i)content-length: (\\d+)").find(head)?.groupValues?.get(1)?.toInt() ?: 0)
            if (!head.startsWith("GET")) {
                taken += "$head".substringBefore(" ") + " " + "$head".substringBefore(" HTTP/").substringAfterLast("/")
                return
            }
            s.getOutputStream().apply { write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\n{}".toByteArray()); flush() }
        }
    }
}
