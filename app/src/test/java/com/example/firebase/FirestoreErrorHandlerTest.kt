package com.example.firebase

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.json.JSONObject

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class FirestoreErrorHandlerTest {

    @Test
    fun errorOutputDoesNotExposeAccountIdentifiersOrRawMessage() {
        val privateEmail = "player@example.com"
        val privateUid = "uid-secret-123"
        val privatePath = "users/$privateUid"
        val rawMessage = "Permission denied for $privateEmail at $privatePath"

        val result = handleFirestoreError(
            exception = IllegalStateException(rawMessage),
            operationType = OperationType.GET,
            path = privatePath,
        )

        assertFalse(result.contains(privateEmail))
        assertFalse(result.contains(privateUid))
        assertFalse(result.contains(rawMessage))

        val json = JSONObject(result)
        assertTrue(json.getString("error").contains("IllegalStateException"))
        assertTrue(json.getString("operationType") == "get")
        assertTrue(json.getString("pathType") == "users")
    }
}
