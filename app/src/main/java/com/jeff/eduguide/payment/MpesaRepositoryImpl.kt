package com.jeff.eduguide.payment

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import com.jeff.eduguide.utils.Result
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MpesaRepositoryImpl @Inject constructor(
    private val functions: FirebaseFunctions
) : MpesaRepository {

    override suspend fun initiateStkPush(
        phone: String,
        amount: Int,
        planName: String,
        userId: String
    ): Result<String> {
        return try {
            val data = hashMapOf(
                "phone" to phone,
                "amount" to amount,
                "planName" to planName,
                "userId" to userId
            )
            
            val result = functions
                .getHttpsCallable("initiateStkPush")
                .call(data)
                .await()
            
            val responseData = result.data as? Map<String, Any>
            val checkoutRequestId = responseData?.get("checkoutRequestId") as? String
            
            if (checkoutRequestId != null) {
                Result.Success(checkoutRequestId)
            } else {
                Result.Error("Failed to initiate STK push: No request ID returned")
            }
        } catch (e: FirebaseFunctionsException) {
            // Gracefully handle the UNIMPLEMENTED stub error
            if (e.code == FirebaseFunctionsException.Code.UNIMPLEMENTED) {
                Result.Error("M-Pesa payments are being set up. Check back soon!")
            } else {
                Result.Error(e.message ?: "Failed to initiate M-Pesa payment")
            }
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to initiate M-Pesa payment")
        }
    }

    override suspend fun checkPaymentStatus(checkoutRequestId: String): Result<PaymentStatus> {
        return try {
            val data = hashMapOf("checkoutRequestId" to checkoutRequestId)
            val result = functions
                .getHttpsCallable("checkPaymentStatus")
                .call(data)
                .await()
            
            val responseData = result.data as? Map<String, Any>
            val statusStr = responseData?.get("status") as? String
            
            val status = when (statusStr) {
                "SUCCESS" -> PaymentStatus.SUCCESS
                "FAILED" -> PaymentStatus.FAILED
                "PENDING" -> PaymentStatus.PENDING
                else -> PaymentStatus.NOT_FOUND
            }
            
            Result.Success(status)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to check payment status")
        }
    }
}
