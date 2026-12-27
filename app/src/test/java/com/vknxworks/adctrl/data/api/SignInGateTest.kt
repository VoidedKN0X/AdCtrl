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

    private suspend fun ask(
        password: String = "old", right: String = "new", problem: AghError? = null, byItself: Boolean = false,
        status: AghError? = problem, isStatus: Boolean = false, round: SignInGate.Round = gate.round, meanwhile: () -> Unit = {},
    ): Result<String> = runCatching {
        suspend fun answer(problem: AghError?): String {
            sent.incrementAndGet()
            delay(30)
            meanwhile()
            if (problem != null) throw problem
            if (password != right) throw AghError.Unauthorized()
            return "ok"
        }
        gate.pass(round, SignInGate.SignIn("a", "http://192.168.0.10", "alice", password, byItself), isStatus, { answer(status) }) { answer(if (isStatus) status else problem) }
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
        assertEquals(2 + 1 + 10, sent.get())
    }

    @Test fun `another password is tried at once`() = runBlocking {
        many()
        assertEquals("ok", ask("new").getOrNull())
        assertEquals(1 + 2, sent.get())
    }

    @Test fun `a password that stops being right is refused once more at most per request under way`() = runBlocking {
        assertEquals("ok", ask("old", right = "old").getOrNull())
        ask("old")
        ask("old")
        assertEquals(2 + 1, sent.get())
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
        // Nothing was answered: again one goes first.
        sent.set(0)
        many(problem = AghError.UntrustedCertificate(null))
        assertTrue(sent.get() in 1..9)
        assertTrue((System.nanoTime() - start) / 1_000_000 < 250)
    }

    @Test fun `403 or 429 to the status is a refusal, for the whole page`() = runBlocking {
        assertTrue(many(problem = AghError.SignInRefused("blocked")).all { it.exceptionOrNull() is AghError.SignInRefused })
        assertTrue(many().all { it.exceptionOrNull() is AghError.SignInRefused })
        assertEquals(1, sent.get())
        assertEquals(setOf("a"), refused)
    }

    @Test fun `403 or 429 to another path only lets the next one ask the status first`() = runBlocking {
        for (e in listOf(AghError.Forbidden(null), AghError.Server(429, null))) {
            gate.again()
            sent.set(0)
            ask(right = "old", problem = e, status = null)
            assertEquals(2, sent.get())
            assertTrue(refused.isEmpty())
            assertEquals("ok", ask(right = "old").getOrNull())
            assertEquals(4, sent.get())
            assertEquals("ok", ask(right = "old").getOrNull())
            assertEquals(5, sent.get())
        }
    }

    @Test fun `another answer to the status doesn't hold up the page`() = runBlocking {
        assertEquals("ok", ask(right = "old", status = AghError.Server(500, null)).getOrNull())
        assertEquals(2, sent.get())
    }

    @Test fun `only an answer counts as one`() = runBlocking {
        for (e in listOf(AghError.NoAnswer(null), AghError.Unreachable(null), AghError.UntrustedCertificate(null), AghError.PinMismatch(null))) {
            gate.again()
            sent.set(0)
            ask(problem = e, isStatus = true)
            assertTrue(many().all { it.exceptionOrNull() is AghError.Unauthorized })
            assertEquals(2, sent.get())
        }
    }

    @Test fun `an old request that is refused after Retry or a new password doesn't silence the checks in the background`() = runBlocking {
        ask(right = "old", isStatus = true)
        // The server took another password, and that was saved here while the request was still under way.
        assertTrue(ask(meanwhile = { gate.again() }).exceptionOrNull() is AghError.Unauthorized)
        assertTrue(refused.isEmpty())
        assertEquals("ok", ask("new", byItself = true).getOrNull())
        // It had read the old password before the new one was saved, and starts only now.
        val old = gate.round
        gate.again()
        assertTrue(ask(round = old).isFailure)
        assertTrue(refused.isEmpty())
        assertEquals("ok", ask("new", byItself = true).getOrNull())
    }

    @Test fun `an old request that ends well after a refusal doesn't wake them either`() = runBlocking {
        ask(right = "old", isStatus = true)
        ask(right = "old", isStatus = true, meanwhile = { gate.again(); refused.add("a") })
        assertEquals(setOf("a"), refused)
    }

    @Test fun `opening the app while the status is being asked already sends the sign-in once`() = runBlocking {
        refused.add("a")
        assertTrue(ask(isStatus = true, meanwhile = { gate.opened() }).isFailure)
        assertTrue(many().all { it.exceptionOrNull() is AghError.Unauthorized })
        assertEquals(1, sent.get())
        assertEquals(setOf("a"), refused)
    }

    @Test fun `opening the app a moment after the start's request was refused sends nothing more`() = runBlocking {
        ask(isStatus = true)
        clock += 20_000_000
        gate.opened()
        assertTrue(many().all { it.exceptionOrNull() is AghError.Unauthorized })
        assertEquals(1, sent.get())
        assertEquals(setOf("a"), refused)
    }

    @Test fun `opening the app some seconds after a refusal tries once more`() = runBlocking {
        many()
        clock += 6_000_000_000
        gate.opened()
        assertTrue(refused.isEmpty())
        many()
        assertEquals(2, sent.get())
    }

    @Test fun `opening the app long after a check in the background was refused tries once more`() = runBlocking {
        assertTrue(ask(byItself = true).isFailure)
        clock += 3_600_000_000_000
        assertTrue(ask(byItself = true).isFailure)
        assertEquals(1, sent.get())
        gate.opened()
        assertTrue(refused.isEmpty())
        many()
        assertEquals(2, sent.get())
    }
}
