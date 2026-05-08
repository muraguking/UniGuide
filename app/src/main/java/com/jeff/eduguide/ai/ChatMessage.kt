package com.jeff.eduguide.ai

data class ChatMessage(
    val role: String,   // "user" or "assistant"
    val content: String
)
