package com.malifood.app.core.error

import com.malifood.app.R
import com.malifood.app.data.source.SupabaseConfigException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.io.IOException

/**
 * Convertit une erreur de lecture/écriture profil ou adresse en message français clair.
 */
fun Throwable.toAccountErrorMessageRes(): Int = when (this) {
    is SupabaseConfigException -> R.string.error_supabase_not_configured
    is HttpRequestException, is HttpRequestTimeoutException, is IOException -> R.string.auth_error_network
    else -> R.string.account_error_generic
}
