package com.example.data.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreSecurity"

    fun handleFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String?,
        auth: FirebaseAuth = FirebaseAuth.getInstance()
    ): Nothing {
        val currentUser = auth.currentUser
        val payload = JSONObject().apply {
            put("error", error.message ?: error::class.java.simpleName)
            put("operationType", operationType.value)
            put("path", path ?: JSONObject.NULL)
            put("authInfo", JSONObject().apply {
                put("userId", currentUser?.uid ?: JSONObject.NULL)
                put("email", currentUser?.email ?: JSONObject.NULL)
                put("emailVerified", currentUser?.isEmailVerified ?: JSONObject.NULL)
                put("isAnonymous", currentUser?.isAnonymous ?: JSONObject.NULL)
                put("providerId", currentUser?.providerData?.firstOrNull()?.providerId ?: JSONObject.NULL)
            })
        }
        Log.e(TAG, "Firestore Error: $payload", error)
        throw RuntimeException(payload.toString(), error)
    }

    fun logNonFatal(
        error: Throwable,
        operationType: OperationType,
        path: String?,
        auth: FirebaseAuth = FirebaseAuth.getInstance()
    ) {
        val currentUser = auth.currentUser
        val payload = JSONObject().apply {
            put("error", error.message ?: error::class.java.simpleName)
            put("operationType", operationType.value)
            put("path", path ?: JSONObject.NULL)
            put("userId", currentUser?.uid ?: JSONObject.NULL)
        }
        Log.w(TAG, "Firestore Non-Fatal Error: $payload", error)
    }
}
