package com.example.start.shared.data_classes.dtos

data class ChatInviteDto(
    val id: String,
    val chatId: String,
    val invitedUserId: String,
    val invitedByUserId: String,
    val status: String,
    val createdAt: String
)