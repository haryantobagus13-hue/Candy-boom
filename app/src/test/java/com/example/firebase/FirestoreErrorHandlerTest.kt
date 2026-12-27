package com.example.firebase

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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
        assertEquals("get", json.getString("operationType"))
        assertEquals("users", json.getString("pathType"))
    }

    @Test
    fun missingPathUsesSafeFallback() {
        val result = handleFirestoreError(
            exception = IllegalArgumentException("private diagnostic text"),
            operationType = OperationType.WRITE,
            path = null,
        )

        assertFalse(result.contains("private diagnostic text"))
        val json = JSONObject(result)
        assertEquals("unknown", json.getString("pathType"))
        assertEquals("write", json.getString("operationType"))
    }
}
