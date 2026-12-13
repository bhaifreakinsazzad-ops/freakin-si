package com.example.data.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val user = auth.currentUser
    val payload = JSONObject().apply {
        put("error", error.message ?: "Unknown Firestore error")
        put("operationType", operationType.name.lowercase())
        put("path", path ?: JSONObject.NULL)
        put(
            "authInfo",
            JSONObject().apply {
                put("userId", user?.uid ?: JSONObject.NULL)
                put("email", user?.email ?: JSONObject.NULL)
                put("emailVerified", user?.isEmailVerified ?: false)
                put("isAnonymous", user?.isAnonymous ?: false)
                put("tenantId", user?.tenantId ?: JSONObject.NULL)
                val providers = JSONArray().apply {
                    user?.providerData?.forEach { info ->
                        put(
                            JSONObject().apply {
                                put("providerId", info.providerId)
                                put("displayName", info.displayName ?: JSONObject.NULL)
                                put("email", info.email ?: JSONObject.NULL)
                                put("photoUrl", info.photoUrl?.toString() ?: JSONObject.NULL)
                            }
                        )
                    }
                }
                put("providerInfo", providers)
            }
        )
    }.toString()
    Log.e("FirestoreError", "Firestore Error: $payload", error)
}
