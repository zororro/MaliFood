package com.malifood.app.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.malifood.app.core.components.LoadingState
import com.malifood.app.data.repository.AppAuthRepository
import com.malifood.app.data.repository.AppProfileRepository
import com.malifood.app.data.repository.AuthSessionState
import com.malifood.app.data.repository.InMemoryCartRepository
import com.malifood.app.data.repository.InMemoryFavoritesRepository
import com.malifood.app.feature.auth.SignInScreen
import com.malifood.app.feature.auth.SignUpScreen
import com.malifood.app.feature.auth.WelcomeScreen
import com.malifood.app.feature.cart.CartScreen
import com.malifood.app.feature.favorites.FavoritesScreen
import com.malifood.app.feature.home.HomeScreen
import com.malifood.app.feature.profile.AddressesScreen
import com.malifood.app.feature.profile.ProfileInfoScreen
import com.malifood.app.feature.profile.ProfileScreen
import com.malifood.app.feature.restaurant.RestaurantScreen
import com.malifood.app.feature.search.SearchScreen

@Composable
fun MaliFoodNavigation() {
    val sessionState by AppAuthRepository.sessionState.collectAsState()

    when (sessionState) {
        AuthSessionState.Loading -> {
            LoadingState(modifier = Modifier.fillMaxSize())
        }
        AuthSessionState.Unauthenticated -> {
            AuthNavigation()
        }
        is AuthSessionState.Authenticated -> {
            MainNavigation()
        }
    }
}

@Composable
private fun AuthNavigation() {
    // Garantit qu'aucune donnée en mémoire (profil, panier, favoris) ne subsiste sans session,
    // même si le ViewModel précédent est annulé immédiatement lors de la déconnexion.
    LaunchedEffect(Unit) {
        AppProfileRepository.clear()
        InMemoryCartRepository.clear()
        InMemoryFavoritesRepository.clear()
    }

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = WELCOME_ROUTE,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(WELCOME_ROUTE) {
            WelcomeScreen(
                onCreateAccountClick = {
                    navController.navigate(SIGN_UP_ROUTE) { launchSingleTop = true }
                },
                onSignInClick = {
                    navController.navigate(SIGN_IN_ROUTE) { launchSingleTop = true }
                }
            )
        }
        composable(SIGN_UP_ROUTE) {
            SignUpScreen(onBack = { navController.popBackStack() })
        }
        composable(SIGN_IN_ROUTE) {
            SignInScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun MainNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val cartState by InMemoryCartRepository.cartState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                MaliFoodDestination.entries.forEach { destination ->
                    val label = stringResource(destination.labelRes)
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == destination.route ||
                            (destination == MaliFoodDestination.HOME &&
                                (it.route == SEARCH_ROUTE || it.route == RESTAURANT_ROUTE)) ||
                            (destination == MaliFoodDestination.PROFILE &&
                                (it.route == MY_INFO_ROUTE || it.route == ADDRESSES_ROUTE))
                    } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            val iconContent = @Composable {
                                Icon(
                                    imageVector = if (selected) {
                                        destination.selectedIcon
                                    } else {
                                        destination.unselectedIcon
                                    },
                                    contentDescription = label
                                )
                            }
                            if (destination == MaliFoodDestination.CART && cartState.totalItemCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Text(text = cartState.totalItemCount.toString())
                                        }
                                    }
                                ) {
                                    iconContent()
                                }
                            } else {
                                iconContent()
                            }
                        },
                        label = { Text(text = label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MaliFoodDestination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MaliFoodDestination.HOME.route) {
                HomeScreen(
                    onSearchClick = {
                        navController.navigate(SEARCH_ROUTE) {
                            launchSingleTop = true
                        }
                    },
                    onRestaurantClick = { restaurantId ->
                        navController.navigate(restaurantRoute(restaurantId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(SEARCH_ROUTE) {
                SearchScreen(
                    onBack = { navController.popBackStack() },
                    onRestaurantClick = { restaurantId ->
                        navController.navigate(restaurantRoute(restaurantId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(
                route = RESTAURANT_ROUTE,
                arguments = listOf(
                    navArgument(RESTAURANT_ARG_ID) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val restaurantId = backStackEntry.arguments?.getString(RESTAURANT_ARG_ID).orEmpty()
                RestaurantScreen(
                    restaurantId = restaurantId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(MaliFoodDestination.CART.route) {
                CartScreen()
            }
            composable(MaliFoodDestination.FAVORITES.route) {
                FavoritesScreen(
                    onRestaurantClick = { restaurantId ->
                        navController.navigate(restaurantRoute(restaurantId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(MaliFoodDestination.PROFILE.route) {
                ProfileScreen(
                    onMyInfoClick = {
                        navController.navigate(MY_INFO_ROUTE) {
                            launchSingleTop = true
                        }
                    },
                    onMyAddressesClick = {
                        navController.navigate(ADDRESSES_ROUTE) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(MY_INFO_ROUTE) {
                ProfileInfoScreen(onBack = { navController.popBackStack() })
            }
            composable(ADDRESSES_ROUTE) {
                AddressesScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
