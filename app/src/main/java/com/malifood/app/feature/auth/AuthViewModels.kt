package com.malifood.app.feature.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.malifood.app.R
import com.malifood.app.core.error.toAuthErrorMessageRes
import com.malifood.app.data.repository.AppAuthRepository
import com.malifood.app.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@StringRes
fun AuthFieldError.toMessageRes(): Int = when (this) {
    AuthFieldError.REQUIRED -> R.string.auth_error_required
    AuthFieldError.INVALID_EMAIL -> R.string.auth_error_invalid_email
    AuthFieldError.INVALID_PHONE -> R.string.auth_error_invalid_phone
    AuthFieldError.PASSWORD_TOO_SHORT -> R.string.auth_error_password_too_short
    AuthFieldError.PASSWORDS_DO_NOT_MATCH -> R.string.auth_error_passwords_mismatch
}

data class SignUpUiState(
    val fullName: String = "",
    val phoneDigits: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val errors: SignUpFormErrors = SignUpFormErrors(),
    @param:StringRes val serverErrorRes: Int? = null,
    val isSubmitting: Boolean = false
)

class SignUpViewModel(
    private val authRepository: AuthRepository = AppAuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) {
        _uiState.update {
            it.copy(
                fullName = value,
                errors = it.errors.copy(fullNameError = null),
                serverErrorRes = null
            )
        }
    }

    fun onPhoneChange(value: String) {
        _uiState.update {
            it.copy(
                phoneDigits = value,
                errors = it.errors.copy(phoneError = null),
                serverErrorRes = null
            )
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                errors = it.errors.copy(emailError = null),
                serverErrorRes = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errors = it.errors.copy(passwordError = null, confirmPasswordError = null),
                serverErrorRes = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                errors = it.errors.copy(confirmPasswordError = null),
                serverErrorRes = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val validationErrors = validateSignUpForm(
            fullName = current.fullName,
            phoneDigits = current.phoneDigits,
            email = current.email,
            password = current.password,
            confirmPassword = current.confirmPassword
        )
        if (validationErrors.hasErrors) {
            _uiState.update { it.copy(errors = validationErrors, serverErrorRes = null) }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, serverErrorRes = null) }
        viewModelScope.launch {
            try {
                authRepository.signUp(
                    fullName = current.fullName.trim(),
                    phone = formatMalianPhoneE164(current.phoneDigits),
                    email = current.email.trim(),
                    password = current.password
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(serverErrorRes = e.toAuthErrorMessageRes()) }
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }
}

data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val errors: SignInFormErrors = SignInFormErrors(),
    @param:StringRes val serverErrorRes: Int? = null,
    val isSubmitting: Boolean = false
)

class SignInViewModel(
    private val authRepository: AuthRepository = AppAuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                errors = it.errors.copy(emailError = null),
                serverErrorRes = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errors = it.errors.copy(passwordError = null),
                serverErrorRes = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val validationErrors = validateSignInForm(
            email = current.email,
            password = current.password
        )
        if (validationErrors.hasErrors) {
            _uiState.update { it.copy(errors = validationErrors, serverErrorRes = null) }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, serverErrorRes = null) }
        viewModelScope.launch {
            try {
                authRepository.signIn(
                    email = current.email.trim(),
                    password = current.password
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(serverErrorRes = e.toAuthErrorMessageRes()) }
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }
}
