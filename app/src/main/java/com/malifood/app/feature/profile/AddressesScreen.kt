package com.malifood.app.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.malifood.app.data.model.DeliveryAddress
import com.malifood.app.feature.auth.toMessageRes

@Composable
fun AddressesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddressesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    AddressesContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::loadAddresses,
        onAddClick = viewModel::openAddDialog,
        onEditClick = viewModel::openEditDialog,
        onDeleteClick = viewModel::requestDelete,
        onSetDefaultClick = viewModel::setDefault,
        onDismissEditor = viewModel::dismissEditor,
        onEditorLabelChange = viewModel::onEditorLabelChange,
        onEditorAddressChange = viewModel::onEditorAddressChange,
        onEditorNeighborhoodChange = viewModel::onEditorNeighborhoodChange,
        onEditorSetDefaultChange = viewModel::onEditorSetDefaultChange,
        onSaveEditor = viewModel::saveEditor,
        onDismissDeleteDialog = viewModel::dismissDeleteDialog,
        onConfirmDelete = viewModel::confirmDelete,
        modifier = modifier
    )
}

@Composable
private fun AddressesContent(
    uiState: AddressesUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (DeliveryAddress) -> Unit,
    onDeleteClick: (DeliveryAddress) -> Unit,
    onSetDefaultClick: (String) -> Unit,
    onDismissEditor: () -> Unit,
    onEditorLabelChange: (String) -> Unit,
    onEditorAddressChange: (String) -> Unit,
    onEditorNeighborhoodChange: (String) -> Unit,
    onEditorSetDefaultChange: (Boolean) -> Unit,
    onSaveEditor: () -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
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
                text = stringResource(R.string.profile_my_addresses),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        uiState.actionErrorRes?.let { errorRes ->
            Text(
                text = stringResource(errorRes),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        when (val content = uiState.contentState) {
            AddressesContentState.Loading -> {
                LoadingState(modifier = Modifier.weight(1f))
            }

            AddressesContentState.Empty -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EmptyState(message = stringResource(R.string.empty_addresses))
                    Button(
                        onClick = onAddClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_add_address),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            is AddressesContentState.Error -> {
                ErrorState(
                    message = stringResource(content.messageRes),
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f)
                )
            }

            is AddressesContentState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = content.addresses, key = { it.id }) { item ->
                        AddressCard(
                            address = item,
                            isBusy = uiState.isBusy,
                            onSetDefaultClick = { onSetDefaultClick(item.id) },
                            onEditClick = { onEditClick(item) },
                            onDeleteClick = { onDeleteClick(item) }
                        )
                    }
                }

                Button(
                    onClick = onAddClick,
                    enabled = !uiState.isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(52.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_add_address),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    uiState.editorState?.let { editor ->
        AddressEditorDialog(
            editor = editor,
            onDismiss = onDismissEditor,
            onLabelChange = onEditorLabelChange,
            onAddressChange = onEditorAddressChange,
            onNeighborhoodChange = onEditorNeighborhoodChange,
            onSetDefaultChange = onEditorSetDefaultChange,
            onSave = onSaveEditor
        )
    }

    uiState.addressToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text(text = stringResource(R.string.delete_address_dialog_title)) },
            text = { Text(text = stringResource(R.string.delete_address_dialog_message, target.label)) },
            confirmButton = {
                TextButton(onClick = onConfirmDelete) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteDialog) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun AddressCard(
    address: DeliveryAddress,
    isBusy: Boolean,
    onSetDefaultClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = address.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (address.isDefault) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = stringResource(R.string.address_badge_default),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = address.address,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            address.neighborhood?.takeIf { it.isNotBlank() }?.let { neighborhood ->
                Text(
                    text = neighborhood,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!address.isDefault) {
                    TextButton(onClick = onSetDefaultClick, enabled = !isBusy) {
                        Text(text = stringResource(R.string.action_set_default_address))
                    }
                }
                TextButton(onClick = onEditClick, enabled = !isBusy) {
                    Text(text = stringResource(R.string.action_edit))
                }
                TextButton(onClick = onDeleteClick, enabled = !isBusy) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AddressEditorDialog(
    editor: AddressEditorState,
    onDismiss: () -> Unit,
    onLabelChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onNeighborhoodChange: (String) -> Unit,
    onSetDefaultChange: (Boolean) -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!editor.isSaving) onDismiss() },
        title = {
            Text(
                text = stringResource(
                    if (editor.editingAddressId == null) {
                        R.string.action_add_address
                    } else {
                        R.string.action_edit_address
                    }
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = editor.label,
                    onValueChange = onLabelChange,
                    label = { Text(text = stringResource(R.string.address_label_field)) },
                    placeholder = { Text(text = stringResource(R.string.address_label_placeholder)) },
                    singleLine = true,
                    enabled = !editor.isSaving,
                    isError = editor.errors.labelError != null,
                    supportingText = editor.errors.labelError?.let { error ->
                        { Text(text = stringResource(error.toMessageRes())) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editor.address,
                    onValueChange = onAddressChange,
                    label = { Text(text = stringResource(R.string.address_street_field)) },
                    enabled = !editor.isSaving,
                    isError = editor.errors.addressError != null,
                    supportingText = editor.errors.addressError?.let { error ->
                        { Text(text = stringResource(error.toMessageRes())) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editor.neighborhood,
                    onValueChange = onNeighborhoodChange,
                    label = { Text(text = stringResource(R.string.address_neighborhood_field)) },
                    singleLine = true,
                    enabled = !editor.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = editor.setAsDefault || editor.isFirstAddress,
                        onCheckedChange = onSetDefaultChange,
                        enabled = !editor.isSaving && !editor.isFirstAddress
                    )
                    Text(
                        text = stringResource(R.string.address_set_default_checkbox),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                editor.errorMessageRes?.let { errorRes ->
                    Text(
                        text = stringResource(errorRes),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !editor.isSaving) {
                if (editor.isSaving) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(text = stringResource(R.string.action_save))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !editor.isSaving) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun AddressesScreenPreview() {
    MaliFoodTheme {
        AddressesContent(
            uiState = AddressesUiState(
                contentState = AddressesContentState.Content(
                    listOf(
                        DeliveryAddress(
                            id = "1",
                            userId = "u1",
                            label = "Maison",
                            address = "Rue 312, Porte 45",
                            neighborhood = "ACI 2000",
                            isDefault = true
                        ),
                        DeliveryAddress(
                            id = "2",
                            userId = "u1",
                            label = "Bureau",
                            address = "Immeuble Mali",
                            neighborhood = "Hippodrome",
                            isDefault = false
                        )
                    )
                )
            ),
            onBack = {},
            onRetry = {},
            onAddClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onSetDefaultClick = {},
            onDismissEditor = {},
            onEditorLabelChange = {},
            onEditorAddressChange = {},
            onEditorNeighborhoodChange = {},
            onEditorSetDefaultChange = {},
            onSaveEditor = {},
            onDismissDeleteDialog = {},
            onConfirmDelete = {}
        )
    }
}
