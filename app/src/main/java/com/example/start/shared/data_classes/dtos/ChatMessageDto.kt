package com.example.start.shared.data_classes.dtos

data class ChatMessageDto(
    val id: String,
    val chatId: String,
    val senderUserId: String,
    val senderName: String? = null,
    val content: String,
    val createdAt: String
)
