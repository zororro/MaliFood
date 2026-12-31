package com.malifood.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toCatalogErrorMessageRes
import com.malifood.app.data.model.Category
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant
import com.malifood.app.data.repository.AppCatalogRepository
import com.malifood.app.data.repository.CatalogRepository
import com.malifood.app.data.repository.FavoritesRepository
import com.malifood.app.data.repository.InMemoryFavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DishItem(
    val dish: Dish,
    val restaurantName: String,
    val restaurantNeighborhood: String?
)

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val categories: List<Category>,
        val selectedCategoryId: String?,
        val dishes: List<DishItem>
    ) : HomeUiState

    data class Empty(
        val categories: List<Category>,
        val selectedCategoryId: String?
    ) : HomeUiState

    data class Error(
        val message: String? = null,
        val messageRes: Int? = null
    ) : HomeUiState
}

class HomeViewModel(
    private val catalogRepository: CatalogRepository = AppCatalogRepository,
    private val favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository
) : ViewModel() {

    private var allCategories: List<Category> = emptyList()
    private var allDishItems: List<DishItem> = emptyList()
    private var selectedCategoryId: String? = null

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val favoriteDishIds: StateFlow<Set<String>> = favoritesRepository.favoriteDishIds

    init {
        loadCatalog()
    }

    fun loadCatalog() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            try {
                val restaurantsById: Map<String, Restaurant> =
                    catalogRepository.getRestaurants().associateBy { it.id }
                allCategories = catalogRepository.getCategories()
                allDishItems = catalogRepository.getDishes().map { dish ->
                    val restaurant = restaurantsById[dish.restaurantId]
                    DishItem(
                        dish = dish,
                        restaurantName = restaurant?.name.orEmpty(),
                        restaurantNeighborhood = restaurant?.neighborhood
                    )
                }
                emitFilteredState()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(messageRes = e.toCatalogErrorMessageRes())
            }
        }
    }

    fun selectCategory(categoryId: String?) {
        selectedCategoryId = categoryId
        emitFilteredState()
    }

    fun toggleFavorite(dishId: String) {
        favoritesRepository.toggle(dishId)
    }

    private fun emitFilteredState() {
        val filtered = if (selectedCategoryId == null) {
            allDishItems
        } else {
            allDishItems.filter { it.dish.categoryId == selectedCategoryId }
        }

        _uiState.value = if (filtered.isEmpty()) {
            HomeUiState.Empty(
                categories = allCategories,
                selectedCategoryId = selectedCategoryId
            )
        } else {
            HomeUiState.Content(
                categories = allCategories,
                selectedCategoryId = selectedCategoryId,
                dishes = filtered
            )
        }
    }

    companion object {
        fun factory(
            catalogRepository: CatalogRepository = AppCatalogRepository,
            favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(catalogRepository, favoritesRepository) as T
            }
        }
    }
}
