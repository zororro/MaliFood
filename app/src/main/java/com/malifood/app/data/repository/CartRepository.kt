package com.malifood.app.data.repository

import com.malifood.app.data.model.CartItem
import com.malifood.app.data.model.CartState
import com.malifood.app.data.model.Dish
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface AddToCartResult {
    data object Added : AddToCartResult
    data object Unavailable : AddToCartResult
    data object DifferentRestaurant : AddToCartResult
}

interface CartRepository {
    val cartState: StateFlow<CartState>
    fun add(dish: Dish, replaceExistingRestaurant: Boolean = false): AddToCartResult
    fun increment(dishId: String)
    fun decrement(dishId: String)
    fun remove(dishId: String)
    fun clear()
}

/**
 * Implémentation en mémoire de la logique du panier.
 * Utile aussi pour instancier un panier isolé dans les tests unitaires.
 */
class DefaultCartRepository : CartRepository {
    private val _cartState = MutableStateFlow(CartState())
    override val cartState: StateFlow<CartState> = _cartState.asStateFlow()

    override fun add(dish: Dish, replaceExistingRestaurant: Boolean): AddToCartResult {
        if (!dish.isAvailable) {
            return AddToCartResult.Unavailable
        }

        val current = _cartState.value
        val hasDifferentRestaurant =
            current.items.isNotEmpty() && current.restaurantId != dish.restaurantId

        if (hasDifferentRestaurant && !replaceExistingRestaurant) {
            return AddToCartResult.DifferentRestaurant
        }

        val baseItems = if (hasDifferentRestaurant) emptyList() else current.items
        val existingIndex = baseItems.indexOfFirst { it.dish.id == dish.id }
        val updatedItems = if (existingIndex >= 0) {
            baseItems.mapIndexed { index, item ->
                if (index == existingIndex) item.copy(quantity = item.quantity + 1) else item
            }
        } else {
            baseItems + CartItem(dish = dish, quantity = 1)
        }

        _cartState.value = CartState(
            restaurantId = dish.restaurantId,
            items = updatedItems
        )
        return AddToCartResult.Added
    }

    override fun increment(dishId: String) {
        _cartState.update { current ->
            val updatedItems = current.items.map { item ->
                if (item.dish.id == dishId) item.copy(quantity = item.quantity + 1) else item
            }
            current.copy(items = updatedItems)
        }
    }

    override fun decrement(dishId: String) {
        _cartState.update { current ->
            val updatedItems = current.items.mapNotNull { item ->
                when {
                    item.dish.id != dishId -> item
                    item.quantity > 1 -> item.copy(quantity = item.quantity - 1)
                    else -> null
                }
            }
            if (updatedItems.isEmpty()) CartState() else current.copy(items = updatedItems)
        }
    }

    override fun remove(dishId: String) {
        _cartState.update { current ->
            val updatedItems = current.items.filterNot { it.dish.id == dishId }
            if (updatedItems.isEmpty()) CartState() else current.copy(items = updatedItems)
        }
    }

    override fun clear() {
        _cartState.value = CartState()
    }
}

/**
 * Instance unique partagée entre tous les écrans.
 * Le panier est conservé uniquement en mémoire (perdu à la fermeture de l'application).
 */
object InMemoryCartRepository : CartRepository by DefaultCartRepository()
