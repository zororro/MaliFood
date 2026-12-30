package com.malifood.app.data.repository

import com.malifood.app.data.model.Category
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant

interface CatalogRepository {
    fun getDishes(): List<Dish>
    fun getRestaurants(): List<Restaurant>
    fun getCategories(): List<Category>
}
