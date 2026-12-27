package com.vknxworks.adctrl.ui.components

import android.content.Context
import com.vknxworks.adctrl.R
import com.vknxworks.adctrl.data.api.AghError
import com.vknxworks.adctrl.data.api.AghVersion

/** What a change on several servers says about the ones where it didn't work ([some]) and the ones that gave no answer. */
fun failedOnSome(context: Context, some: Int, failed: List<Pair<com.vknxworks.adctrl.data.server.Server, AghError>>): String {
    val (unknown, sure) = failed.partition { it.second is AghError.NoAnswer }
    return listOfNotNull(
        if (sure.isEmpty()) null else context.getString(some, sure.joinToString(", ") { it.first.name }) + ".",
        if (unknown.isEmpty()) null else context.getString(R.string.error_no_answer, unknown.joinToString(", ") { it.first.name }),
    ).joinToString(" ").let { if (unknown.isEmpty()) it.dropLast(1) else it }
}

/** A message for [e] the user can act on, from strings.xml. [host] names the server in the message. */
fun errorMessage(context: Context, e: Throwable, host: String): String {
    val base = when (e) {
        is AghError.Unreachable -> context.getString(R.string.error_unreachable, host)
        is AghError.NoAnswer -> context.getString(R.string.error_no_answer, host)
        is AghError.UntrustedCertificate -> context.getString(R.string.error_untrusted_cert, host)
        is AghError.PinMismatch -> context.getString(R.string.error_pin_mismatch, host)
        is AghError.Unauthorized -> context.getString(R.string.error_bad_login)
        is AghError.SignInRefused -> context.getString(R.string.error_sign_in_refused)
        is AghError.LoginLost -> context.getString(if (e.busy) R.string.error_login_busy else R.string.error_login_lost, host)
        is AghError.Forbidden -> context.getString(R.string.error_forbidden)
        is AghError.NotAdGuard -> context.getString(R.string.error_not_adguard, host)
        is AghError.Redirect -> if (e.location.isNullOrBlank()) context.getString(R.string.error_redirect, host)
        else context.getString(R.string.error_redirect_to, host, e.location)
        is AghError.TooOld -> context.getString(R.string.error_too_old, e.version, AghVersion.MINIMUM.raw)
        is AghError.CleartextRefused -> context.getString(R.string.error_cleartext, host)
        is AghError.BlockedHost -> context.getString(R.string.error_blocked_host)
        is AghError.ReadOnly -> context.getString(R.string.error_read_only)
        is AghError.Cancelled -> context.getString(R.string.error_cancelled)
        is AghError.TimedPauseUnsupported -> context.getString(R.string.error_timed_pause, host)
        is AghError.Incomplete -> context.getString(R.string.error_incomplete, host)
        is AghError.Gone -> context.getString(R.string.error_gone)
        is AghError.LastAllowed -> context.getString(R.string.error_last_allowed)
        is AghError.RulesChanged -> context.getString(R.string.rules_changed_title)
        is AghError.Server -> context.getString(R.string.error_server, e.code)
        else -> context.getString(R.string.error_generic)
    }
    // AdGuard Home's own wording helps for refused and failed requests; network errors' detail is noise.
    val detail = when (e) {
        is AghError.Forbidden, is AghError.SignInRefused, is AghError.Server -> e.detail
        else -> null
    }
    return if (detail.isNullOrBlank()) base else context.getString(R.string.error_with_detail, base, detail)
}
