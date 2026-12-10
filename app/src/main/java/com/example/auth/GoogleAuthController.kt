package com.example.auth

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class NoorixAuthState(
    val isSignedIn: Boolean = false,
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val isEmailVerified: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class GoogleAuthController(private val application: Application) {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val credentialManager: CredentialManager by lazy { CredentialManager.create(application) }

    private val _authState = MutableStateFlow(snapshotUser(runCatching { auth.currentUser }.getOrNull()))
    val authState: StateFlow<NoorixAuthState> = _authState.asStateFlow()

    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    init {
        runCatching {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                val cur = firebaseAuth.currentUser
                _authState.value = snapshotUser(cur).copy(
                    isLoading = false,
                    errorMessage = null
                )
            }
            authStateListener = listener
            auth.addAuthStateListener(listener)
        }
    }

    fun currentUser(): FirebaseUser? = runCatching { auth.currentUser }.getOrNull()

    fun isVerifiedPrimaryAdmin(): Boolean {
        val user = currentUser() ?: return false
        return user.isEmailVerified && user.email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun signInWithGoogle(activityContext: Context, isArabic: Boolean): Result<NoorixAuthState> {
        _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)
        return try {
            val webClientId = application.getString(R.string.default_web_client_id).trim()
            if (webClientId.isBlank()) {
                val msg = if (isArabic) {
                    "معرف عميل تسجيل الدخول غير متوفر في إعدادات المشروع."
                } else {
                    "Google Sign-In client configuration is missing."
                }
                _authState.value = _authState.value.copy(isLoading = false, errorMessage = msg)
                return Result.failure(IllegalStateException(msg))
            }

            val googleOption = GetSignInWithGoogleOption.Builder(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val response = credentialManager.getCredential(
                context = activityContext,
                request = request
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val next = snapshotUser(authResult.user)
                _authState.value = next
                Result.success(next)
            } else {
                val msg = if (isArabic) {
                    "نوع اعتماد غير مدعوم لتسجيل الدخول."
                } else {
                    "Unsupported Google Sign-In credential type."
                }
                _authState.value = _authState.value.copy(isLoading = false, errorMessage = msg)
                Result.failure(IllegalStateException(msg))
            }
        } catch (_: GetCredentialCancellationException) {
            _authState.value = _authState.value.copy(isLoading = false, errorMessage = null)
            Result.failure(
                IllegalStateException(if (isArabic) "تم إلغاء تسجيل الدخول." else "Sign-in cancelled.")
            )
        } catch (_: NoCredentialException) {
            val msg = if (isArabic) {
                "لا توجد حسابات Google متاحة على هذا الجهاز أو خدمات Google غير محدثة."
            } else {
                "No Google accounts are available on this device."
            }
            _authState.value = _authState.value.copy(isLoading = false, errorMessage = msg)
            Result.failure(IllegalStateException(msg))
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            val msg = if (isArabic) {
                "تعذر إتمام تسجيل الدخول بحساب Google. حاول مرة أخرى."
            } else {
                "Could not complete Google Sign-In. Please try again."
            }
            _authState.value = _authState.value.copy(isLoading = false, errorMessage = msg)
            Result.failure(e)
        }
    }

    suspend fun signOut(onBeforeSignOut: () -> Unit = {}) {
        onBeforeSignOut()
        withContext(NonCancellable) {
            runCatching {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }
            runCatching {
                auth.signOut()
            }
            _authState.value = NoorixAuthState()
        }
    }

    fun clearError() {
        _authState.value = _authState.value.copy(errorMessage = null)
    }

    fun release() {
        authStateListener?.let { listener ->
            runCatching { auth.removeAuthStateListener(listener) }
        }
        authStateListener = null
    }

    private fun snapshotUser(user: FirebaseUser?): NoorixAuthState {
        if (user == null) return NoorixAuthState()
        return NoorixAuthState(
            isSignedIn = true,
            uid = user.uid,
            displayName = user.displayName.orEmpty().ifBlank {
                user.email?.substringBefore("@").orEmpty().ifBlank { "Noorix Member" }
            },
            email = user.email.orEmpty(),
            photoUrl = user.photoUrl?.toString().orEmpty(),
            isEmailVerified = user.isEmailVerified
        )
    }

    companion object {
        private const val TAG = "GoogleAuthController"
        const val PRIMARY_ADMIN_EMAIL = "omarmotaz.develepor@gmail.com"
    }
}
