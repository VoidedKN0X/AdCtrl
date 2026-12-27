package com.vknxworks.adctrl.data.notify

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.vknxworks.adctrl.AppContainer
import com.vknxworks.adctrl.MainActivity
import com.vknxworks.adctrl.R
import com.vknxworks.adctrl.ui.theme.PulseAccent
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * The live countdown: while protection on the active server is paused for a set time, an ongoing
 * notification counts down to the moment it comes back on. From Android 16's first minor release on it asks to be shown as a Live
 * Update, so the time left also shows as a chip in the status bar and on the lock screen. It ends on its
 * own when the pause runs out, and goes away as soon as protection is back on. The lock-screen version
 * leaves out the server's name. Off in Settings with "Live countdown".
 */
object LivePause {
    const val CHANNEL = "live"
    private const val TAG = "live-pause"
    private const val ID = 7301

    /** Starts following the Overview state for the app's lifetime. */
    fun follow(c: AppContainer) {
        c.appScope.launch {
            combine(c.overview.state, c.sessions.active) { st, active ->
                val server = active?.server
                val paused = server != null && st.snapshot.serverId == server.id && st.snapshot.status?.protectionEnabled == false
                if (paused && st.pausedUntil > 0) server!!.name to st.pausedUntil else null
            }.distinctUntilChanged().collect { show(c.context, it?.first, it?.second ?: 0L) }
        }
    }

    /** Shows or removes the countdown again, after the setting changed. */
    fun refresh(c: AppContainer) {
        val st = c.overview.state.value
        val server = c.sessions.active.value?.server
        val paused = server != null && st.snapshot.serverId == server.id && st.snapshot.status?.protectionEnabled == false
        show(c.context, if (paused) server?.name else null, if (paused) st.pausedUntil else 0L)
    }

    private fun show(context: Context, serverName: String?, until: Long) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        PulseAccent.loadSwitches(context)
        val now = System.currentTimeMillis()
        if (serverName == null || until <= now || !PulseAccent.liveCountdown || !Notifier.canPost(context)) {
            nm.cancel(TAG, ID)
            return
        }
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.ch_live), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = context.getString(R.string.ch_live_desc)
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
            },
        )
        val intent = Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP }
        val pending = PendingIntent.getActivity(context, ID, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        fun base() = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.notification_accent))
            .setContentTitle(context.getString(R.string.live_paused_title))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_STATUS)
            .setWhen(until)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setTimeoutAfter(until - now)
        val public = base().setContentText(context.getString(R.string.live_paused_public)).build()
        val builder = base()
            .setContentText(context.getString(R.string.live_paused_text, serverName))
            .setContentIntent(pending)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            // Exists from Android 16's first minor release on (API 36.1); calling it on 36.0 fails, and no countdown came.
            if (Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1) builder.setRequestPromotedOngoing(true)
            builder.setShortCriticalText(context.getString(R.string.live_paused_chip))
        }
        try {
            nm.notify(TAG, ID, builder.build())
        } catch (_: SecurityException) {
        }
    }
}
