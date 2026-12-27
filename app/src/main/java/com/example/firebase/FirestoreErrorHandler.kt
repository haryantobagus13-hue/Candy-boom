package com.example.firebase

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?,
): String {
    val causes = generateSequence(exception) { it.cause }
    val firestoreError = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    val rootError = firestoreError
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    // Never log raw exception messages: SDK messages can contain document paths,
    // account identifiers, email addresses, or backend response details.
    val safeError = if (firestoreError != null) {
        "FirebaseFirestoreException:" + firestoreError.code.name
    } else {
        rootError::class.java.simpleName.ifBlank { "UnknownError" }
    }
    val safePathType = path
        ?.substringBefore('/')
        ?.takeIf { it.matches(Regex("^[A-Za-z0-9_-]{1,64}$")) }
        ?: "unknown"

    val jsonString = JSONObject().apply {
        put("error", safeError)
        put("operationType", operationType.value)
        put("pathType", safePathType)
    }.toString()

    Log.e("FirestoreError", "Firestore operation failed: $jsonString")
    return jsonString
}
