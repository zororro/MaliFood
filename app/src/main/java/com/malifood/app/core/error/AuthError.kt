package com.malifood.app.core.error

import com.malifood.app.R
import com.malifood.app.data.source.SupabaseConfigException
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.io.IOException

/**
 * Convertit une erreur d'authentification Supabase en ressource texte française claire.
 * Ne journalise jamais de mot de passe ni de jeton.
 */
fun Throwable.toAuthErrorMessageRes(): Int = when (this) {
    is SupabaseConfigException -> R.string.error_supabase_not_configured
    is AuthRestException -> {
        val code = error.lowercase()
        val description = errorDescription.lowercase()
        when {
            "already" in code || "already registered" in description || "already exists" in description || "user_already_exists" in code || "email_exists" in code ->
                R.string.auth_error_email_already_used
            "email_address_invalid" in code || ("invalid" in description && "email" in description) ->
                R.string.auth_error_invalid_email
            "invalid_credentials" in code || "invalid_grant" in code || "invalid login credentials" in description ->
                R.string.auth_error_invalid_credentials
            else -> R.string.auth_error_generic
        }
    }
    is HttpRequestException, is HttpRequestTimeoutException, is IOException -> R.string.auth_error_network
    else -> R.string.auth_error_generic
}
