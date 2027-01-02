package com.malifood.app.data.source

import com.malifood.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.android.Android
import kotlin.time.Duration.Companion.seconds

/**
 * Erreur explicite levée lorsque SUPABASE_URL ou SUPABASE_PUBLISHABLE_KEY manque
 * ou que la clé renseignée est une clé secrète interdite dans l'application.
 */
class SupabaseConfigException : IllegalStateException()

object SupabaseClientProvider {
    @Volatile
    private var cachedClient: SupabaseClient? = null

    fun getClient(): SupabaseClient {
        val url = BuildConfig.SUPABASE_URL.trim()
        val key = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()

        if (url.isBlank() || key.isBlank() || key.startsWith("sb_secret_")) {
            throw SupabaseConfigException()
        }

        return cachedClient ?: synchronized(this) {
            cachedClient ?: createSupabaseClient(
                supabaseUrl = url,
                supabaseKey = key
            ) {
                httpEngine = Android.create()
                requestTimeout = 10.seconds
                install(Auth)
                install(Postgrest)
            }.also { cachedClient = it }
        }
    }
}
