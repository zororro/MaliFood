package com.malifood.app.core.error

import com.malifood.app.R
import com.malifood.app.data.source.SupabaseConfigException

/**
 * Convertit une erreur de chargement du catalogue en ressource texte lisible pour l'utilisateur.
 */
fun Throwable.toCatalogErrorMessageRes(): Int = when (this) {
    is SupabaseConfigException -> R.string.error_supabase_not_configured
    else -> R.string.error_network_catalog
}
