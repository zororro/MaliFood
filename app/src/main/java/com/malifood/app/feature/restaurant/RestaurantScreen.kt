package com.malifood.app.feature.restaurant

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.malifood.app.R
import com.malifood.app.core.components.EmptyState
import com.malifood.app.core.components.ErrorState
import com.malifood.app.core.components.LoadingState
import com.malifood.app.core.theme.DoreEtoile
import com.malifood.app.core.theme.MaliFoodTheme
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant
import com.malifood.app.data.source.FakeCatalogDataSource
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RestaurantScreen(
    restaurantId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RestaurantViewModel = viewModel(
        key = "restaurant_$restaurantId",
        factory = RestaurantViewModel.factory(restaurantId)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val favoriteDishIds by viewModel.favoriteDishIds.collectAsState()
    val pendingReplacementDish by viewModel.pendingReplacementDish.collectAsState()
    val cartFeedback by viewModel.cartFeedback.collectAsState()

    RestaurantScreenContent(
        uiState = uiState,
        favoriteDishIds = favoriteDishIds,
        pendingReplacementDish = pendingReplacementDish,
        cartFeedback = cartFeedback,
        onBack = onBack,
        onToggleFollow = viewModel::toggleFollow,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToCart = viewModel::addToCart,
        onConfirmReplaceCart = viewModel::confirmReplaceCart,
        onCancelReplaceCart = viewModel::cancelReplaceCart,
        onCartFeedbackShown = viewModel::clearCartFeedback,
        onRetry = viewModel::loadRestaurant,
        modifier = modifier
    )
}

@Composable
private fun RestaurantScreenContent(
    uiState: RestaurantUiState,
    favoriteDishIds: Set<String>,
    pendingReplacementDish: Dish?,
    cartFeedback: CartFeedback?,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Dish) -> Unit,
    onConfirmReplaceCart: () -> Unit,
    onCancelReplaceCart: () -> Unit,
    onCartFeedbackShown: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val addedMessage = if (cartFeedback is CartFeedback.Added) {
        stringResource(R.string.cart_added_confirmation, cartFeedback.dishName)
    } else {
        null
    }
    val unavailableMessage = stringResource(R.string.cart_unavailable_message)

    LaunchedEffect(cartFeedback) {
        val message = when (cartFeedback) {
            is CartFeedback.Added -> addedMessage
            is CartFeedback.Unavailable -> unavailableMessage
            null -> null
        }
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onCartFeedbackShown()
        }
    }

    if (pendingReplacementDish != null) {
        AlertDialog(
            onDismissRequest = onCancelReplaceCart,
            title = { Text(text = stringResource(R.string.cart_replace_dialog_title)) },
            text = { Text(text = stringResource(R.string.cart_replace_dialog_message)) },
            confirmButton = {
                TextButton(onClick = onConfirmReplaceCart) {
                    Text(text = stringResource(R.string.action_replace_cart))
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelReplaceCart) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }

    val topTitle = when (uiState) {
        is RestaurantUiState.Content -> uiState.restaurant.name
        is RestaurantUiState.Empty -> uiState.restaurant.name
        else -> stringResource(R.string.title_restaurant)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = topTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
        }

        when (uiState) {
            is RestaurantUiState.Loading -> {
                LoadingState(modifier = Modifier.weight(1f))
            }

            is RestaurantUiState.Error -> {
                ErrorState(
                    message = uiState.messageRes?.let { stringResource(it) }
                        ?: uiState.message
                        ?: stringResource(R.string.error_restaurant_not_found),
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f)
                )
            }

            is RestaurantUiState.Empty -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "header") {
                        RestaurantHeader(
                            restaurant = uiState.restaurant,
                            isFollowing = uiState.isFollowing,
                            onToggleFollow = onToggleFollow
                        )
                    }
                    item(key = "empty_menu") {
                        EmptyState(
                            message = stringResource(R.string.empty_menu),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp)
                        )
                    }
                }
            }

            is RestaurantUiState.Content -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "header") {
                        RestaurantHeader(
                            restaurant = uiState.restaurant,
                            isFollowing = uiState.isFollowing,
                            onToggleFollow = onToggleFollow
                        )
                    }
                    item(key = "menu_title") {
                        Text(
                            text = stringResource(R.string.label_menu),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    items(
                        items = uiState.dishes,
                        key = { it.id }
                    ) { dish ->
                        MenuDishCard(
                            dish = dish,
                            isFavorite = dish.id in favoriteDishIds,
                            onToggleFavorite = { onToggleFavorite(dish.id) },
                            onAddToCart = { onAddToCart(dish) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp)
        )
    }
}

@Composable
private fun RestaurantHeader(
    restaurant: Restaurant,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit
) {
    val formattedRating = String.format(Locale.FRANCE, "%.1f", restaurant.rating)
    val fullAddress = if (restaurant.neighborhood != null) {
        stringResource(
            R.string.restaurant_with_neighborhood,
            restaurant.address,
            restaurant.neighborhood
        )
    } else {
        restaurant.address
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(restaurant.coverImageRes),
            contentDescription = restaurant.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = restaurant.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                if (isFollowing) {
                    OutlinedButton(onClick = onToggleFollow) {
                        Text(text = stringResource(R.string.action_following))
                    }
                } else {
                    Button(
                        onClick = onToggleFollow,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(text = stringResource(R.string.action_follow))
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = DoreEtoile,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = formattedRating,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.reviews_count, restaurant.reviewCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = restaurant.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.restaurant_address_label, fullAddress),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.restaurant_hours_label, restaurant.openingHours),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.restaurant_phone_label, restaurant.phone),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuDishCard(
    dish: Dish,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedPrice = NumberFormat.getIntegerInstance(Locale.FRANCE).format(dish.priceFcfa)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(dish.imageRes),
                    contentDescription = dish.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(10.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = stringResource(R.string.price_fcfa, formattedPrice),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Surface(
                        color = if (dish.isAvailable) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        contentColor = if (dish.isAvailable) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onError
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (dish.isAvailable) {
                                stringResource(R.string.label_available)
                            } else {
                                stringResource(R.string.label_unavailable)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = if (isFavorite) {
                            stringResource(R.string.cd_remove_favorite, dish.name)
                        } else {
                            stringResource(R.string.cd_add_favorite, dish.name)
                        },
                        tint = if (isFavorite) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Button(
                onClick = onAddToCart,
                enabled = dish.isAvailable,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = stringResource(R.string.action_add_to_cart))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RestaurantScreenPreview() {
    val restaurant = FakeCatalogDataSource.restaurants.first()
    val dishes = FakeCatalogDataSource.dishes.filter { it.restaurantId == restaurant.id }
    MaliFoodTheme {
        RestaurantScreenContent(
            uiState = RestaurantUiState.Content(
                restaurant = restaurant,
                dishes = dishes,
                isFollowing = false
            ),
            favoriteDishIds = setOf(dishes.first().id),
            pendingReplacementDish = null,
            cartFeedback = null,
            onBack = {},
            onToggleFollow = {},
            onToggleFavorite = {},
            onAddToCart = {},
            onConfirmReplaceCart = {},
            onCancelReplaceCart = {},
            onCartFeedbackShown = {},
            onRetry = {}
        )
    }
}
