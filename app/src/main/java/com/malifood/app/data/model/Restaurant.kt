package com.malifood.app.data.model

import androidx.annotation.DrawableRes

data class Restaurant(
    val id: String,
    val name: String,
    val city: String,
    val neighborhood: String? = null,
    val description: String,
    val address: String,
    val phone: String,
    val rating: Double,
    val reviewCount: Int,
    val openingHours: String,
    @param:DrawableRes val coverImageRes: Int
)
