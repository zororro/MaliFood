package com.malifood.app.data.repository

import com.malifood.app.data.model.Category
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant
import com.malifood.app.data.source.CategoryDto
import com.malifood.app.data.source.DishDto
import com.malifood.app.data.source.RestaurantDto
import com.malifood.app.data.source.SupabaseClientProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from

/**
 * Lecture du catalogue MaliFood depuis Supabase (Postgrest).
 * Aucun retour silencieux aux données fictives : toute erreur de configuration ou
 * de réseau est propagée pour que l'écran affiche ErrorState avec « Réessayer ».
 */
class SupabaseCatalogRepository(
    private val clientProvider: () -> SupabaseClient = SupabaseClientProvider::getClient
) : CatalogRepository {

    override suspend fun getDishes(): List<Dish> {
        val client = clientProvider()
        return client
            .from("dishes")
            .select()
            .decodeList<DishDto>()
            .map { it.toDish() }
    }

    override suspend fun getRestaurants(): List<Restaurant> {
        val client = clientProvider()
        return client
            .from("restaurants")
            .select()
            .decodeList<RestaurantDto>()
            .map { it.toRestaurant() }
    }

    override suspend fun getCategories(): List<Category> {
        val client = clientProvider()
        return client
            .from("categories")
            .select()
            .decodeList<CategoryDto>()
            .map { it.toCategory() }
    }
}

/**
 * Instance unique partagée entre tous les écrans de l'application.
 */
object AppCatalogRepository : CatalogRepository by SupabaseCatalogRepository()
