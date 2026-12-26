package com.vknxworks.adctrl.data.api

import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps a refused sign-in from being sent over and over: AdGuard Home blocks an address after a few wrong passwords
 * (5 by default), and then the right one doesn't work either for a while.
 *
 * - The first request with a sign-in, also after half a minute without one, goes alone; the others wait for how it ends. With a wrong password that is one
 *   request instead of one for every part of the page.
 * - Refused: nothing is sent with that sign-in any more, and every request fails at once with the same error. That ends
 *   when another password or username is saved, when you ask for it, or when you open the app anew ([again]).
 * - The checks in the background may run in a new process each time. [refused] keeps for them, by server, that the sign-in
 *   was refused, and they ask nothing until then.
 */
class SignInGate(private val refused: MutableSet<String> = ConcurrentHashMap.newKeySet(), private val now: () -> Long = System::nanoTime) {
    private class State {
        val first = Mutex()
        /** When a request last ended, and not with a refusal. Null: none did yet. */
        @Volatile var goodAt: Long? = null
        @Volatile var isRefused = false
        /** The last time the server couldn't be reached, and how. */
        @Volatile var noServer: Pair<Long, AghError.Unreachable>? = null
    }

    private val states = ConcurrentHashMap<String, State>()

    /** You asked to try once more, or saved the sign-in again. One request goes first again. */
    fun again() {
        states.clear()
        refused.clear()
    }

    /** [byItself]: a check or a job that nobody is waiting for. */
    suspend fun <T> pass(id: String, url: String, username: String, password: String, byItself: Boolean = false, send: suspend () -> T): T {
        if (byItself && id in refused) throw AghError.Unauthorized()
        val state = states.getOrPut(key(url, username, password)) { State() }
        if (!known(state) && !state.isRefused) {
            val since = now()
            state.first.withLock {
                // While this one waited, the server couldn't be reached: the same for all, not one waiting time after the other.
                state.noServer?.let { (at, e) -> if (at >= since) throw e }
                if (!known(state) && !state.isRefused) return watched(id, state, send)
            }
        }
        if (state.isRefused) throw AghError.Unauthorized()
        return watched(id, state, send)
    }

    /** Not for long: the password may be changed on the server meanwhile, and then a whole page would send the old one. */
    private fun known(state: State): Boolean = state.goodAt?.let { now() - it < KNOWN_NANOS } == true

    private suspend fun <T> watched(id: String, state: State, send: suspend () -> T): T = try {
        send().also { state.goodAt = now(); refused.remove(id) }
    } catch (e: AghError.Unauthorized) {
        state.isRefused = true
        refused.add(id)
        throw e
    } catch (e: AghError.Unreachable) {
        state.noServer = now() to e
        throw e
    } catch (e: AghError) {
        // Another answer: the sign-in isn't what is wrong.
        state.goodAt = now()
        throw e
    }

    /** Never the password itself: it would stay in memory while the app is locked. */
    private fun key(url: String, username: String, password: String): String =
        MessageDigest.getInstance("SHA-256").apply { listOf(url, username).forEach { update(it.toByteArray()); update(0) } }
            .digest(password.toByteArray()).joinToString("") { "%02x".format(it) }

    private companion object {
        const val KNOWN_NANOS = 30_000_000_000L
    }
}
