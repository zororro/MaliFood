package com.malifood.app.data.repository

import com.malifood.app.data.model.Category
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant

interface CatalogRepository {
    suspend fun getDishes(): List<Dish>
    suspend fun getRestaurants(): List<Restaurant>
    suspend fun getCategories(): List<Category>
}
