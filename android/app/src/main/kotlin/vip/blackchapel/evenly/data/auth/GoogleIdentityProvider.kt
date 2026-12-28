package vip.blackchapel.evenly.data.auth

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import vip.blackchapel.evenly.data.platform.ForegroundActivity
import vip.blackchapel.evenly.domain.auth.IdentityProvider
import vip.blackchapel.evenly.domain.auth.IdentityToken
import vip.blackchapel.evenly.domain.auth.SignInException
import vip.blackchapel.evenly.domain.auth.SignInFailure

/** Google sign-in through Android's Credential Manager. */
class GoogleIdentityProvider(
    context: Context,
    private val webClientId: String,
    private val foreground: ForegroundActivity,
) : IdentityProvider {
    private val credentials = CredentialManager.create(context)

    override suspend fun requestToken(): IdentityToken {
        if (webClientId.isBlank()) throw SignInException(SignInFailure.NOT_CONFIGURED)
        val activity = foreground.current ?: throw SignInException(SignInFailure.UNKNOWN)
        val nonce = Nonce.random()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).setNonce(nonce.hashed).build())
            .build()

        val credential = try {
            credentials.getCredential(activity, request).credential
        } catch (e: GetCredentialCancellationException) {
            throw SignInException(SignInFailure.CANCELLED, e)
        } catch (e: NoCredentialException) {
            throw SignInException(SignInFailure.NO_ACCOUNT, e)
        } catch (e: GetCredentialException) {
            // The message names the problem (often a wrong signing fingerprint) and holds no personal data.
            Log.w(TAG, "Google sign-in failed: ${e.type} ${e.errorMessage}")
            throw SignInException(SignInFailure.UNKNOWN, e)
        }

        if (credential !is CustomCredential || credential.type !in ID_TOKEN_TYPES) {
            throw SignInException(SignInFailure.UNKNOWN)
        }
        return try {
            IdentityToken(GoogleIdTokenCredential.createFrom(credential.data).idToken, nonce.raw)
        } catch (e: GoogleIdTokenParsingException) {
            throw SignInException(SignInFailure.UNKNOWN, e)
        }
    }

    override suspend fun forget() {
        try {
            credentials.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: ClearCredentialException) {
            Log.w(TAG, "Could not clear the remembered account: ${e.type}")
        }
    }

    private companion object {
        const val TAG = "SignIn"
        val ID_TOKEN_TYPES = setOf(
            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL,
        )
    }
}
