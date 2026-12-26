package com.vknxworks.adctrl.data.api

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnotherOnesTest {
    @Test fun adGuardHomesOwnRefusals() {
        for (text in listOf("", "Forbidden", "Forbidden\n", "auth: blocked for 15m0s")) assertFalse(text, isAnotherOnes(text, false))
    }

    @Test fun aProxysRefusals() {
        for (text in listOf("<html>Sign in</html>", "\n <!DOCTYPE html>", "<a href=\"https://auth.example.org\">401 Unauthorized</a>", """{"error":"login_required"}""")) {
            assertTrue(text, isAnotherOnes(text, false))
        }
        assertTrue("it asks for a sign-in of its own", isAnotherOnes("", true))
    }
}
