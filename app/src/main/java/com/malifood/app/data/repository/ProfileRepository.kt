package com.malifood.app.data.repository

import com.malifood.app.data.model.UserProfile
import com.malifood.app.data.source.ProfileDto
import com.malifood.app.data.source.ProfileUpdateDto
import com.malifood.app.data.source.SupabaseClientProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ProfileRepository {
    val currentProfile: StateFlow<UserProfile?>
    suspend fun getProfile(): UserProfile?
    suspend fun updateProfile(fullName: String, phone: String): UserProfile
    fun clear()
}

/**
 * Accès au profil de l'utilisateur connecté dans la table Supabase `profiles`.
 * Respecte les droits par colonne : ne modifie jamais `id` ni `role`.
 */
class SupabaseProfileRepository(
    private val clientProvider: () -> SupabaseClient = { SupabaseClientProvider.getClient() }
) : ProfileRepository {
    private val _currentProfile = MutableStateFlow<UserProfile?>(null)
    override val currentProfile: StateFlow<UserProfile?> = _currentProfile.asStateFlow()

    override suspend fun getProfile(): UserProfile? {
        val client = clientProvider()
        val userId = client.auth.currentUserOrNull()?.id ?: return null
        val dto = client.from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingleOrNull<ProfileDto>()
        val profile = dto?.toDomain()
        _currentProfile.value = profile
        return profile
    }

    override suspend fun updateProfile(fullName: String, phone: String): UserProfile {
        val client = clientProvider()
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Utilisateur non connecté")

        val updated = client.from("profiles")
            .update(
                ProfileUpdateDto(
                    fullName = fullName.trim(),
                    phone = phone.trim()
                )
            ) {
                filter {
                    eq("id", userId)
                }
                select()
            }
            .decodeSingle<ProfileDto>()
            .toDomain()

        _currentProfile.value = updated
        return updated
    }

    override fun clear() {
        _currentProfile.value = null
    }
}

object AppProfileRepository : ProfileRepository by SupabaseProfileRepository()
