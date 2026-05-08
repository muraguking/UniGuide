package com.jeff.eduguide.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.jeff.eduguide.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val authState: StateFlow<FirebaseUser?> = authRepository.getAuthStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), authRepository.currentUser)

    data class AuthUiState(
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSuccess: Boolean = false,
        val onboardingComplete: Boolean = false
    )

    private val _loginUiState = MutableStateFlow(AuthUiState())
    val loginUiState: StateFlow<AuthUiState> = _loginUiState.asStateFlow()

    private val _registerUiState = MutableStateFlow(AuthUiState())
    val registerUiState: StateFlow<AuthUiState> = _registerUiState.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _loginUiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.signInWithEmail(email, password)) {
                is Result.Success -> _loginUiState.value = AuthUiState(
                    isSuccess = true,
                    onboardingComplete = authRepository.isOnboardingComplete(result.data.uid)
                )
                is Result.Error -> _loginUiState.value = AuthUiState(error = result.message)
                else -> {}
            }
        }
    }

    fun register(name: String, email: String, password: String, phone: String, kcseYear: Int, meanGrade: String) {
        viewModelScope.launch {
            _registerUiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.registerWithEmail(email, password, name, phone, kcseYear, meanGrade)) {
                is Result.Success -> _registerUiState.value = AuthUiState(
                    isSuccess = true,
                    onboardingComplete = authRepository.isOnboardingComplete(result.data.uid)
                )
                is Result.Error -> _registerUiState.value = AuthUiState(error = result.message)
                else -> {}
            }
        }
    }

    fun signInWithGoogle(idToken: String, isRegisterFlow: Boolean = false) {
        viewModelScope.launch {
            if (isRegisterFlow) {
                _registerUiState.value = AuthUiState(isLoading = true)
            } else {
                _loginUiState.value = AuthUiState(isLoading = true)
            }
            when (val result = authRepository.signInWithGoogle(idToken)) {
                is Result.Success -> {
                    val successState = AuthUiState(
                        isSuccess = true,
                        onboardingComplete = authRepository.isOnboardingComplete(result.data.uid)
                    )
                    if (isRegisterFlow) {
                        _registerUiState.value = successState
                    } else {
                        _loginUiState.value = successState
                    }
                }
                is Result.Error -> {
                    if (isRegisterFlow) {
                        _registerUiState.value = AuthUiState(error = result.message)
                    } else {
                        _loginUiState.value = AuthUiState(error = result.message)
                    }
                }
                else -> {}
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            authRepository.sendPasswordResetEmail(email)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}
