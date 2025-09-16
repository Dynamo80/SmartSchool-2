package com.dbsnHealth.app.model

enum class Sender {
    USER,
    AI
}

data class ChatMessage(
    val text: String,
    val sender: Sender,
    val timestamp: Long = System.currentTimeMillis()
)
