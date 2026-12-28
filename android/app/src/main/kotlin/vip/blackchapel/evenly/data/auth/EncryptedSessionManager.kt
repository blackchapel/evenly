package vip.blackchapel.evenly.data.auth

import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Keeps the Supabase session in a [SecretStore] instead of the library's plain-text default. */
class EncryptedSessionManager(
    private val store: SecretStore,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SessionManager {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    override suspend fun saveSession(session: UserSession) = withContext(dispatcher) {
        store.write(json.encodeToString(UserSession.serializer(), session))
    }

    override suspend fun loadSession(): UserSession? = withContext(dispatcher) {
        val stored = store.read() ?: return@withContext null
        try {
            json.decodeFromString(UserSession.serializer(), stored)
        } catch (e: SerializationException) {
            store.clear()
            null
        }
    }

    override suspend fun deleteSession() = withContext(dispatcher) { store.clear() }
}
