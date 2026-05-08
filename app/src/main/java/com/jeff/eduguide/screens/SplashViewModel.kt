package com.jeff.eduguide.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeff.eduguide.auth.AuthRepository
import com.jeff.eduguide.data.user.UserRepository
import com.jeff.eduguide.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    sealed class SplashNavigationState {
        object Loading : SplashNavigationState()
        object NavigateToLogin : SplashNavigationState()
        object NavigateToOnboarding : SplashNavigationState()
        object NavigateToHome : SplashNavigationState()
    }

    private val _navigationState = MutableStateFlow<SplashNavigationState>(SplashNavigationState.Loading)
    val navigationState: StateFlow<SplashNavigationState> = _navigationState.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val user = authRepository.currentUser
            if (user == null) {
                _navigationState.value = SplashNavigationState.NavigateToLogin
                _isLoading.value = false
            } else {
                when (val result = userRepository.getUserProfile(user.uid)) {
                    is Result.Success -> {
                        if (result.data.onboardingComplete) {
                            _navigationState.value = SplashNavigationState.NavigateToHome
                        } else {
                            _navigationState.value = SplashNavigationState.NavigateToOnboarding
                        }
                        _isLoading.value = false
                    }
                    is Result.Error -> {
                        // Fallback to login or retry? For now login
                        _navigationState.value = SplashNavigationState.NavigateToLogin
                        _isLoading.value = false
                    }
                    else -> {
                        _navigationState.value = SplashNavigationState.NavigateToLogin
                        _isLoading.value = false
                    }
                }
            }
        }
    }
}
