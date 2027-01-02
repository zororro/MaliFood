package com.malifood.app.feature.profile

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toAuthErrorMessageRes
import com.malifood.app.data.repository.AppAuthRepository
import com.malifood.app.data.repository.AuthRepository
import com.malifood.app.data.repository.CartRepository
import com.malifood.app.data.repository.FavoritesRepository
import com.malifood.app.data.repository.InMemoryCartRepository
import com.malifood.app.data.repository.InMemoryFavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val showSignOutDialog: Boolean = false,
    val isSigningOut: Boolean = false,
    @param:StringRes val errorMessageRes: Int? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository = AppAuthRepository,
    private val cartRepository: CartRepository = InMemoryCartRepository,
    private val favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun requestSignOut() {
        _uiState.update { it.copy(showSignOutDialog = true, errorMessageRes = null) }
    }

    fun dismissSignOutDialog() {
        _uiState.update { it.copy(showSignOutDialog = false) }
    }

    fun confirmSignOut() {
        if (_uiState.value.isSigningOut) return
        _uiState.update { it.copy(showSignOutDialog = false, isSigningOut = true, errorMessageRes = null) }
        viewModelScope.launch {
            try {
                authRepository.signOut()
                cartRepository.clear()
                favoritesRepository.clear()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessageRes = e.toAuthErrorMessageRes()) }
            } finally {
                _uiState.update { it.copy(isSigningOut = false) }
            }
        }
    }
}
