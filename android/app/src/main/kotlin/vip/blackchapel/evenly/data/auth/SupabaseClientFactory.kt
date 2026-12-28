package vip.blackchapel.evenly.data.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.createSupabaseClient
import io.ktor.client.engine.HttpClientEngine
import vip.blackchapel.evenly.data.BackendConfig

/** [engine] and [followLifecycle] exist so tests can run without a phone or a server. */
fun supabaseClient(
    config: BackendConfig,
    sessions: SessionManager,
    engine: HttpClientEngine? = null,
    followLifecycle: Boolean = true,
): SupabaseClient = createSupabaseClient(config.supabaseUrl, config.publishableKey) {
    engine?.let { httpEngine = it }
    install(Auth) {
        sessionManager = sessions
        // ID-token sign-in needs no code verifier, so nothing extra is written to disk.
        codeVerifierCache = MemoryCodeVerifierCache()
        enableLifecycleCallbacks = followLifecycle
    }
}
