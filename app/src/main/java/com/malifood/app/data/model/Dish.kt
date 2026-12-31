package com.malifood.app.data.model

import androidx.annotation.DrawableRes

data class Dish(
    val id: String,
    val restaurantId: String,
    val categoryId: String,
    val name: String,
    val priceFcfa: Int,
    @param:DrawableRes val imageRes: Int,
    val isAvailable: Boolean = true,
    val rating: Double,
    val likesCount: Int
)
