package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "GoogleAuthHelper"

sealed interface AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult
    data object Cancelled : AuthResult
    data object NoCredentials : AuthResult
    data class Error(val message: String) : AuthResult
}

fun Context?.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

suspend fun attemptAutoSignIn(
    activity: Activity,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
): AuthResult {
    val webClientId = activity.getString(R.string.default_web_client_id)
    val credentialManager = CredentialManager.create(activity)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setServerClientId(webClientId)
        .setFilterByAuthorizedAccounts(true)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return executeCredentialSignIn(activity, credentialManager, request, auth)
}

suspend fun onGoogleSignInClicked(
    activity: Activity,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
): AuthResult {
    val webClientId = activity.getString(R.string.default_web_client_id)
    val credentialManager = CredentialManager.create(activity)
    val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    return executeCredentialSignIn(activity, credentialManager, request, auth)
}

private suspend fun executeCredentialSignIn(
    activity: Activity,
    credentialManager: CredentialManager,
    request: GetCredentialRequest,
    auth: FirebaseAuth
): AuthResult {
    return try {
        val result: GetCredentialResponse = credentialManager.getCredential(
            context = activity,
            request = request
        )
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user
                ?: return AuthResult.Error("Sign-in succeeded without a Firebase user profile.")
            AuthResult.Success(user)
        } else {
            AuthResult.Error("Unexpected credential type received.")
        }
    } catch (e: GetCredentialCancellationException) {
        Log.d(TAG, "User cancelled Google Sign-In", e)
        AuthResult.Cancelled
    } catch (e: NoCredentialException) {
        Log.w(TAG, "No authorized Google credentials available", e)
        AuthResult.NoCredentials
    } catch (e: GetCredentialException) {
        Log.e(TAG, "Credential Manager sign-in failed", e)
        AuthResult.Error(e.errorMessage?.toString() ?: "Google Sign-In failed. Please try again.")
    } catch (e: GoogleIdTokenParsingException) {
        Log.e(TAG, "Invalid Google ID token response", e)
        AuthResult.Error("Invalid Google ID token received.")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Firebase credential sign-in failed", e)
        AuthResult.Error(e.localizedMessage ?: "Sign-in failed. Please try again.")
    }
}

suspend fun signOut(
    context: Context,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    withContext(NonCancellable) {
        auth.signOut()
        try {
            CredentialManager.create(context)
                .clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w(TAG, "Failed to clear credential state on sign-out", e)
        }
    }
}
