package com.malifood.app.feature.profile

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toAccountErrorMessageRes
import com.malifood.app.core.error.toAuthErrorMessageRes
import com.malifood.app.data.model.UserProfile
import com.malifood.app.data.repository.AppAuthRepository
import com.malifood.app.data.repository.AppProfileRepository
import com.malifood.app.data.repository.AuthRepository
import com.malifood.app.data.repository.AuthSessionState
import com.malifood.app.data.repository.CartRepository
import com.malifood.app.data.repository.FavoritesRepository
import com.malifood.app.data.repository.InMemoryCartRepository
import com.malifood.app.data.repository.InMemoryFavoritesRepository
import com.malifood.app.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ProfileContentState {
    data object Loading : ProfileContentState
    data object Empty : ProfileContentState
    data class Content(val profile: UserProfile, val email: String?) : ProfileContentState
    data class Error(@param:StringRes val messageRes: Int) : ProfileContentState
}

data class ProfileUiState(
    val contentState: ProfileContentState = ProfileContentState.Loading,
    val showSignOutDialog: Boolean = false,
    val isSigningOut: Boolean = false,
    @param:StringRes val signOutErrorRes: Int? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository = AppAuthRepository,
    private val profileRepository: ProfileRepository = AppProfileRepository,
    private val cartRepository: CartRepository = InMemoryCartRepository,
    private val favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            profileRepository.currentProfile.collect { cached ->
                if (cached != null) {
                    _uiState.update { current ->
                        current.copy(
                            contentState = ProfileContentState.Content(
                                profile = cached,
                                email = currentUserEmail()
                            )
                        )
                    }
                }
            }
        }
        loadProfile()
    }

    fun loadProfile() {
        _uiState.update { it.copy(contentState = ProfileContentState.Loading) }
        viewModelScope.launch {
            try {
                val profile = profileRepository.getProfile()
                _uiState.update { current ->
                    current.copy(
                        contentState = if (profile == null) {
                            ProfileContentState.Empty
                        } else {
                            ProfileContentState.Content(
                                profile = profile,
                                email = currentUserEmail()
                            )
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(contentState = ProfileContentState.Error(e.toAccountErrorMessageRes()))
                }
            }
        }
    }

    fun requestSignOut() {
        _uiState.update { it.copy(showSignOutDialog = true, signOutErrorRes = null) }
    }

    fun dismissSignOutDialog() {
        _uiState.update { it.copy(showSignOutDialog = false) }
    }

    fun confirmSignOut() {
        if (_uiState.value.isSigningOut) return
        _uiState.update { it.copy(showSignOutDialog = false, isSigningOut = true, signOutErrorRes = null) }
        viewModelScope.launch {
            try {
                authRepository.signOut()
                profileRepository.clear()
                cartRepository.clear()
                favoritesRepository.clear()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(signOutErrorRes = e.toAuthErrorMessageRes()) }
            } finally {
                _uiState.update { it.copy(isSigningOut = false) }
            }
        }
    }

    private fun currentUserEmail(): String? {
        val state = authRepository.sessionState.value
        return (state as? AuthSessionState.Authenticated)?.email
    }
}
