package com.jeff.eduguide.ai

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Holds the currently streaming text visible on screen
    var streamingText by mutableStateOf("")
        private set
    var isStreaming by mutableStateOf(false)
        private set

    fun sendMessage(userInput: String) {
        val trimmed = userInput.trim()
        if (trimmed.isEmpty() || isLoading || isStreaming) return

        errorMessage = null
        messages.add(ChatMessage(role = "user", content = trimmed))
        isLoading = true
        streamingText = ""

        viewModelScope.launch {
            when (val result = repository.sendMessage(messages.toList())) {
                is ChatRepository.ChatResult.Success -> {
                    isLoading = false
                    // Typewriter effect — reveal characters one by one
                    isStreaming = true
                    val fullText = result.reply
                    for (i in fullText.indices) {
                        streamingText = fullText.substring(0, i + 1)
                        delay(8) // 8ms per character — fast but visible
                    }
                    // Once done streaming, commit to messages list
                    messages.add(ChatMessage(role = "assistant", content = fullText))
                    streamingText = ""
                    isStreaming = false
                }
                is ChatRepository.ChatResult.Error -> {
                    isLoading = false
                    errorMessage = result.message
                    if (messages.isNotEmpty()) messages.removeAt(messages.size - 1)
                }
            }
        }
    }

    fun clearError() { errorMessage = null }
    fun clearConversation() {
        messages.clear()
        errorMessage = null
        streamingText = ""
        isStreaming = false
    }
}
