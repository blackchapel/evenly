package vip.blackchapel.evenly.data.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.JsonPrimitive
import vip.blackchapel.evenly.domain.auth.Account
import vip.blackchapel.evenly.domain.auth.AuthRepository
import vip.blackchapel.evenly.domain.auth.AuthState
import vip.blackchapel.evenly.domain.auth.IdentityToken
import vip.blackchapel.evenly.domain.auth.SignInException
import vip.blackchapel.evenly.domain.auth.SignInFailure
import java.io.IOException

class SupabaseAuthRepository(
    private val client: SupabaseClient,
    private val sessions: SessionManager,
) : AuthRepository {

    override val state: Flow<AuthState> = client.auth.sessionStatus.map { status ->
        when (status) {
            SessionStatus.Initializing -> AuthState.Loading
            is SessionStatus.Authenticated -> signedIn(status.session.user)
            // Usually just offline: stay signed in with what is stored, and the library retries.
            is SessionStatus.RefreshFailure -> signedIn(sessions.loadSession()?.user)
            is SessionStatus.NotAuthenticated -> AuthState.SignedOut
        }
    }.distinctUntilChanged()

    override suspend fun signIn(token: IdentityToken) {
        try {
            client.auth.signInWith(IDToken) {
                idToken = token.idToken
                nonce = token.nonce
                provider = Google
            }
        } catch (e: RestException) {
            // 403 is the sign-up hook refusing an address that is not on the list.
            val failure = if (e.statusCode == 403) SignInFailure.NOT_ALLOWED else SignInFailure.UNKNOWN
            throw SignInException(failure, e)
        } catch (e: IOException) {
            throw SignInException(SignInFailure.OFFLINE, e)
        }
    }

    override suspend fun signOut() {
        try {
            client.auth.signOut()
        } catch (e: IOException) {
            client.auth.clearSession() // Offline: the phone still forgets the session.
        } catch (e: RestException) {
            client.auth.clearSession()
        }
    }

    private fun signedIn(user: UserInfo?): AuthState =
        if (user == null) AuthState.SignedOut else AuthState.SignedIn(user.toAccount())

    private fun UserInfo.toAccount(): Account {
        val name = (userMetadata?.get("full_name") ?: userMetadata?.get("name")) as? JsonPrimitive
        return Account(id = id, name = name?.content, email = email)
    }
}
