package com.malifood.app.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import com.malifood.app.R

const val WELCOME_ROUTE = "welcome"
const val SIGN_UP_ROUTE = "sign_up"
const val SIGN_IN_ROUTE = "sign_in"

const val SEARCH_ROUTE = "search"
const val RESTAURANT_ROUTE_PREFIX = "restaurant"
const val RESTAURANT_ARG_ID = "restaurantId"
const val RESTAURANT_ROUTE = "$RESTAURANT_ROUTE_PREFIX/{$RESTAURANT_ARG_ID}"
const val MY_INFO_ROUTE = "profile_info"
const val ADDRESSES_ROUTE = "profile_addresses"

fun restaurantRoute(restaurantId: String): String = "$RESTAURANT_ROUTE_PREFIX/$restaurantId"

enum class MaliFoodDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = "home",
        labelRes = R.string.title_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    CART(
        route = "cart",
        labelRes = R.string.title_cart,
        selectedIcon = Icons.Filled.ShoppingCart,
        unselectedIcon = Icons.Outlined.ShoppingCart
    ),
    FAVORITES(
        route = "favorites",
        labelRes = R.string.title_favorites,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    PROFILE(
        route = "profile",
        labelRes = R.string.title_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}
