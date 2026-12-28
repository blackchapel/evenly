package vip.blackchapel.evenly.domain.auth

import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UseCasesTest {
    private val calls = mutableListOf<String>()
    private var failure: SignInFailure? = null

    private val identity = object : IdentityProvider {
        override suspend fun requestToken(): IdentityToken {
            failure?.let { throw SignInException(it) }
            calls += "request"
            return IdentityToken("token", "nonce")
        }

        override suspend fun forget() {
            calls += "forget"
        }
    }

    private val repository = object : AuthRepository {
        override val state = emptyFlow<AuthState>()

        override suspend fun signIn(token: IdentityToken) {
            calls += "signIn ${token.idToken} ${token.nonce}"
        }

        override suspend fun signOut() {
            calls += "signOut"
        }
    }

    @Test
    fun `signing in passes the provider's token to the server`() = runTest {
        SignIn(identity, repository)()
        assertEquals(listOf("request", "signIn token nonce"), calls)
    }

    @Test
    fun `a cancelled sign-in never reaches the server`() {
        failure = SignInFailure.CANCELLED
        assertThrows(SignInException::class.java) { runTest { SignIn(identity, repository)() } }
        assertEquals(emptyList<String>(), calls)
    }

    @Test
    fun `signing out ends the session and forgets the chosen account`() = runTest {
        SignOut(identity, repository)()
        assertEquals(listOf("signOut", "forget"), calls)
    }
}
