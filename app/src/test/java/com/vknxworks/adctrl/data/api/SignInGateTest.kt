package com.vknxworks.adctrl.data.api

import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignInGateTest {
    private val refused = mutableSetOf<String>()
    private var gate = SignInGate(refused) { clock }
    private var clock = 0L
    private val sent = AtomicInteger()

    private suspend fun ask(password: String = "old", right: String = "new", problem: AghError? = null, byItself: Boolean = false): Result<String> = runCatching {
        gate.pass("a", "http://192.168.0.10", "alice", password, byItself) {
            sent.incrementAndGet()
            delay(30)
            if (problem != null) throw problem
            if (password != right) throw AghError.Unauthorized()
            "ok"
        }
    }

    private suspend fun many(password: String = "old", right: String = "new", problem: AghError? = null) = coroutineScope {
        List(10) { async(Dispatchers.Default) { ask(password, right, problem) } }.awaitAll()
    }

    @Test fun `a wrong password goes out once for a whole page, and never again by itself`() = runBlocking {
        assertTrue(many().all { it.exceptionOrNull() is AghError.Unauthorized })
        assertTrue(many().all { it.exceptionOrNull() is AghError.Unauthorized })
        assertEquals(1, sent.get())
    }

    @Test fun `Retry sends one more, and all of them once it is right`() = runBlocking {
        many()
        gate.again()
        many()
        assertEquals(2, sent.get())
        gate.again()
        assertTrue(many(right = "old").all { it.getOrNull() == "ok" })
        assertEquals(12, sent.get())
    }

    @Test fun `another password is tried at once`() = runBlocking {
        many()
        assertEquals("ok", ask("new").getOrNull())
        assertEquals(2, sent.get())
    }

    @Test fun `a password that stops being right is refused once more at most per request under way`() = runBlocking {
        assertEquals("ok", ask("old", right = "old").getOrNull())
        ask("old")
        ask("old")
        assertEquals(2, sent.get())
    }

    @Test fun `a check in the background asks nothing until you open the app or save the sign-in`() = runBlocking {
        assertTrue(ask(byItself = true).isFailure)
        // The next check runs in a new process.
        gate = SignInGate(refused)
        assertTrue(ask(byItself = true).exceptionOrNull() is AghError.Unauthorized)
        assertEquals(1, sent.get())
        // The app is opened: one request.
        gate = SignInGate(refused)
        gate.again()
        many()
        assertEquals(2, sent.get())
        gate.again()
        assertEquals("ok", ask("new", byItself = true).getOrNull())
        assertTrue(refused.isEmpty())
    }

    @Test fun `a password changed on the server while the app is open goes out once, not with the whole page`() = runBlocking {
        many(right = "old")
        sent.set(0)
        clock += 31_000_000_000L
        assertTrue(many().all { it.exceptionOrNull() is AghError.Unauthorized })
        assertEquals(1, sent.get())
    }

    @Test fun `without a server the others don't wait one after the other`() = runBlocking {
        val start = System.nanoTime()
        assertTrue(many(problem = AghError.Unreachable(null)).all { it.exceptionOrNull() is AghError.Unreachable })
        assertTrue(sent.get() in 1..9)
        assertTrue((System.nanoTime() - start) / 1_000_000 < 250)
    }
}
