package vip.blackchapel.evenly.domain.auth

import kotlinx.coroutines.flow.Flow

data class Account(val id: String, val name: String?, val email: String?)

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val account: Account) : AuthState
}

/** Proof of identity from a provider. [nonce] is the unhashed value the token was requested with. */
data class IdentityToken(val idToken: String, val nonce: String)

enum class SignInFailure { CANCELLED, NO_ACCOUNT, NOT_ALLOWED, OFFLINE, NOT_CONFIGURED, UNKNOWN }

class SignInException(val failure: SignInFailure, cause: Throwable? = null) : Exception(failure.name, cause)

/** Asks the person to prove who they are. One implementation per sign-in provider. */
interface IdentityProvider {
    suspend fun requestToken(): IdentityToken

    /** Drops any remembered choice, so the next sign-in asks again. */
    suspend fun forget()
}

interface AuthRepository {
    val state: Flow<AuthState>

    suspend fun signIn(token: IdentityToken)

    suspend fun signOut()
}
