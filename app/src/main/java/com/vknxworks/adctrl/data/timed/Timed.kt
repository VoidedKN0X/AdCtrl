package com.vknxworks.adctrl.data.timed

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.vknxworks.adctrl.container
import com.vknxworks.adctrl.data.api.AghClient
import com.vknxworks.adctrl.data.api.AghError
import com.vknxworks.adctrl.data.api.FilteringStatus
import com.vknxworks.adctrl.data.notify.CheckNetwork
import com.vknxworks.adctrl.data.rules.RulesApi
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/** A protection pause planned for a time of day on one server. Nothing personal: kept as plain preferences. */
data class ScheduledPause(
    /** Local time of day, in minutes since midnight. */
    val minuteOfDay: Int,
    val durationMs: Long,
    /** Every day at that time, or only the next time. */
    val daily: Boolean,
    /** The next start, ms since the epoch. */
    val nextAtMs: Long,
    /** How the last run went: "" (not run yet or fine), "missed", "sealed", "failed". */
    val lastResult: String = "",
)

/** The scheduled pauses, one per server at most. */
object ScheduledPauses {
    private fun prefs(context: Context) = context.getSharedPreferences("scheduled_pause", Context.MODE_PRIVATE)

    fun get(context: Context, serverId: String): ScheduledPause? {
        val p = prefs(context)
        val minute = p.getInt("$serverId.minute", -1)
        if (minute !in 0 until 1440) return null
        return ScheduledPause(minute, p.getLong("$serverId.duration", 0), p.getBoolean("$serverId.daily", false), p.getLong("$serverId.next", 0), p.getString("$serverId.result", "").orEmpty())
    }

    fun put(context: Context, serverId: String, s: ScheduledPause) {
        prefs(context).edit()
            .putInt("$serverId.minute", s.minuteOfDay)
            .putLong("$serverId.duration", s.durationMs)
            .putBoolean("$serverId.daily", s.daily)
            .putLong("$serverId.next", s.nextAtMs)
            .putString("$serverId.result", s.lastResult)
            .apply()
    }

    fun clear(context: Context, serverId: String) {
        prefs(context).edit()
            .remove("$serverId.minute").remove("$serverId.duration").remove("$serverId.daily").remove("$serverId.next").remove("$serverId.result")
            .apply()
    }

    /** Plans a pause at [minuteOfDay] for [durationMs] on [serverId] and queues the job for it. */
    fun schedule(context: Context, serverId: String, minuteOfDay: Int, durationMs: Long, daily: Boolean) {
        val now = System.currentTimeMillis()
        val next = PauseTimes.nextStart(minuteOfDay, now, ZoneId.systemDefault())
        put(context, serverId, ScheduledPause(minuteOfDay, durationMs, daily, next))
        TimedWorker.enqueuePause(context, serverId, next - now)
    }

    /** After a daily pause ran (or was missed): the same time tomorrow. */
    fun scheduleNextDay(context: Context, serverId: String, s: ScheduledPause, result: String) {
        val now = System.currentTimeMillis()
        // A minute past now, so a job that ran on the dot plans tomorrow's pause, not today's again.
        val next = PauseTimes.nextStart(s.minuteOfDay, now + 60_000L, ZoneId.systemDefault())
        put(context, serverId, s.copy(nextAtMs = next, lastResult = result))
        TimedWorker.enqueuePause(context, serverId, next - now)
    }

    fun cancel(context: Context, serverId: String) {
        clear(context, serverId)
        TimedWorker.cancelPause(context, serverId)
    }
}

/**
 * The two timed jobs, both set up by the user on the phone and both running once, at a set time, with
 * a network connection:
 *
 *  - "pause": pause protection on one server for the planned duration (see [ScheduledPauses]);
 *  - "resume": delete the client pauses that have ended from one server's custom rules (see [ClientPause]).
 *
 * Unlike the background checks these change something on the server, through [com.vknxworks.adctrl.data.server.Sessions.timedClient].
 * A server in read-only mode is left alone. While the password is sealed by the app lock, the pause job
 * can't sign in and tries again later; the resume job signs in with the copy of the password kept for it
 * ([PauseSecrets]). Without an answer from AdGuard Home the job comes again after 2, 4, 6… minutes, at most
 * 5 hours apart: the pause job for as long as the planned pause lasts, the resume job until it's done. When ending a
 * client pause hasn't worked after [MAX_ATTEMPTS] more tries (2 hours and 36 minutes), a notification says so
 * ([PauseStuck]). AdCtrl also removes ended client pauses whenever it is opened.
 * On a Wi-Fi with a sign-in page of its own nothing is sent; the job comes again once you have signed in there.
 * Android may run the job some minutes late while the phone sleeps.
 */
class TimedWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val c = applicationContext.container
        val serverId = inputData.getString(KEY_SERVER) ?: return Result.success()
        val kind = inputData.getString(KEY_KIND) ?: return Result.success()
        val server = c.sessions.servers.value.firstOrNull { it.id == serverId }
        // The list can't be read now: that doesn't mean that the server is gone, so nothing of it is forgotten.
        if (server == null && c.serverStore.damaged) return Result.retry()
        if (server == null) {
            ScheduledPauses.clear(applicationContext, serverId)
            return Result.success()
        }
        // Nothing can be reached before you signed in there. Not one of the tries: the job waits until Android reaches the internet.
        if (CheckNetwork.asksToSignIn(applicationContext)) {
            enqueueAfterSignIn(applicationContext, kind, serverId)
            return Result.success()
        }
        val sealed = c.serverStore.sealedNow(serverId)
        return try {
            when (kind) {
                KIND_PAUSE -> pause(serverId, if (sealed) null else c.sessions.timedClient(server))
                else -> {
                    // Sealed by the app lock, or it can't be opened any more: sign in with the copy kept for this job only (see PauseSecrets).
                    val api = if (!sealed && !c.serverStore.secrets(serverId, wait = true).unreadable) {
                        c.sessions.timedClient(server)
                    } else {
                        PauseSecrets.read(applicationContext, serverId)?.let { c.sessions.pauseEndClient(server, it) }
                    }
                    if (api == null) resumeLater(server, giveUp = true) else resume(serverId, api)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: AghError) {
            // A pause until the same time, or rules that are read first, can safely be sent again later.
            if (!mayWorkLater(e)) return failed(kind, server, e)
            if (kind == KIND_PAUSE) pauseFailed(serverId, "failed", retry = true) else resumeLater(server, giveUp = false)
        } catch (e: Exception) {
            failed(kind, server, e)
        }
    }

    private fun failed(kind: String, server: com.vknxworks.adctrl.data.server.Server, e: Exception): Result =
        if (kind == KIND_PAUSE) {
            pauseFailed(server.id, "failed", retry = false)
        } else {
            PauseStuck.notify(applicationContext, server)
            Result.failure()
        }

    /**
     * Ending a client pause didn't work this time: try again later, and say so in a notification when it has gone on for a
     * while. [giveUp]: end there, because only opening AdCtrl helps.
     */
    private fun resumeLater(server: com.vknxworks.adctrl.data.server.Server, giveUp: Boolean): Result {
        if (runAttemptCount == MAX_ATTEMPTS || (giveUp && runAttemptCount > MAX_ATTEMPTS)) PauseStuck.notify(applicationContext, server)
        return if (giveUp && runAttemptCount >= MAX_ATTEMPTS) Result.failure() else Result.retry()
    }

    /** The pause couldn't be sent: try again while it would still make sense, else note it and plan the next day. */
    private fun pauseFailed(serverId: String, result: String, retry: Boolean): Result {
        val s = ScheduledPauses.get(applicationContext, serverId) ?: return Result.success()
        val left = PauseTimes.remaining(s.nextAtMs, s.durationMs, System.currentTimeMillis())
        if (retry && left > 0) return Result.retry()
        if (s.daily) ScheduledPauses.scheduleNextDay(applicationContext, serverId, s, result) else ScheduledPauses.put(applicationContext, serverId, s.copy(lastResult = result))
        return Result.success()
    }

    private suspend fun pause(serverId: String, api: AghClient?): Result {
        val s = ScheduledPauses.get(applicationContext, serverId) ?: return Result.success()
        val now = System.currentTimeMillis()
        // Queued for an older plan (the time was changed since): the job for the new plan does it.
        if (now < s.nextAtMs - EARLY_MS) return Result.success()
        val left = PauseTimes.remaining(s.nextAtMs, s.durationMs, now)
        if (left <= 0) {
            val why = if (runAttemptCount == 0) "missed" else if (api == null) "sealed" else "failed"
            return pauseFailed(serverId, why, retry = false)
        }
        if (api == null) return pauseFailed(serverId, "sealed", retry = true)
        // POST /control/protection: off for a set time; AdGuard Home switches it back on by itself.
        api.post("protection", buildJsonObject { put("enabled", false); put("duration", left) })
        if (s.daily) ScheduledPauses.scheduleNextDay(applicationContext, serverId, s, "") else ScheduledPauses.clear(applicationContext, serverId)
        return Result.success()
    }

    private suspend fun resume(serverId: String, api: AghClient): Result {
        val next = endClientPauses(api)
        if (next != null) enqueueResume(applicationContext, serverId, next - System.currentTimeMillis())
        // No pause left: the password copy for this job goes.
        PauseSecrets.afterPausesChanged(applicationContext, serverId, next)
        PauseStuck.cancel(applicationContext, serverId)
        return Result.success()
    }

    companion object {
        const val KEY_SERVER = "server"
        const val KEY_KIND = "kind"
        const val KIND_PAUSE = "pause"
        const val KIND_RESUME = "resume"
        private const val MAX_ATTEMPTS = 12
        private const val EARLY_MS = 60_000L

        /** No answer, or one that isn't AdGuard Home's own, such as from a proxy or another network: it may work later. */
        internal fun mayWorkLater(e: AghError): Boolean = when (e) {
            is AghError.Unreachable, is AghError.NoAnswer, is AghError.NotAdGuard, is AghError.Redirect -> true
            is AghError.UntrustedCertificate, is AghError.PinMismatch -> true
            // A proxy in front of AdGuard Home that can't reach it right now.
            is AghError.Server -> e.code in 502..504
            // The phone's secure storage only didn't answer.
            is AghError.LoginLost -> e.busy
            else -> false
        }

        private fun name(kind: String, serverId: String) = "adctrl-$kind-$serverId"

        private fun enqueue(context: Context, kind: String, serverId: String, delayMs: Long) =
            enqueue(context, kind, serverId, delayMs, CheckNetwork.constraints, ExistingWorkPolicy.REPLACE)

        /** The same job once more, after the one that runs now, when the phone has a network that reaches the internet. */
        private fun enqueueAfterSignIn(context: Context, kind: String, serverId: String) = enqueue(
            context, kind, serverId, 60_000L,
            Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build(), ExistingWorkPolicy.APPEND_OR_REPLACE,
        )

        private fun enqueue(context: Context, kind: String, serverId: String, delayMs: Long, constraints: Constraints, policy: ExistingWorkPolicy) {
            val request = OneTimeWorkRequestBuilder<TimedWorker>()
                .setInitialDelay(delayMs.coerceAtLeast(0), TimeUnit.MILLISECONDS)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 2, TimeUnit.MINUTES)
                .setInputData(workDataOf(KEY_SERVER to serverId, KEY_KIND to kind))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(name(kind, serverId), policy, request)
        }

        fun enqueuePause(context: Context, serverId: String, delayMs: Long) = enqueue(context, KIND_PAUSE, serverId, delayMs)

        fun cancelPause(context: Context, serverId: String) {
            WorkManager.getInstance(context).cancelUniqueWork(name(KIND_PAUSE, serverId))
        }

        /** Queues the job that ends client pauses on [serverId], [delayMs] from now (a little after the pause ends). */
        fun enqueueResume(context: Context, serverId: String, delayMs: Long) =
            enqueue(context, KIND_RESUME, serverId, delayMs + 5_000L)

        /**
         * Deletes the client pauses that have ended from the server's custom rules (one read, and one
         * write only when there is something to delete). Returns when the next pause ends, or null.
         */
        suspend fun endClientPauses(api: AghClient): Long? {
            val rules = api.get("filtering/status", FilteringStatus.serializer()).userRules
            val cleaned = ClientPause.removeExpired(rules, System.currentTimeMillis())
            if (cleaned !== rules) api.post("filtering/set_rules", RulesApi.setRulesBody(cleaned))
            return ClientPause.nextEnd(cleaned)
        }
    }
}
