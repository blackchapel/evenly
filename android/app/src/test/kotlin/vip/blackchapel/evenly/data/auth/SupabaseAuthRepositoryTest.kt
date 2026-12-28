package vip.blackchapel.evenly.data.auth

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import vip.blackchapel.evenly.data.BackendConfig
import vip.blackchapel.evenly.domain.auth.Account
import vip.blackchapel.evenly.domain.auth.AuthState
import vip.blackchapel.evenly.domain.auth.IdentityToken
import vip.blackchapel.evenly.domain.auth.SignInException
import vip.blackchapel.evenly.domain.auth.SignInFailure
import java.io.IOException

class SupabaseAuthRepositoryTest {
    private val store = object : SecretStore {
        var value: String? = null
        override fun read() = value
        override fun write(value: String) {
            this.value = value
        }
        override fun clear() {
            value = null
        }
    }
    private val sessions = EncryptedSessionManager(store, Dispatchers.Unconfined)

    private fun repository(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        SupabaseAuthRepository(
            supabaseClient(
                BackendConfig("https://example.supabase.co", "test-key", "test-client"),
                sessions,
                engine = MockEngine(handler),
                followLifecycle = false,
            ),
            sessions,
        )

    private fun MockRequestHandleScope.json(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private val session = """
        {"access_token":"access","refresh_token":"refresh","expires_in":3600,"token_type":"bearer",
         "user":{"id":"user-1","aud":"authenticated","email":"asha@example.test",
                 "user_metadata":{"full_name":"Asha"}}}
    """.trimIndent()

    private val signedIn = AuthState.SignedIn(Account("user-1", "Asha", "asha@example.test"))

    private suspend fun SupabaseAuthRepository.awaitState(wanted: AuthState) =
        withTimeout(5_000) { state.first { it == wanted } }

    private fun failureOf(repository: SupabaseAuthRepository): SignInFailure =
        assertThrows(SignInException::class.java) {
            runBlocking { repository.signIn(IdentityToken("id-token", "nonce")) }
        }.failure

    @Test
    fun `a successful sign-in is signed in and stored`() = runBlocking {
        val repository = repository { json(session) }
        repository.awaitState(AuthState.SignedOut)

        repository.signIn(IdentityToken("id-token", "nonce"))

        assertEquals(signedIn, repository.awaitState(signedIn))
        assertEquals("refresh", sessions.loadSession()?.refreshToken)
    }

    @Test
    fun `signing out forgets the stored session`() = runBlocking {
        val repository = repository { json(session) }
        repository.awaitState(AuthState.SignedOut)
        repository.signIn(IdentityToken("id-token", "nonce"))
        repository.awaitState(signedIn)

        repository.signOut()

        repository.awaitState(AuthState.SignedOut)
        assertNull(store.value)
    }

    @Test
    fun `an address the sign-up hook refuses is reported as not allowed`() {
        val repository = repository {
            json("""{"code":403,"msg":"This address is not on the list."}""", HttpStatusCode.Forbidden)
        }
        assertEquals(SignInFailure.NOT_ALLOWED, failureOf(repository))
    }

    @Test
    fun `any other refusal is an unknown failure`() {
        val repository = repository { json("""{"code":400,"msg":"Bad token"}""", HttpStatusCode.BadRequest) }
        assertEquals(SignInFailure.UNKNOWN, failureOf(repository))
    }

    @Test
    fun `no network is reported as offline`() {
        assertEquals(SignInFailure.OFFLINE, failureOf(repository { throw IOException("no route") }))
    }

    @Test
    fun `a damaged stored session is discarded`() = runBlocking {
        store.value = "not a session"
        assertNull(sessions.loadSession())
        assertNull(store.value)
    }
}
