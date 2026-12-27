package com.vknxworks.adctrl.data.api

import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps a refused sign-in from being sent over and over: AdGuard Home blocks an address after a few wrong passwords
 * (5 by default), and then the right one doesn't work either for a while.
 *
 * - The first time a sign-in is used, and again after half a minute without an answer, the status is asked first, alone; the
 *   others wait for how it ends. With a wrong password that is one request instead of one for every part of the page.
 * - Refused: nothing is sent with that sign-in any more, and every request fails at once with the same error. That ends
 *   when another password or username is saved, when you ask for it, or when you open the app anew ([again], [opened]).
 * - The checks in the background may run in a new process each time. [refused] keeps for them, by server, that the sign-in
 *   was refused, and they ask nothing until then.
 */
class SignInGate(private val refused: MutableSet<String> = ConcurrentHashMap.newKeySet(), private val now: () -> Long = System::nanoTime) {
    private class State {
        val first = Mutex()
        /** When the server last answered, and not with a refusal. Null: ask the status first. */
        @Volatile var goodAt: Long? = null
        /** The sign-in was refused with this. */
        @Volatile var refusal: AghError? = null
        /** How often the request that went first got no answer, and why the last time. */
        @Volatile var failed: Pair<Int, AghError?> = 0 to null
    }

    /** What is known since the last [again]. A request belongs to the round in which it read the password. */
    class Round internal constructor() {
        private val states = ConcurrentHashMap<String, Any>()
        /** When a sign-in was last refused in it. */
        @Volatile internal var refusedAt: Long? = null
        internal fun <T : Any> state(key: String, new: () -> T): T {
            @Suppress("UNCHECKED_CAST")
            return states.getOrPut(key, new) as T
        }
    }

    /** Take it before the password is read. */
    @Volatile var round = Round()
        private set

    /** You asked to try once more, or saved the sign-in again. One request goes first again. */
    fun again() = synchronized(this) {
        round = Round()
        refused.clear()
    }

    /**
     * You opened the app. The server's status is asked as soon as the app starts, before this: that request already is the one
     * more try, whether it is still under way or was refused a moment ago. Only an earlier refusal starts anew.
     */
    fun opened(): Unit = synchronized(this) {
        val at = round.refusedAt
        when {
            at == null -> refused.clear()
            now() - at >= JUST_NOW_NANOS -> again()
        }
    }

    /** One sign-in at one server. [byItself]: a check or a job that nobody is waiting for. */
    class SignIn(val id: String, val url: String, val username: String, val password: String, val byItself: Boolean = false)

    /** Runs [send], after [status] where that has to go first. [isStatus]: [send] asks the status itself. */
    suspend fun <T> pass(inRound: Round, signIn: SignIn, isStatus: Boolean, status: suspend () -> Unit, send: suspend () -> T): T {
        val id = signIn.id
        if (signIn.byItself && id in refused) throw AghError.Unauthorized()
        val state = inRound.state(key(signIn)) { State() }
        state.refusal?.let { throw it }
        if (!known(state)) {
            val before = state.failed.first
            state.first.withLock {
                state.refusal?.let { throw it }
                // While this one waited, the first one got no answer: the same for all, not one waiting time after the other.
                state.failed.let { (n, e) -> if (n != before && e != null) throw e }
                if (!known(state)) {
                    if (isStatus) return watched(inRound, id, state, first = true, send)
                    try {
                        watched(inRound, id, state, first = true, status)
                    } catch (e: AghError) {
                        if (!isOtherAnswer(e)) throw e
                    }
                }
            }
        }
        return watched(inRound, id, state, first = false, send)
    }

    /** Not for long: the password may be changed on the server meanwhile, and then a whole page would send the old one. */
    private fun known(state: State): Boolean = state.goodAt?.let { now() - it < KNOWN_NANOS } == true

    /** The server answered something else: the sign-in isn't what is wrong. */
    private fun isOtherAnswer(e: AghError) = (e is AghError.Server && e.code != 429) || e is AghError.Redirect || e is AghError.NotAdGuard

    private suspend fun <T> watched(inRound: Round, id: String, state: State, first: Boolean, send: suspend () -> T): T = try {
        send().also { good(inRound, id, state) }
    } catch (e: AghError) {
        when {
            e is AghError.Unauthorized || e is AghError.SignInRefused -> {
                state.refusal = e
                inCurrent(inRound) {
                    inRound.refusedAt = now()
                    refused.add(id)
                }
            }
            isOtherAnswer(e) -> good(inRound, id, state)
            // Only this path, or the address is blocked by now: the next request asks the status first.
            e is AghError.Forbidden || e is AghError.Server -> state.goodAt = null
            // No answer, or a connection that wasn't made: says nothing about the sign-in.
            first -> state.failed = state.failed.first + 1 to e
        }
        throw e
    }

    private fun good(inRound: Round, id: String, state: State) {
        state.goodAt = now()
        inCurrent(inRound) { refused.remove(id) }
    }

    /** An old request that ends after [again] says nothing about the sign-in that counts now. */
    private fun inCurrent(inRound: Round, what: () -> Unit) = synchronized(this) { if (inRound === round) what() }

    /** Never the password itself: it would stay in memory while the app is locked. */
    private fun key(s: SignIn): String =
        MessageDigest.getInstance("SHA-256").apply { listOf(s.url, s.username).forEach { update(it.toByteArray()); update(0) } }
            .digest(s.password.toByteArray()).joinToString("") { "%02x".format(it) }

    private companion object {
        const val KNOWN_NANOS = 30_000_000_000L
        const val JUST_NOW_NANOS = 5_000_000_000L
    }
}
