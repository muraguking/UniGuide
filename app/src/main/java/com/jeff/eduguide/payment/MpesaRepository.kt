package com.jeff.eduguide.payment

import com.jeff.eduguide.utils.Result
import kotlinx.coroutines.flow.Flow

interface MpesaRepository {
    suspend fun initiateStkPush(phone: String, amount: Int, planName: String, userId: String): Result<String>
    suspend fun checkPaymentStatus(checkoutRequestId: String): Result<PaymentStatus>
}

enum class PaymentStatus { PENDING, SUCCESS, FAILED, NOT_FOUND }
