package com.jeff.eduguide.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeff.eduguide.auth.AuthRepository
import com.jeff.eduguide.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MpesaViewModel @Inject constructor(
    private val mpesaRepository: MpesaRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    data class PaymentUiState(
        val isLoading: Boolean = false,
        val checkoutRequestId: String? = null,
        val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
        val error: String? = null,
        val isSuccess: Boolean = false
    )

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    fun initiatePayment(phone: String, planName: String) {
        val userId = authRepository.currentUser?.uid ?: return
        val amount = when (planName) {
            "Scholar" -> 299
            "Elite" -> 599
            else -> 0
        }
        
        if (amount == 0) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = mpesaRepository.initiateStkPush(phone, amount, planName, userId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, checkoutRequestId = result.data) }
                    startPolling(result.data)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                else -> {}
            }
        }
    }

    private fun startPolling(checkoutRequestId: String) {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val timeout = 60000L // 60 seconds

            while (System.currentTimeMillis() - startTime < timeout) {
                delay(3000) // Poll every 3 seconds
                
                when (val result = mpesaRepository.checkPaymentStatus(checkoutRequestId)) {
                    is Result.Success -> {
                        when (result.data) {
                            PaymentStatus.SUCCESS -> {
                                _uiState.update { it.copy(paymentStatus = PaymentStatus.SUCCESS, isSuccess = true) }
                                return@launch
                            }
                            PaymentStatus.FAILED -> {
                                _uiState.update { it.copy(paymentStatus = PaymentStatus.FAILED, error = "Payment failed. Please try again.") }
                                return@launch
                            }
                            else -> {
                                // Continue polling
                                _uiState.update { it.copy(paymentStatus = PaymentStatus.PENDING) }
                            }
                        }
                    }
                    is Result.Error -> {
                        // We can choose to continue or fail on network error
                    }
                    else -> {}
                }
            }
            _uiState.update { it.copy(error = "Payment timed out. Please check your M-Pesa or try again.") }
        }
    }
    
    fun resetState() {
        _uiState.value = PaymentUiState()
    }
}
