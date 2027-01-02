package com.malifood.app.data.repository

import com.malifood.app.data.source.SupabaseClientProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val userId: String, val email: String?) : AuthSessionState
}

interface AuthRepository {
    val sessionState: StateFlow<AuthSessionState>

    suspend fun signUp(
        fullName: String,
        phone: String,
        email: String,
        password: String
    )

    suspend fun signIn(
        email: String,
        password: String
    )

    suspend fun signOut()
}

/**
 * Implémentation Supabase Auth de l'authentification par e-mail et mot de passe.
 * N'envoie jamais de rôle à l'inscription : le déclencheur SQL force toujours 'client'.
 * Ne journalise jamais de mot de passe ni de jeton.
 */
class SupabaseAuthRepository(
    private val clientProvider: () -> SupabaseClient = { SupabaseClientProvider.getClient() },
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : AuthRepository {
    private val _sessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Loading)
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    init {
        val client = runCatching { clientProvider() }.getOrNull()
        if (client == null) {
            _sessionState.value = AuthSessionState.Unauthenticated
        } else {
            scope.launch {
                client.auth.sessionStatus.collect { status ->
                    _sessionState.value = when (status) {
                        is SessionStatus.Initializing -> AuthSessionState.Loading
                        is SessionStatus.Authenticated -> AuthSessionState.Authenticated(
                            userId = status.session.user?.id.orEmpty(),
                            email = status.session.user?.email
                        )
                        is SessionStatus.NotAuthenticated -> AuthSessionState.Unauthenticated
                        is SessionStatus.RefreshFailure -> {
                            // Si une session locale existe encore mais que le réseau est absent,
                            // on conserve l'utilisateur connecté plutôt que de le renvoyer sur Bienvenue.
                            val cachedSession = client.auth.currentSessionOrNull()
                            if (cachedSession != null) {
                                AuthSessionState.Authenticated(
                                    userId = cachedSession.user?.id.orEmpty(),
                                    email = cachedSession.user?.email
                                )
                            } else {
                                AuthSessionState.Unauthenticated
                            }
                        }
                    }
                }
            }
        }
    }

    override suspend fun signUp(
        fullName: String,
        phone: String,
        email: String,
        password: String
    ) {
        val client = clientProvider()
        client.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password
            this.data = buildJsonObject {
                put("full_name", fullName.trim())
                put("phone", phone.trim())
            }
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ) {
        val client = clientProvider()
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    override suspend fun signOut() {
        val client = clientProvider()
        client.auth.signOut()
    }
}

/**
 * Instance unique partagée entre la navigation, les écrans d'authentification et le profil.
 */
object AppAuthRepository : AuthRepository by SupabaseAuthRepository()
