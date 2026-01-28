package com.example.start.shared.data_classes.dtos

data class PresenceChangedDto(
    val chatId: String,
    val userId: String,
    val isOnline: Boolean,
    val presenceUpdatedAt: String?,
    val lastSeenAt: String?
)