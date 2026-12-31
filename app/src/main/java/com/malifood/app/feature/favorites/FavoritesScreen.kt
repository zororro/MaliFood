package com.malifood.app.feature.favorites

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.malifood.app.core.theme.MaliFoodTheme
import com.malifood.app.data.source.FakeCatalogDataSource
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FavoritesScreen(
    modifier: Modifier = Modifier,
    onRestaurantClick: (String) -> Unit = {},
    viewModel: FavoritesViewModel = viewModel(factory = FavoritesViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsState()

    FavoritesScreenContent(
        uiState = uiState,
        onRestaurantClick = onRestaurantClick,
        onRemoveFavorite = viewModel::removeFavorite,
        onClearAll = viewModel::clearAllFavorites,
        onRetry = viewModel::loadCatalog,
        modifier = modifier
    )
}

@Composable
private fun FavoritesScreenContent(
    uiState: FavoritesUiState,
    onRestaurantClick: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onClearAll: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = stringResource(R.string.clear_favorites_dialog_title)) },
            text = { Text(text = stringResource(R.string.clear_favorites_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(R.string.action_confirm_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.title_favorites),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (uiState is FavoritesUiState.Content) {
                TextButton(
                    onClick = { showClearDialog = true },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(R.string.action_clear_favorites))
                }
            }
        }

        when (uiState) {
            is FavoritesUiState.Loading -> {
                LoadingState(modifier = Modifier.weight(1f))
            }

            is FavoritesUiState.Error -> {
                ErrorState(
                    message = uiState.messageRes?.let { stringResource(it) }
                        ?: uiState.message
                        ?: stringResource(R.string.error_generic),
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f)
                )
            }

            is FavoritesUiState.Empty -> {
                EmptyState(
                    message = stringResource(R.string.empty_favorites),
                    modifier = Modifier.weight(1f)
                )
            }

            is FavoritesUiState.Content -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.items,
                        key = { it.dish.id }
                    ) { item ->
                        FavoriteDishCard(
                            item = item,
                            onRestaurantClick = { onRestaurantClick(item.dish.restaurantId) },
                            onRemoveFavorite = { onRemoveFavorite(item.dish.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteDishCard(
    item: FavoriteDishItem,
    onRestaurantClick: () -> Unit,
    onRemoveFavorite: () -> Unit
) {
    val dish = item.dish
    val formattedPrice = NumberFormat.getIntegerInstance(Locale.FRANCE).format(dish.priceFcfa)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRestaurantClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!dish.isAvailable) {
                        Surface(
                            color = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.label_unavailable),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.price_fcfa, formattedPrice),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = item.restaurantName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable(onClick = onRestaurantClick)
                )
            }

            IconButton(onClick = onRemoveFavorite) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = stringResource(R.string.cd_remove_favorite, dish.name),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenPreview() {
    val restaurantsById = FakeCatalogDataSource.restaurants.associateBy { it.id }
    val sampleItems = FakeCatalogDataSource.dishes.take(2).map { dish ->
        FavoriteDishItem(
            dish = dish,
            restaurantName = restaurantsById[dish.restaurantId]?.name.orEmpty()
        )
    }
    MaliFoodTheme {
        FavoritesScreenContent(
            uiState = FavoritesUiState.Content(items = sampleItems),
            onRestaurantClick = {},
            onRemoveFavorite = {},
            onClearAll = {},
            onRetry = {}
        )
    }
}
