package com.jeff.eduguide.ai

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.tasks.await

class ChatRepository {

    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance()

    sealed class ChatResult {
        data class Success(val reply: String) : ChatResult()
        data class Error(val message: String) : ChatResult()
    }

    suspend fun sendMessage(history: List<ChatMessage>): ChatResult {
        return try {
            val messagesData = history.map { msg ->
                mapOf("role" to msg.role, "content" to msg.content)
            }

            val result = functions
                .getHttpsCallable("chatWithAI")
                .call(hashMapOf("messages" to messagesData))
                .await()

            val data = result.data as? Map<*, *>
                ?: return ChatResult.Error("Invalid response format from server.")

            val reply = data["reply"] as? String
                ?: return ChatResult.Error("No reply field in server response.")

            ChatResult.Success(reply)

        } catch (e: FirebaseFunctionsException) {
            val errorMessage = when (e.code) {
                FirebaseFunctionsException.Code.UNAUTHENTICATED ->
                    "You must be logged in to use this feature."
                FirebaseFunctionsException.Code.UNAVAILABLE ->
                    "No internet connection. Please try again."
                FirebaseFunctionsException.Code.DEADLINE_EXCEEDED ->
                    "Request timed out. Please try again."
                FirebaseFunctionsException.Code.INVALID_ARGUMENT ->
                    "Invalid request. Please try again."
                FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED ->
                    "Too many requests. Please wait a moment."
                else -> "An error occurred: ${e.message}"
            }
            ChatResult.Error(errorMessage)

        } catch (e: Exception) {
            ChatResult.Error("Unexpected error: ${e.message}")
        }
    }
}
