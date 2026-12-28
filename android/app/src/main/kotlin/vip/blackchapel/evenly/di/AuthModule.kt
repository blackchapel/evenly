package vip.blackchapel.evenly.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.auth.SessionManager
import vip.blackchapel.evenly.BuildConfig
import vip.blackchapel.evenly.data.BackendConfig
import vip.blackchapel.evenly.data.auth.EncryptedSessionManager
import vip.blackchapel.evenly.data.auth.GoogleIdentityProvider
import vip.blackchapel.evenly.data.auth.KeystoreSecretStore
import vip.blackchapel.evenly.data.auth.SupabaseAuthRepository
import vip.blackchapel.evenly.data.auth.UnconfiguredAuthRepository
import vip.blackchapel.evenly.data.auth.supabaseClient
import vip.blackchapel.evenly.data.platform.ForegroundActivity
import vip.blackchapel.evenly.domain.auth.AuthRepository
import vip.blackchapel.evenly.domain.auth.IdentityProvider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {
    @Provides
    @Singleton
    fun backendConfig() = BackendConfig(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
        googleWebClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
    )

    @Provides
    @Singleton
    fun sessionManager(@ApplicationContext context: Context): SessionManager =
        EncryptedSessionManager(KeystoreSecretStore(context))

    @Provides
    @Singleton
    fun authRepository(config: BackendConfig, sessions: SessionManager): AuthRepository =
        if (config.hasServer) {
            SupabaseAuthRepository(supabaseClient(config, sessions), sessions)
        } else {
            UnconfiguredAuthRepository
        }

    @Provides
    @Singleton
    fun identityProvider(
        @ApplicationContext context: Context,
        config: BackendConfig,
        foreground: ForegroundActivity,
    ): IdentityProvider = GoogleIdentityProvider(context, config.googleWebClientId, foreground)
}
