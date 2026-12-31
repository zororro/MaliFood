package com.malifood.app.feature.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toCatalogErrorMessageRes
import com.malifood.app.data.model.CartState
import com.malifood.app.data.repository.AppCatalogRepository
import com.malifood.app.data.repository.CartRepository
import com.malifood.app.data.repository.CatalogRepository
import com.malifood.app.data.repository.InMemoryCartRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CartUiState {
    data object Loading : CartUiState

    data class Content(
        val restaurantName: String,
        val cartState: CartState
    ) : CartUiState

    data object Empty : CartUiState

    data class Error(
        val message: String? = null,
        val messageRes: Int? = null
    ) : CartUiState
}

class CartViewModel(
    private val cartRepository: CartRepository = InMemoryCartRepository,
    private val catalogRepository: CatalogRepository = AppCatalogRepository
) : ViewModel() {

    private var restaurantNamesById: Map<String, String> = emptyMap()
    private var catalogLoaded: Boolean = false

    private val _uiState = MutableStateFlow<CartUiState>(CartUiState.Loading)
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        loadCatalog()
        viewModelScope.launch {
            cartRepository.cartState.collect { cart ->
                if (catalogLoaded) {
                    emitState(cart)
                }
            }
        }
    }

    fun loadCatalog() {
        _uiState.value = CartUiState.Loading
        viewModelScope.launch {
            try {
                restaurantNamesById = catalogRepository.getRestaurants().associate { it.id to it.name }
                catalogLoaded = true
                emitState(cartRepository.cartState.value)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                catalogLoaded = false
                _uiState.value = CartUiState.Error(messageRes = e.toCatalogErrorMessageRes())
            }
        }
    }

    fun increment(dishId: String) {
        cartRepository.increment(dishId)
    }

    fun decrement(dishId: String) {
        val item = cartRepository.cartState.value.items.find { it.dish.id == dishId } ?: return
        if (item.quantity > 1) {
            cartRepository.decrement(dishId)
        }
    }

    fun remove(dishId: String) {
        cartRepository.remove(dishId)
    }

    fun clearCart() {
        cartRepository.clear()
    }

    private fun emitState(cart: CartState) {
        _uiState.value = if (cart.isEmpty) {
            CartUiState.Empty
        } else {
            val restaurantName = cart.restaurantId?.let { restaurantNamesById[it] }.orEmpty()
            CartUiState.Content(
                restaurantName = restaurantName,
                cartState = cart
            )
        }
    }

    companion object {
        fun factory(
            cartRepository: CartRepository = InMemoryCartRepository,
            catalogRepository: CatalogRepository = AppCatalogRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CartViewModel(cartRepository, catalogRepository) as T
            }
        }
    }
}
