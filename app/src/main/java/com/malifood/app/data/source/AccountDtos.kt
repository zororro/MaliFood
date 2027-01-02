package com.malifood.app.data.source

import com.malifood.app.data.model.DeliveryAddress
import com.malifood.app.data.model.UserProfile
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String,
    @SerialName("full_name") val fullName: String,
    val phone: String,
    val role: String
) {
    fun toDomain(): UserProfile = UserProfile(
        id = id,
        fullName = fullName,
        phone = phone,
        role = role
    )
}

/**
 * Mise à jour limitée aux seules colonnes autorisées par PostgreSQL (full_name, phone).
 * Ne contient jamais id, role ni created_at.
 */
@Serializable
data class ProfileUpdateDto(
    @SerialName("full_name") val fullName: String,
    val phone: String
)

@Serializable
data class AddressDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    val label: String,
    val address: String,
    val neighborhood: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false
) {
    fun toDomain(): DeliveryAddress = DeliveryAddress(
        id = id,
        userId = userId,
        label = label,
        address = address,
        neighborhood = neighborhood?.trim()?.takeIf { it.isNotEmpty() },
        isDefault = isDefault
    )
}

@Serializable
data class AddressInsertDto(
    @SerialName("user_id") val userId: String,
    val label: String,
    val address: String,
    val neighborhood: String? = null,
    @SerialName("is_default") val isDefault: Boolean
)

/**
 * Mise à jour limitée aux champs éditables.
 * Ne contient jamais id, user_id, created_at ni is_default (géré via set_default_address).
 */
@Serializable
data class AddressUpdateDto(
    val label: String,
    val address: String,
    val neighborhood: String? = null
)
