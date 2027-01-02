package com.malifood.app.data.repository

import com.malifood.app.data.model.DeliveryAddress
import com.malifood.app.data.source.AddressDto
import com.malifood.app.data.source.AddressInsertDto
import com.malifood.app.data.source.AddressUpdateDto
import com.malifood.app.data.source.SupabaseClientProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

interface AddressRepository {
    suspend fun getAddresses(): List<DeliveryAddress>
    suspend fun addAddress(
        label: String,
        address: String,
        neighborhood: String?,
        setAsDefault: Boolean
    ): List<DeliveryAddress>

    suspend fun updateAddress(
        addressId: String,
        label: String,
        address: String,
        neighborhood: String?,
        setAsDefault: Boolean
    ): List<DeliveryAddress>

    suspend fun deleteAddress(addressId: String): List<DeliveryAddress>
    suspend fun setDefaultAddress(addressId: String): List<DeliveryAddress>
}

/**
 * Accès aux adresses de livraison de l'utilisateur connecté dans la table Supabase `addresses`.
 * Utilise la fonction SQL transactionnelle `set_default_address` (migration 003) pour
 * changer l'adresse principale sans jamais provoquer d'erreur de doublon.
 */
class SupabaseAddressRepository(
    private val clientProvider: () -> SupabaseClient = { SupabaseClientProvider.getClient() }
) : AddressRepository {

    override suspend fun getAddresses(): List<DeliveryAddress> {
        val client = clientProvider()
        val userId = client.auth.currentUserOrNull()?.id ?: return emptyList()
        return client.from("addresses")
            .select {
                filter {
                    eq("user_id", userId)
                }
                order("is_default", order = Order.DESCENDING)
                order("created_at", order = Order.ASCENDING)
            }
            .decodeList<AddressDto>()
            .map(AddressDto::toDomain)
    }

    override suspend fun addAddress(
        label: String,
        address: String,
        neighborhood: String?,
        setAsDefault: Boolean
    ): List<DeliveryAddress> {
        val client = clientProvider()
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Utilisateur non connecté")

        val existing = getAddresses()
        val isFirstAddress = existing.isEmpty()
        val shouldSwitchAfterInsert = !isFirstAddress && setAsDefault

        val inserted = client.from("addresses")
            .insert(
                AddressInsertDto(
                    userId = userId,
                    label = label.trim(),
                    address = address.trim(),
                    neighborhood = neighborhood?.trim()?.takeIf { it.isNotEmpty() },
                    // Si c'est la première adresse, elle devient principale immédiatement.
                    // Sinon, on insère d'abord en non-principale puis on appelle set_default_address
                    // pour éviter toute violation d'index unique.
                    isDefault = isFirstAddress
                )
            ) {
                select()
            }
            .decodeSingle<AddressDto>()

        if (shouldSwitchAfterInsert) {
            callSetDefaultRpc(client, inserted.id)
        }
        return getAddresses()
    }

    override suspend fun updateAddress(
        addressId: String,
        label: String,
        address: String,
        neighborhood: String?,
        setAsDefault: Boolean
    ): List<DeliveryAddress> {
        val client = clientProvider()
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Utilisateur non connecté")

        client.from("addresses")
            .update(
                AddressUpdateDto(
                    label = label.trim(),
                    address = address.trim(),
                    neighborhood = neighborhood?.trim()?.takeIf { it.isNotEmpty() }
                )
            ) {
                filter {
                    eq("id", addressId)
                    eq("user_id", userId)
                }
            }

        if (setAsDefault) {
            callSetDefaultRpc(client, addressId)
        }
        return getAddresses()
    }

    override suspend fun deleteAddress(addressId: String): List<DeliveryAddress> {
        val client = clientProvider()
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Utilisateur non connecté")

        client.from("addresses")
            .delete {
                filter {
                    eq("id", addressId)
                    eq("user_id", userId)
                }
            }

        return getAddresses()
    }

    override suspend fun setDefaultAddress(addressId: String): List<DeliveryAddress> {
        val client = clientProvider()
        callSetDefaultRpc(client, addressId)
        return getAddresses()
    }

    private suspend fun callSetDefaultRpc(client: SupabaseClient, addressId: String) {
        client.postgrest.rpc(
            function = "set_default_address",
            parameters = buildJsonObject {
                put("target_address_id", addressId)
            }
        )
    }
}

object AppAddressRepository : AddressRepository by SupabaseAddressRepository()
