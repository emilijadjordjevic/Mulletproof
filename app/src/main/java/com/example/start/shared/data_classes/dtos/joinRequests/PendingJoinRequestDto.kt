package com.example.start.shared.data_classes.dtos.joinRequests

data class PendingJoinRequestDto(
    val requestId: String,
    val requesterUserId: String,
    val message: String?,
    val createdAt: String
)
