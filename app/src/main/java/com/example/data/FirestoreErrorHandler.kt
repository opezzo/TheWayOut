package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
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
    val firestoreException = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    val rootError = firestoreException
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
    val providerIds = currentUser?.providerData?.map { it.providerId } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("isSignedIn", currentUser != null)
        put("userId", currentUser?.uid)
        put("providerIds", JSONArray(providerIds))
    }

    val errorInfoJson = JSONObject().apply {
        put("code", firestoreException?.code?.name ?: rootError.javaClass.simpleName)
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

fun formatUserFriendlyFirestoreError(
    exception: Throwable,
    fallback: String,
): String {
    val causes = generateSequence(exception) { it.cause }
    val firestoreException = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    if (firestoreException != null) {
        return when (firestoreException.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Cloud permission denied while saving. Please retry or sign in again if this persists."
            FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Your sign-in session expired. Please sign in with Google again."
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
            -> "Connection interrupted. Your progress is preserved — please try again."
            FirebaseFirestoreException.Code.ABORTED,
            FirebaseFirestoreException.Code.FAILED_PRECONDITION,
            -> "Save state refreshed concurrently — please retry."
            else -> fallback
        }
    }
    val msg = exception.localizedMessage?.trim().orEmpty()
    if (msg.contains("PERMISSION_DENIED", ignoreCase = true)) {
        return "Cloud permission denied while saving. Please retry or sign in again if this persists."
    }
    if (msg.contains("must be signed in", ignoreCase = true) ||
        msg.contains("UNAUTHENTICATED", ignoreCase = true)
    ) {
        return "Please sign in with Google before syncing cloud progress."
    }
    return msg.ifBlank { fallback }
}

