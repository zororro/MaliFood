package com.malifood.app.data.source

import com.malifood.app.R
import com.malifood.app.data.model.Category
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant

object FakeCatalogDataSource {

    val restaurants: List<Restaurant> = listOf(
        Restaurant(
            id = "rest_maman_fatou",
            name = "Chez Maman Fatou",
            city = "Bamako",
            neighborhood = "ACI 2000",
            description = "Cuisine généreuse de Bamako, grillades au feu de bois et plats faits maison chaque jour.",
            address = "Avenue du Mali, près du rond-point",
            phone = "Numéro de démonstration",
            rating = 4.6,
            reviewCount = 84,
            openingHours = "Lun – Dim : 11h00 – 22h30",
            coverImageRes = R.drawable.plat_poulet_braise
        ),
        Restaurant(
            id = "rest_djeneba",
            name = "Chez Djénéba",
            city = "Bamako",
            neighborhood = "Hippodrome",
            description = "Pâtes maison, recettes familiales et desserts préparés à la commande.",
            address = "Rue Nelson Mandela, secteur marché",
            phone = "Numéro de démonstration",
            rating = 4.5,
            reviewCount = 52,
            openingHours = "Mar – Dim : 12h00 – 22h00",
            coverImageRes = R.drawable.plat_spaghetti
        )
    )

    val categories: List<Category> = listOf(
        Category(id = "cat_grillades", name = "Grillades"),
        Category(id = "cat_riz_sauces", name = "Riz et sauces"),
        Category(id = "cat_pates", name = "Pâtes"),
        Category(id = "cat_malienne", name = "Cuisine malienne"),
        Category(id = "cat_desserts", name = "Desserts"),
        Category(id = "cat_boissons", name = "Boissons")
    )

    val dishes: List<Dish> = listOf(
        Dish(
            id = "dish_tacos",
            restaurantId = "rest_maman_fatou",
            categoryId = "cat_grillades",
            name = "Tacos croustillant",
            priceFcfa = 2000,
            imageRes = R.drawable.plat_tacos,
            isAvailable = true,
            rating = 4.6,
            likesCount = 128
        ),
        Dish(
            id = "dish_gateau_chocolat",
            restaurantId = "rest_djeneba",
            categoryId = "cat_desserts",
            name = "Gâteau au chocolat",
            priceFcfa = 1500,
            imageRes = R.drawable.plat_gateau_chocolat,
            isAvailable = true,
            rating = 4.8,
            likesCount = 94
        ),
        Dish(
            id = "dish_smoothie",
            restaurantId = "rest_maman_fatou",
            categoryId = "cat_boissons",
            name = "Smoothie aux fruits",
            priceFcfa = 1000,
            imageRes = R.drawable.plat_smoothie,
            isAvailable = true,
            rating = 4.5,
            likesCount = 76
        ),
        Dish(
            id = "dish_poulet_braise",
            restaurantId = "rest_maman_fatou",
            categoryId = "cat_grillades",
            name = "Poulet braisé",
            priceFcfa = 2500,
            imageRes = R.drawable.plat_poulet_braise,
            isAvailable = true,
            rating = 4.7,
            likesCount = 215
        ),
        Dish(
            id = "dish_riz_gras",
            restaurantId = "rest_maman_fatou",
            categoryId = "cat_riz_sauces",
            name = "Riz gras",
            priceFcfa = 2500,
            imageRes = R.drawable.plat_remplacement,
            isAvailable = true,
            rating = 4.4,
            likesCount = 163
        ),
        Dish(
            id = "dish_lasagnes",
            restaurantId = "rest_djeneba",
            categoryId = "cat_pates",
            name = "Lasagnes maison",
            priceFcfa = 2500,
            imageRes = R.drawable.plat_remplacement,
            isAvailable = false,
            rating = 4.2,
            likesCount = 41
        ),
        Dish(
            id = "dish_spaghetti",
            restaurantId = "rest_djeneba",
            categoryId = "cat_pates",
            name = "Spaghetti maison",
            priceFcfa = 2000,
            imageRes = R.drawable.plat_spaghetti,
            isAvailable = true,
            rating = 4.6,
            likesCount = 112
        )
    )
}
