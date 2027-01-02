package com.malifood.app.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.malifood.app.R
import com.malifood.app.core.components.EmptyState
import com.malifood.app.core.components.ErrorState
import com.malifood.app.core.components.LoadingState
import com.malifood.app.core.theme.MaliFoodTheme
import com.malifood.app.feature.auth.toMessageRes

@Composable
fun ProfileInfoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileInfoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.profile_info_saved)
    val savedFlag = (uiState as? ProfileInfoUiState.Content)?.savedSuccessfully == true

    LaunchedEffect(savedFlag) {
        if (savedFlag) {
            snackbarHostState.showSnackbar(savedMessage)
            viewModel.consumeSavedFlag()
        }
    }

    ProfileInfoContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::loadProfile,
        onFullNameChange = viewModel::onFullNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onSave = viewModel::save,
        modifier = modifier
    )
}

@Composable
private fun ProfileInfoContent(
    uiState: ProfileInfoUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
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
                text = stringResource(R.string.profile_my_info),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        SnackbarHost(hostState = snackbarHostState)

        when (uiState) {
            ProfileInfoUiState.Loading -> {
                LoadingState(modifier = Modifier.weight(1f))
            }

            ProfileInfoUiState.Empty -> {
                EmptyState(
                    message = stringResource(R.string.profile_empty),
                    modifier = Modifier.weight(1f)
                )
            }

            is ProfileInfoUiState.Error -> {
                ErrorState(
                    message = stringResource(uiState.messageRes),
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f)
                )
            }

            is ProfileInfoUiState.Content -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.fullName,
                        onValueChange = onFullNameChange,
                        label = { Text(text = stringResource(R.string.auth_label_full_name)) },
                        singleLine = true,
                        enabled = !uiState.isSaving,
                        isError = uiState.errors.fullNameError != null,
                        supportingText = uiState.errors.fullNameError?.let { error ->
                            { Text(text = stringResource(error.toMessageRes())) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.phoneDigits,
                        onValueChange = onPhoneChange,
                        label = { Text(text = stringResource(R.string.auth_label_phone)) },
                        prefix = { Text(text = stringResource(R.string.auth_phone_prefix) + " ") },
                        singleLine = true,
                        enabled = !uiState.isSaving,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = uiState.errors.phoneError != null,
                        supportingText = uiState.errors.phoneError?.let { error ->
                            { Text(text = stringResource(error.toMessageRes())) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    uiState.serverErrorRes?.let { errorRes ->
                        Text(
                            text = stringResource(errorRes),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onSave,
                        enabled = !uiState.isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.action_save),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileInfoScreenPreview() {
    MaliFoodTheme {
        ProfileInfoContent(
            uiState = ProfileInfoUiState.Content(
                fullName = "Awa Diallo",
                phoneDigits = "70123456"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onRetry = {},
            onFullNameChange = {},
            onPhoneChange = {},
            onSave = {}
        )
    }
}
