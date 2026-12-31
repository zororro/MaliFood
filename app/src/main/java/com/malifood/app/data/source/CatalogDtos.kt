package com.malifood.app.data.source

import com.malifood.app.R
import com.malifood.app.data.model.Category
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    val id: String,
    val name: String
) {
    fun toCategory(): Category = Category(
        id = id,
        name = name
    )
}

@Serializable
data class RestaurantDto(
    val id: String,
    val name: String,
    val city: String,
    val neighborhood: String? = null,
    val description: String = "",
    val address: String,
    val phone: String,
    val rating: Double = 0.0,
    @SerialName("review_count")
    val reviewCount: Int = 0,
    @SerialName("opening_hours")
    val openingHours: String,
    @SerialName("cover_image_name")
    val coverImageName: String
) {
    fun toRestaurant(): Restaurant = Restaurant(
        id = id,
        name = name,
        city = city,
        neighborhood = neighborhood,
        description = description,
        address = address,
        phone = phone,
        rating = rating,
        reviewCount = reviewCount,
        openingHours = openingHours,
        coverImageRes = resolveLocalImageRes(coverImageName)
    )
}

@Serializable
data class DishDto(
    val id: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    @SerialName("category_id")
    val categoryId: String,
    val name: String,
    @SerialName("price_fcfa")
    val priceFcfa: Int,
    @SerialName("image_name")
    val imageName: String,
    @SerialName("is_available")
    val isAvailable: Boolean = true,
    val rating: Double = 0.0,
    @SerialName("likes_count")
    val likesCount: Int = 0
) {
    fun toDish(): Dish = Dish(
        id = id,
        restaurantId = restaurantId,
        categoryId = categoryId,
        name = name,
        priceFcfa = priceFcfa,
        imageRes = resolveLocalImageRes(imageName),
        isAvailable = isAvailable,
        rating = rating,
        likesCount = likesCount
    )
}

/**
 * Associe un nom d'image stocké dans Supabase à une ressource drawable locale.
 * Renvoie l'image de remplacement si le nom est inconnu.
 */
fun resolveLocalImageRes(imageName: String): Int = when (imageName.trim()) {
    "plat_tacos" -> R.drawable.plat_tacos
    "plat_gateau_chocolat" -> R.drawable.plat_gateau_chocolat
    "plat_smoothie" -> R.drawable.plat_smoothie
    "plat_poulet_braise" -> R.drawable.plat_poulet_braise
    "plat_spaghetti" -> R.drawable.plat_spaghetti
    "plat_remplacement" -> R.drawable.plat_remplacement
    else -> R.drawable.plat_remplacement
}
