package com.malifood.app.data.source

import com.malifood.app.R
import com.malifood.app.core.error.toCatalogErrorMessageRes
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class CatalogDtosTest {

    @Test
    fun categoryDto_mapsToDomainModel() {
        val category = CategoryDto(id = "cat_grillades", name = "Grillades").toCategory()
        assertEquals("cat_grillades", category.id)
        assertEquals("Grillades", category.name)
    }

    @Test
    fun restaurantDto_mapsFieldsAndKnownImage() {
        val restaurant = RestaurantDto(
            id = "rest_maman_fatou",
            name = "Chez Maman Fatou",
            city = "Bamako",
            neighborhood = "ACI 2000",
            description = "Description test",
            address = "Avenue du Mali",
            phone = "Numéro de démonstration",
            rating = 4.6,
            reviewCount = 84,
            openingHours = "Lun – Dim : 11h00 – 22h30",
            coverImageName = "plat_poulet_braise"
        ).toRestaurant()

        assertEquals("rest_maman_fatou", restaurant.id)
        assertEquals(84, restaurant.reviewCount)
        assertEquals(R.drawable.plat_poulet_braise, restaurant.coverImageRes)
    }

    @Test
    fun dishDto_mapsFieldsAndFallsBackToPlaceholderForUnknownImage() {
        val dish = DishDto(
            id = "dish_inconnu",
            restaurantId = "rest_djeneba",
            categoryId = "cat_pates",
            name = "Plat mystère",
            priceFcfa = 2500,
            imageName = "image_inexistante",
            isAvailable = false,
            rating = 4.2,
            likesCount = 10
        ).toDish()

        assertEquals(2500, dish.priceFcfa)
        assertEquals(false, dish.isAvailable)
        assertEquals(R.drawable.plat_remplacement, dish.imageRes)
    }

    @Test
    fun resolveLocalImageRes_handlesAllKnownNamesAndBlank() {
        assertEquals(R.drawable.plat_tacos, resolveLocalImageRes("plat_tacos"))
        assertEquals(R.drawable.plat_gateau_chocolat, resolveLocalImageRes("plat_gateau_chocolat"))
        assertEquals(R.drawable.plat_smoothie, resolveLocalImageRes("plat_smoothie"))
        assertEquals(R.drawable.plat_poulet_braise, resolveLocalImageRes("plat_poulet_braise"))
        assertEquals(R.drawable.plat_spaghetti, resolveLocalImageRes("plat_spaghetti"))
        assertEquals(R.drawable.plat_remplacement, resolveLocalImageRes("plat_remplacement"))
        assertEquals(R.drawable.plat_remplacement, resolveLocalImageRes(""))
    }

    @Test
    fun catalogErrorMapping_distinguishesMissingConfigAndNetworkError() {
        assertEquals(
            R.string.error_supabase_not_configured,
            SupabaseConfigException().toCatalogErrorMessageRes()
        )
        assertEquals(
            R.string.error_network_catalog,
            IOException("no network").toCatalogErrorMessageRes()
        )
    }
}
