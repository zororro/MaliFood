package com.malifood.app.data.model

data class DeliveryAddress(
    val id: String,
    val userId: String,
    val label: String,
    val address: String,
    val neighborhood: String?,
    val isDefault: Boolean
)
