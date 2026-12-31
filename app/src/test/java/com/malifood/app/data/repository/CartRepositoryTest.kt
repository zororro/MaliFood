package com.malifood.app.data.repository

import com.malifood.app.data.model.DELIVERY_FEE_FCFA
import com.malifood.app.data.model.Dish
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CartRepositoryTest {

    private val tacos = Dish(
        id = "dish_tacos",
        restaurantId = "rest_1",
        categoryId = "cat_1",
        name = "Tacos croustillant",
        priceFcfa = 2000,
        imageRes = 0,
        isAvailable = true,
        rating = 4.6,
        likesCount = 10
    )

    private val poulet = Dish(
        id = "dish_poulet",
        restaurantId = "rest_1",
        categoryId = "cat_1",
        name = "Poulet braisé",
        priceFcfa = 2500,
        imageRes = 0,
        isAvailable = true,
        rating = 4.7,
        likesCount = 20
    )

    private val spaghettiAutreResto = Dish(
        id = "dish_spaghetti",
        restaurantId = "rest_2",
        categoryId = "cat_2",
        name = "Spaghetti maison",
        priceFcfa = 2000,
        imageRes = 0,
        isAvailable = true,
        rating = 4.5,
        likesCount = 15
    )

    private val lasagnesIndispo = Dish(
        id = "dish_lasagnes",
        restaurantId = "rest_2",
        categoryId = "cat_2",
        name = "Lasagnes maison",
        priceFcfa = 2500,
        imageRes = 0,
        isAvailable = false,
        rating = 4.2,
        likesCount = 5
    )

    @Test
    fun emptyCart_hasZeroTotalsAndNoDeliveryFee() {
        val repo = DefaultCartRepository()
        val state = repo.cartState.value

        assertTrue(state.isEmpty)
        assertNull(state.restaurantId)
        assertEquals(0, state.totalItemCount)
        assertEquals(0, state.subtotalFcfa)
        assertEquals(0, state.deliveryFeeFcfa)
        assertEquals(0, state.totalFcfa)
    }

    @Test
    fun addUnavailableDish_isRejectedAndLeavesCartEmpty() {
        val repo = DefaultCartRepository()

        val result = repo.add(lasagnesIndispo)

        assertEquals(AddToCartResult.Unavailable, result)
        assertTrue(repo.cartState.value.isEmpty)
        assertEquals(0, repo.cartState.value.totalFcfa)
    }

    @Test
    fun addDishesFromSameRestaurant_computesSubtotalDeliveryAndTotal() {
        val repo = DefaultCartRepository()

        assertEquals(AddToCartResult.Added, repo.add(tacos))
        assertEquals(AddToCartResult.Added, repo.add(tacos))
        assertEquals(AddToCartResult.Added, repo.add(poulet))

        val state = repo.cartState.value
        assertEquals("rest_1", state.restaurantId)
        assertEquals(3, state.totalItemCount)
        assertEquals(6500, state.subtotalFcfa)
        assertEquals(DELIVERY_FEE_FCFA, state.deliveryFeeFcfa)
        assertEquals(7000, state.totalFcfa)
    }

    @Test
    fun addDishFromDifferentRestaurant_requiresConfirmationWithoutModifyingCart() {
        val repo = DefaultCartRepository()
        repo.add(tacos)

        val result = repo.add(spaghettiAutreResto)

        assertEquals(AddToCartResult.DifferentRestaurant, result)
        assertEquals("rest_1", repo.cartState.value.restaurantId)
        assertEquals(1, repo.cartState.value.items.size)
        assertEquals(tacos.id, repo.cartState.value.items.first().dish.id)
    }

    @Test
    fun addDishFromDifferentRestaurant_withReplace_clearsPreviousItems() {
        val repo = DefaultCartRepository()
        repo.add(tacos)
        repo.add(poulet)

        val result = repo.add(spaghettiAutreResto, replaceExistingRestaurant = true)

        assertEquals(AddToCartResult.Added, result)
        val state = repo.cartState.value
        assertEquals("rest_2", state.restaurantId)
        assertEquals(1, state.totalItemCount)
        assertEquals(2000, state.subtotalFcfa)
        assertEquals(500, state.deliveryFeeFcfa)
        assertEquals(2500, state.totalFcfa)
    }

    @Test
    fun replaceWithUnavailableDish_isRejectedAndPreservesExistingCart() {
        val repo = DefaultCartRepository()
        repo.add(tacos)

        val result = repo.add(lasagnesIndispo, replaceExistingRestaurant = true)

        assertEquals(AddToCartResult.Unavailable, result)
        assertEquals("rest_1", repo.cartState.value.restaurantId)
        assertEquals(1, repo.cartState.value.totalItemCount)
    }

    @Test
    fun incrementDecrementRemoveAndClear_keepTotalsExact() {
        val repo = DefaultCartRepository()
        repo.add(tacos)
        repo.add(poulet)

        repo.increment(tacos.id)
        assertEquals(3, repo.cartState.value.totalItemCount)
        assertEquals(6500, repo.cartState.value.subtotalFcfa)

        repo.decrement(tacos.id)
        assertEquals(2, repo.cartState.value.totalItemCount)
        assertEquals(4500, repo.cartState.value.subtotalFcfa)

        repo.remove(poulet.id)
        assertEquals(1, repo.cartState.value.totalItemCount)
        assertEquals(2000, repo.cartState.value.subtotalFcfa)
        assertEquals(2500, repo.cartState.value.totalFcfa)

        repo.decrement(tacos.id)
        assertTrue(repo.cartState.value.isEmpty)
        assertNull(repo.cartState.value.restaurantId)
        assertEquals(0, repo.cartState.value.deliveryFeeFcfa)
        assertEquals(0, repo.cartState.value.totalFcfa)

        repo.add(tacos)
        repo.clear()
        assertTrue(repo.cartState.value.isEmpty)
        assertEquals(0, repo.cartState.value.totalFcfa)
    }
}
