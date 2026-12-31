package com.malifood.app.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toCatalogErrorMessageRes
import com.malifood.app.data.model.Dish
import com.malifood.app.data.repository.AppCatalogRepository
import com.malifood.app.data.repository.CatalogRepository
import com.malifood.app.data.repository.FavoritesRepository
import com.malifood.app.data.repository.InMemoryFavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FavoriteDishItem(
    val dish: Dish,
    val restaurantName: String
)

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState

    data class Content(
        val items: List<FavoriteDishItem>
    ) : FavoritesUiState

    data object Empty : FavoritesUiState

    data class Error(
        val message: String? = null,
        val messageRes: Int? = null
    ) : FavoritesUiState
}

class FavoritesViewModel(
    private val catalogRepository: CatalogRepository = AppCatalogRepository,
    private val favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository
) : ViewModel() {

    private var allItems: List<FavoriteDishItem> = emptyList()
    private var catalogLoaded: Boolean = false

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        loadCatalog()
        viewModelScope.launch {
            favoritesRepository.favoriteDishIds.collect { ids ->
                if (catalogLoaded) {
                    emitState(ids)
                }
            }
        }
    }

    fun loadCatalog() {
        _uiState.value = FavoritesUiState.Loading
        viewModelScope.launch {
            try {
                val restaurantsById = catalogRepository.getRestaurants().associateBy { it.id }
                allItems = catalogRepository.getDishes().map { dish ->
                    FavoriteDishItem(
                        dish = dish,
                        restaurantName = restaurantsById[dish.restaurantId]?.name.orEmpty()
                    )
                }
                catalogLoaded = true
                emitState(favoritesRepository.favoriteDishIds.value)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                catalogLoaded = false
                _uiState.value = FavoritesUiState.Error(messageRes = e.toCatalogErrorMessageRes())
            }
        }
    }

    fun removeFavorite(dishId: String) {
        favoritesRepository.remove(dishId)
    }

    fun clearAllFavorites() {
        favoritesRepository.clear()
    }

    private fun emitState(favoriteIds: Set<String>) {
        val favorites = allItems.filter { it.dish.id in favoriteIds }
        _uiState.value = if (favorites.isEmpty()) {
            FavoritesUiState.Empty
        } else {
            FavoritesUiState.Content(items = favorites)
        }
    }

    companion object {
        fun factory(
            catalogRepository: CatalogRepository = AppCatalogRepository,
            favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FavoritesViewModel(catalogRepository, favoritesRepository) as T
            }
        }
    }
}
