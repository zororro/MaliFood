package com.malifood.app.feature.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toCatalogErrorMessageRes
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant
import com.malifood.app.data.repository.AddToCartResult
import com.malifood.app.data.repository.AppCatalogRepository
import com.malifood.app.data.repository.CartRepository
import com.malifood.app.data.repository.CatalogRepository
import com.malifood.app.data.repository.FavoritesRepository
import com.malifood.app.data.repository.InMemoryCartRepository
import com.malifood.app.data.repository.InMemoryFavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RestaurantUiState {
    data object Loading : RestaurantUiState

    data class Content(
        val restaurant: Restaurant,
        val dishes: List<Dish>,
        val isFollowing: Boolean
    ) : RestaurantUiState

    data class Empty(
        val restaurant: Restaurant,
        val isFollowing: Boolean
    ) : RestaurantUiState

    data class Error(
        val message: String? = null,
        val messageRes: Int? = null
    ) : RestaurantUiState
}

sealed interface CartFeedback {
    data class Added(val dishName: String) : CartFeedback
    data object Unavailable : CartFeedback
}

class RestaurantViewModel(
    private val restaurantId: String,
    private val catalogRepository: CatalogRepository = AppCatalogRepository,
    private val favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository,
    private val cartRepository: CartRepository = InMemoryCartRepository
) : ViewModel() {

    // État « Suivre » conservé uniquement en mémoire pour l'instant (non persisté).
    private var isFollowing: Boolean = false
    private var currentRestaurant: Restaurant? = null
    private var currentDishes: List<Dish> = emptyList()

    private val _uiState = MutableStateFlow<RestaurantUiState>(RestaurantUiState.Loading)
    val uiState: StateFlow<RestaurantUiState> = _uiState.asStateFlow()

    private val _pendingReplacementDish = MutableStateFlow<Dish?>(null)
    val pendingReplacementDish: StateFlow<Dish?> = _pendingReplacementDish.asStateFlow()

    private val _cartFeedback = MutableStateFlow<CartFeedback?>(null)
    val cartFeedback: StateFlow<CartFeedback?> = _cartFeedback.asStateFlow()

    val favoriteDishIds: StateFlow<Set<String>> = favoritesRepository.favoriteDishIds

    init {
        loadRestaurant()
    }

    fun loadRestaurant() {
        _uiState.value = RestaurantUiState.Loading
        viewModelScope.launch {
            try {
                val restaurant = catalogRepository.getRestaurants().find { it.id == restaurantId }
                if (restaurant == null) {
                    currentRestaurant = null
                    currentDishes = emptyList()
                    _uiState.value = RestaurantUiState.Error(message = null)
                    return@launch
                }

                currentRestaurant = restaurant
                currentDishes = catalogRepository.getDishes().filter { it.restaurantId == restaurantId }
                emitState()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = RestaurantUiState.Error(messageRes = e.toCatalogErrorMessageRes())
            }
        }
    }

    fun toggleFollow() {
        if (currentRestaurant == null) return
        isFollowing = !isFollowing
        emitState()
    }

    fun toggleFavorite(dishId: String) {
        favoritesRepository.toggle(dishId)
    }

    fun addToCart(dish: Dish) {
        when (cartRepository.add(dish)) {
            AddToCartResult.Added -> {
                _cartFeedback.value = CartFeedback.Added(dish.name)
            }
            AddToCartResult.Unavailable -> {
                _cartFeedback.value = CartFeedback.Unavailable
            }
            AddToCartResult.DifferentRestaurant -> {
                _pendingReplacementDish.value = dish
            }
        }
    }

    fun confirmReplaceCart() {
        val dish = _pendingReplacementDish.value ?: return
        _pendingReplacementDish.value = null
        when (cartRepository.add(dish, replaceExistingRestaurant = true)) {
            AddToCartResult.Added -> _cartFeedback.value = CartFeedback.Added(dish.name)
            AddToCartResult.Unavailable -> _cartFeedback.value = CartFeedback.Unavailable
            AddToCartResult.DifferentRestaurant -> Unit
        }
    }

    fun cancelReplaceCart() {
        _pendingReplacementDish.value = null
    }

    fun clearCartFeedback() {
        _cartFeedback.value = null
    }

    private fun emitState() {
        val restaurant = currentRestaurant ?: return
        _uiState.value = if (currentDishes.isEmpty()) {
            RestaurantUiState.Empty(
                restaurant = restaurant,
                isFollowing = isFollowing
            )
        } else {
            RestaurantUiState.Content(
                restaurant = restaurant,
                dishes = currentDishes,
                isFollowing = isFollowing
            )
        }
    }

    companion object {
        fun factory(
            restaurantId: String,
            catalogRepository: CatalogRepository = AppCatalogRepository,
            favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository,
            cartRepository: CartRepository = InMemoryCartRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RestaurantViewModel(
                    restaurantId,
                    catalogRepository,
                    favoritesRepository,
                    cartRepository
                ) as T
            }
        }
    }
}
