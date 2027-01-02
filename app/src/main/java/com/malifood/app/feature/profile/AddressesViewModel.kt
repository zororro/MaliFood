package com.malifood.app.feature.profile

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toAccountErrorMessageRes
import com.malifood.app.data.model.DeliveryAddress
import com.malifood.app.data.repository.AddressRepository
import com.malifood.app.data.repository.AppAddressRepository
import com.malifood.app.feature.auth.AddressFormErrors
import com.malifood.app.feature.auth.validateAddressForm
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AddressesContentState {
    data object Loading : AddressesContentState
    data object Empty : AddressesContentState
    data class Content(val addresses: List<DeliveryAddress>) : AddressesContentState
    data class Error(@param:StringRes val messageRes: Int) : AddressesContentState
}

data class AddressEditorState(
    val editingAddressId: String? = null,
    val label: String = "",
    val address: String = "",
    val neighborhood: String = "",
    val setAsDefault: Boolean = false,
    val isFirstAddress: Boolean = false,
    val errors: AddressFormErrors = AddressFormErrors(),
    @param:StringRes val errorMessageRes: Int? = null,
    val isSaving: Boolean = false
)

data class AddressesUiState(
    val contentState: AddressesContentState = AddressesContentState.Loading,
    val editorState: AddressEditorState? = null,
    val addressToDelete: DeliveryAddress? = null,
    val isBusy: Boolean = false,
    @param:StringRes val actionErrorRes: Int? = null
)

class AddressesViewModel(
    private val addressRepository: AddressRepository = AppAddressRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddressesUiState())
    val uiState: StateFlow<AddressesUiState> = _uiState.asStateFlow()

    init {
        loadAddresses()
    }

    fun loadAddresses() {
        _uiState.update { it.copy(contentState = AddressesContentState.Loading, actionErrorRes = null) }
        viewModelScope.launch {
            try {
                val list = addressRepository.getAddresses()
                _uiState.update { it.copy(contentState = list.toContentState()) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(contentState = AddressesContentState.Error(e.toAccountErrorMessageRes()))
                }
            }
        }
    }

    fun openAddDialog() {
        val currentList = (_uiState.value.contentState as? AddressesContentState.Content)?.addresses.orEmpty()
        val isFirst = currentList.isEmpty()
        _uiState.update {
            it.copy(
                actionErrorRes = null,
                editorState = AddressEditorState(
                    setAsDefault = isFirst,
                    isFirstAddress = isFirst
                )
            )
        }
    }

    fun openEditDialog(address: DeliveryAddress) {
        _uiState.update {
            it.copy(
                actionErrorRes = null,
                editorState = AddressEditorState(
                    editingAddressId = address.id,
                    label = address.label,
                    address = address.address,
                    neighborhood = address.neighborhood.orEmpty(),
                    setAsDefault = address.isDefault,
                    isFirstAddress = false
                )
            )
        }
    }

    fun dismissEditor() {
        _uiState.update { it.copy(editorState = null) }
    }

    fun onEditorLabelChange(value: String) {
        updateEditor { it.copy(label = value, errors = it.errors.copy(labelError = null), errorMessageRes = null) }
    }

    fun onEditorAddressChange(value: String) {
        updateEditor { it.copy(address = value, errors = it.errors.copy(addressError = null), errorMessageRes = null) }
    }

    fun onEditorNeighborhoodChange(value: String) {
        updateEditor { it.copy(neighborhood = value, errorMessageRes = null) }
    }

    fun onEditorSetDefaultChange(checked: Boolean) {
        updateEditor {
            if (it.isFirstAddress) it else it.copy(setAsDefault = checked, errorMessageRes = null)
        }
    }

    fun saveEditor() {
        val editor = _uiState.value.editorState ?: return
        if (editor.isSaving) return

        val validationErrors = validateAddressForm(
            label = editor.label,
            address = editor.address
        )
        if (validationErrors.hasErrors) {
            updateEditor { it.copy(errors = validationErrors, errorMessageRes = null) }
            return
        }

        updateEditor { it.copy(isSaving = true, errorMessageRes = null) }
        viewModelScope.launch {
            try {
                val updatedList = if (editor.editingAddressId == null) {
                    addressRepository.addAddress(
                        label = editor.label,
                        address = editor.address,
                        neighborhood = editor.neighborhood,
                        setAsDefault = editor.setAsDefault || editor.isFirstAddress
                    )
                } else {
                    addressRepository.updateAddress(
                        addressId = editor.editingAddressId,
                        label = editor.label,
                        address = editor.address,
                        neighborhood = editor.neighborhood,
                        setAsDefault = editor.setAsDefault
                    )
                }
                _uiState.update {
                    it.copy(
                        contentState = updatedList.toContentState(),
                        editorState = null,
                        actionErrorRes = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateEditor {
                    it.copy(
                        isSaving = false,
                        errorMessageRes = e.toAccountErrorMessageRes()
                    )
                }
            }
        }
    }

    fun setDefault(addressId: String) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true, actionErrorRes = null) }
        viewModelScope.launch {
            try {
                val updatedList = addressRepository.setDefaultAddress(addressId)
                _uiState.update {
                    it.copy(
                        contentState = updatedList.toContentState(),
                        isBusy = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        actionErrorRes = e.toAccountErrorMessageRes()
                    )
                }
            }
        }
    }

    fun requestDelete(address: DeliveryAddress) {
        _uiState.update { it.copy(addressToDelete = address, actionErrorRes = null) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(addressToDelete = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.addressToDelete ?: return
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(addressToDelete = null, isBusy = true, actionErrorRes = null) }
        viewModelScope.launch {
            try {
                val updatedList = addressRepository.deleteAddress(target.id)
                _uiState.update {
                    it.copy(
                        contentState = updatedList.toContentState(),
                        isBusy = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        actionErrorRes = e.toAccountErrorMessageRes()
                    )
                }
            }
        }
    }

    private fun updateEditor(transform: (AddressEditorState) -> AddressEditorState) {
        _uiState.update { current ->
            current.editorState?.let { current.copy(editorState = transform(it)) } ?: current
        }
    }

    private fun List<DeliveryAddress>.toContentState(): AddressesContentState =
        if (isEmpty()) AddressesContentState.Empty else AddressesContentState.Content(this)
}
