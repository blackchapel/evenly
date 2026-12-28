package vip.blackchapel.evenly.data.auth

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import vip.blackchapel.evenly.domain.auth.AuthRepository
import vip.blackchapel.evenly.domain.auth.AuthState
import vip.blackchapel.evenly.domain.auth.IdentityToken
import vip.blackchapel.evenly.domain.auth.SignInException
import vip.blackchapel.evenly.domain.auth.SignInFailure

/** For a build without server settings: nobody can be signed in. */
object UnconfiguredAuthRepository : AuthRepository {
    override val state: Flow<AuthState> = flowOf(AuthState.SignedOut)

    override suspend fun signIn(token: IdentityToken) = throw SignInException(SignInFailure.NOT_CONFIGURED)

    override suspend fun signOut() = Unit
}
