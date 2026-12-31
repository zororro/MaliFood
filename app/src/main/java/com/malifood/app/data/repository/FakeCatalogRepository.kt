package com.malifood.app.data.repository

import com.malifood.app.data.model.Category
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant
import com.malifood.app.data.source.FakeCatalogDataSource

class FakeCatalogRepository(
    private val dataSource: FakeCatalogDataSource = FakeCatalogDataSource
) : CatalogRepository {
    override suspend fun getDishes(): List<Dish> = dataSource.dishes
    override suspend fun getRestaurants(): List<Restaurant> = dataSource.restaurants
    override suspend fun getCategories(): List<Category> = dataSource.categories
}
