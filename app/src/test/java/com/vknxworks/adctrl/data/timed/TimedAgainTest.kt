package com.vknxworks.adctrl.data.timed

import com.vknxworks.adctrl.data.api.AghError
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimedAgainTest {
    @Test fun `a planned step comes again when AdGuard Home itself didn't answer`() {
        listOf(
            AghError.Unreachable(null), AghError.NoAnswer(null), AghError.NotAdGuard(), AghError.Redirect("https://login.example.org/"),
            AghError.UntrustedCertificate(null), AghError.PinMismatch(null), AghError.LoginLost(busy = true), AghError.Server(502, null), AghError.Server(503, null),
        ).forEach { assertTrue(it.javaClass.simpleName, TimedWorker.mayWorkLater(it)) }
    }

    @Test fun `a refusal is not sent again`() {
        listOf(
            AghError.Unauthorized(), AghError.SignInRefused(null), AghError.Forbidden(null), AghError.LoginLost(busy = false),
            AghError.ReadOnly(), AghError.CleartextRefused(), AghError.Server(400, null), AghError.Server(500, null),
        ).forEach { assertFalse(it.javaClass.simpleName, TimedWorker.mayWorkLater(it)) }
    }
}
