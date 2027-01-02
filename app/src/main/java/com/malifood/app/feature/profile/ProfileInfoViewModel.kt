package com.malifood.app.feature.profile

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toAccountErrorMessageRes
import com.malifood.app.data.repository.AppProfileRepository
import com.malifood.app.data.repository.ProfileRepository
import com.malifood.app.feature.auth.ProfileInfoFormErrors
import com.malifood.app.feature.auth.formatMalianPhoneE164
import com.malifood.app.feature.auth.stripMalianCountryCode
import com.malifood.app.feature.auth.validateProfileInfoForm
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ProfileInfoUiState {
    data object Loading : ProfileInfoUiState
    data object Empty : ProfileInfoUiState
    data class Error(@param:StringRes val messageRes: Int) : ProfileInfoUiState
    data class Content(
        val fullName: String,
        val phoneDigits: String,
        val errors: ProfileInfoFormErrors = ProfileInfoFormErrors(),
        @param:StringRes val serverErrorRes: Int? = null,
        val isSaving: Boolean = false,
        val savedSuccessfully: Boolean = false
    ) : ProfileInfoUiState
}

class ProfileInfoViewModel(
    private val profileRepository: ProfileRepository = AppProfileRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<ProfileInfoUiState>(ProfileInfoUiState.Loading)
    val uiState: StateFlow<ProfileInfoUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        _uiState.value = ProfileInfoUiState.Loading
        viewModelScope.launch {
            try {
                val profile = profileRepository.getProfile()
                _uiState.value = if (profile == null) {
                    ProfileInfoUiState.Empty
                } else {
                    ProfileInfoUiState.Content(
                        fullName = profile.fullName,
                        phoneDigits = stripMalianCountryCode(profile.phone)
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = ProfileInfoUiState.Error(e.toAccountErrorMessageRes())
            }
        }
    }

    fun onFullNameChange(value: String) {
        updateContent {
            it.copy(
                fullName = value,
                errors = it.errors.copy(fullNameError = null),
                serverErrorRes = null,
                savedSuccessfully = false
            )
        }
    }

    fun onPhoneChange(value: String) {
        updateContent {
            it.copy(
                phoneDigits = value,
                errors = it.errors.copy(phoneError = null),
                serverErrorRes = null,
                savedSuccessfully = false
            )
        }
    }

    fun consumeSavedFlag() {
        updateContent { it.copy(savedSuccessfully = false) }
    }

    fun save() {
        val current = _uiState.value as? ProfileInfoUiState.Content ?: return
        if (current.isSaving) return

        val validationErrors = validateProfileInfoForm(
            fullName = current.fullName,
            phoneDigits = current.phoneDigits
        )
        if (validationErrors.hasErrors) {
            _uiState.value = current.copy(errors = validationErrors, serverErrorRes = null)
            return
        }

        _uiState.value = current.copy(isSaving = true, serverErrorRes = null, savedSuccessfully = false)
        viewModelScope.launch {
            try {
                val updated = profileRepository.updateProfile(
                    fullName = current.fullName.trim(),
                    phone = formatMalianPhoneE164(current.phoneDigits)
                )
                _uiState.value = ProfileInfoUiState.Content(
                    fullName = updated.fullName,
                    phoneDigits = stripMalianCountryCode(updated.phone),
                    savedSuccessfully = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateContent {
                    it.copy(
                        isSaving = false,
                        serverErrorRes = e.toAccountErrorMessageRes()
                    )
                }
            }
        }
    }

    private fun updateContent(transform: (ProfileInfoUiState.Content) -> ProfileInfoUiState.Content) {
        _uiState.update { current ->
            if (current is ProfileInfoUiState.Content) transform(current) else current
        }
    }
}
