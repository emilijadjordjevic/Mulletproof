package com.example.start.shared.data_classes.dtos

data class ChatMessageDeletedDto(
    val chatId: String,
    val messageId: String,
    val deletedAt: String
)