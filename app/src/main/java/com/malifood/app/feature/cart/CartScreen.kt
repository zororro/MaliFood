package com.malifood.app.feature.cart

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.malifood.app.R
import com.malifood.app.core.components.EmptyState
import com.malifood.app.core.components.ErrorState
import com.malifood.app.core.components.LoadingState
import com.malifood.app.core.theme.MaliFoodTheme
import com.malifood.app.data.model.CartItem
import com.malifood.app.data.model.CartState
import com.malifood.app.data.source.FakeCatalogDataSource
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CartScreen(
    modifier: Modifier = Modifier,
    viewModel: CartViewModel = viewModel(factory = CartViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsState()

    CartScreenContent(
        uiState = uiState,
        onIncrement = viewModel::increment,
        onDecrement = viewModel::decrement,
        onRemove = viewModel::remove,
        onClearCart = viewModel::clearCart,
        onRetry = viewModel::loadCatalog,
        modifier = modifier
    )
}

@Composable
private fun CartScreenContent(
    uiState: CartUiState,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClearCart: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val orderComingSoonMessage = stringResource(R.string.order_coming_soon)

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = stringResource(R.string.clear_cart_dialog_title)) },
            text = { Text(text = stringResource(R.string.clear_cart_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearCart()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(R.string.action_confirm_clear_cart))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }

    val isCartContent = uiState is CartUiState.Content
    val restaurantName = (uiState as? CartUiState.Content)?.restaurantName.orEmpty()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isCompactHeight = maxHeight < 520.dp

        if (uiState is CartUiState.Content && isCompactHeight) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "header") {
                    CartHeader(
                        restaurantName = restaurantName,
                        showClearAction = true,
                        onClearClick = { showClearDialog = true }
                    )
                }
                items(
                    items = uiState.cartState.items,
                    key = { it.dish.id }
                ) { item ->
                    CartLineCard(
                        item = item,
                        onIncrement = { onIncrement(item.dish.id) },
                        onDecrement = { onDecrement(item.dish.id) },
                        onRemove = { onRemove(item.dish.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item(key = "summary_footer") {
                    CartSummaryFooter(
                        cartState = uiState.cartState,
                        onPlaceOrderClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(orderComingSoonMessage)
                            }
                        }
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                CartHeader(
                    restaurantName = restaurantName,
                    showClearAction = isCartContent,
                    onClearClick = { showClearDialog = true }
                )

                when (uiState) {
                    is CartUiState.Loading -> {
                        LoadingState(modifier = Modifier.weight(1f))
                    }

                    is CartUiState.Error -> {
                        ErrorState(
                            message = uiState.messageRes?.let { stringResource(it) }
                                ?: uiState.message
                                ?: stringResource(R.string.error_generic),
                            onRetry = onRetry,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    is CartUiState.Empty -> {
                        EmptyState(
                            message = stringResource(R.string.empty_cart),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    is CartUiState.Content -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = uiState.cartState.items,
                                key = { it.dish.id }
                            ) { item ->
                                CartLineCard(
                                    item = item,
                                    onIncrement = { onIncrement(item.dish.id) },
                                    onDecrement = { onDecrement(item.dish.id) },
                                    onRemove = { onRemove(item.dish.id) }
                                )
                            }
                        }

                        CartSummaryFooter(
                            cartState = uiState.cartState,
                            onPlaceOrderClick = {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(orderComingSoonMessage)
                                }
                            }
                        )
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
private fun CartHeader(
    restaurantName: String,
    showClearAction: Boolean,
    onClearClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.cart_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (restaurantName.isNotBlank()) {
                Text(
                    text = restaurantName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (showClearAction) {
            TextButton(
                onClick = onClearClick,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(text = stringResource(R.string.action_clear_cart))
            }
        }
    }
}

@Composable
private fun CartLineCard(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dish = item.dish
    val numberFormat = NumberFormat.getIntegerInstance(Locale.FRANCE)
    val unitPriceFormatted = numberFormat.format(dish.priceFcfa)
    val lineTotalFormatted = numberFormat.format(item.lineTotalFcfa)
    val decreaseDesc = stringResource(R.string.cd_decrease_quantity, dish.name)
    val increaseDesc = stringResource(R.string.cd_increase_quantity, dish.name)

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
                        .size(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.price_unit_fcfa, unitPriceFormatted),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.cd_remove_from_cart, dish.name),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedIconButton(
                        onClick = onDecrement,
                        enabled = item.quantity > 1,
                        modifier = Modifier
                            .size(36.dp)
                            .semantics { contentDescription = decreaseDesc }
                    ) {
                        Text(
                            text = stringResource(R.string.symbol_minus),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = item.quantity.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedIconButton(
                        onClick = onIncrement,
                        modifier = Modifier
                            .size(36.dp)
                            .semantics { contentDescription = increaseDesc }
                    ) {
                        Text(
                            text = stringResource(R.string.symbol_plus),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.price_fcfa, lineTotalFormatted),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun CartSummaryFooter(
    cartState: CartState,
    onPlaceOrderClick: () -> Unit
) {
    val numberFormat = NumberFormat.getIntegerInstance(Locale.FRANCE)
    val subtotal = numberFormat.format(cartState.subtotalFcfa)
    val delivery = numberFormat.format(cartState.deliveryFeeFcfa)
    val total = numberFormat.format(cartState.totalFcfa)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryRow(
                label = stringResource(R.string.cart_subtotal),
                value = stringResource(R.string.price_fcfa, subtotal),
                isTotal = false
            )
            SummaryRow(
                label = stringResource(R.string.cart_delivery_fee),
                value = stringResource(R.string.price_fcfa, delivery),
                isTotal = false
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SummaryRow(
                label = stringResource(R.string.cart_total),
                value = stringResource(R.string.price_fcfa, total),
                isTotal = true
            )
            Button(
                onClick = onPlaceOrderClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = stringResource(R.string.action_place_order))
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    isTotal: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isTotal) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyMedium
            },
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
            color = if (isTotal) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        Text(
            text = value,
            style = if (isTotal) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.bodyMedium
            },
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Medium,
            color = if (isTotal) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CartScreenPreview() {
    val restaurant = FakeCatalogDataSource.restaurants.first()
    val dishes = FakeCatalogDataSource.dishes.filter { it.restaurantId == restaurant.id }.take(2)
    val items = listOf(
        CartItem(dish = dishes[0], quantity = 2),
        CartItem(dish = dishes[1], quantity = 1)
    )
    MaliFoodTheme {
        CartScreenContent(
            uiState = CartUiState.Content(
                restaurantName = restaurant.name,
                cartState = CartState(restaurantId = restaurant.id, items = items)
            ),
            onIncrement = {},
            onDecrement = {},
            onRemove = {},
            onClearCart = {},
            onRetry = {}
        )
    }
}
