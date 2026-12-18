package com.example.data.firebase

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.util.Base64

sealed class GoogleAuthResult {
    data class Success(val user: FirebaseUser) : GoogleAuthResult()
    data object Cancelled : GoogleAuthResult()
    data object NoCredential : GoogleAuthResult()
    data class Error(val message: String) : GoogleAuthResult()
}

object GoogleAuthHelper {
    private const val TAG = "GoogleAuthHelper"

    private fun webClientId(context: Context): String {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        return if (resId != 0) context.getString(resId) else ""
    }

    private fun generateNonce(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    suspend fun attemptAutoSignIn(context: Context): GoogleAuthResult {
        val clientId = webClientId(context)
        if (clientId.isBlank()) {
            return GoogleAuthResult.NoCredential
        }
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .setNonce(generateNonce())
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val response = CredentialManager.create(context).getCredential(context, request)
            handleCredential(response.credential)
        } catch (_: NoCredentialException) {
            GoogleAuthResult.NoCredential
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Auto Google sign-in cancelled", e)
            GoogleAuthResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Auto Google sign-in unavailable: ${e.message}")
            GoogleAuthResult.NoCredential
        } catch (e: Exception) {
            Log.w(TAG, "Auto Google sign-in skipped", e)
            GoogleAuthResult.NoCredential
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): GoogleAuthResult {
        val clientId = webClientId(activityContext)
        if (clientId.isBlank()) {
            return GoogleAuthResult.Error("Google Sign-In client ID is not configured in google-services.json.")
        }
        return try {
            val signInOption = GetSignInWithGoogleOption.Builder(clientId)
                .setNonce(generateNonce())
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val response = CredentialManager.create(activityContext).getCredential(activityContext, request)
            handleCredential(response.credential)
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "User cancelled Google Sign-In", e)
            GoogleAuthResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google account available on device", e)
            GoogleAuthResult.Error("No Google account found on this device. Add one in Android Settings or continue offline.")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Google Sign-In failed", e)
            GoogleAuthResult.Error(e.localizedMessage ?: "Google Sign-In failed.")
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during Google Sign-In", e)
            GoogleAuthResult.Error(e.localizedMessage ?: "Could not complete Google Sign-In.")
        }
    }

    private suspend fun handleCredential(credential: androidx.credentials.Credential): GoogleAuthResult {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleIdCred.idToken, null)
            val authResult = FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await()
            val user = authResult.user
                ?: return GoogleAuthResult.Error("Firebase authentication returned no user.")
            return GoogleAuthResult.Success(user)
        }
        return GoogleAuthResult.Error("Unsupported credential type returned.")
    }

    suspend fun signOut(context: Context, onBeforeFirebaseSignOut: suspend () -> Unit = {}) {
        withContext(NonCancellable) {
            try {
                onBeforeFirebaseSignOut()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping listeners before sign-out", e)
            }
            try {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Could not clear Credential Manager state cleanly", e)
            }
            FirebaseAuth.getInstance().signOut()
        }
    }
}
