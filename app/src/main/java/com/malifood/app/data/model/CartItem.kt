package com.malifood.app.data.model

const val DELIVERY_FEE_FCFA = 500

data class CartItem(
    val dish: Dish,
    val quantity: Int
) {
    val lineTotalFcfa: Int get() = dish.priceFcfa * quantity
}

data class CartState(
    val restaurantId: String? = null,
    val items: List<CartItem> = emptyList()
) {
    val totalItemCount: Int get() = items.sumOf { it.quantity }
    val subtotalFcfa: Int get() = items.sumOf { it.lineTotalFcfa }
    val deliveryFeeFcfa: Int get() = if (items.isEmpty()) 0 else DELIVERY_FEE_FCFA
    val totalFcfa: Int get() = subtotalFcfa + deliveryFeeFcfa
    val isEmpty: Boolean get() = items.isEmpty()
}
