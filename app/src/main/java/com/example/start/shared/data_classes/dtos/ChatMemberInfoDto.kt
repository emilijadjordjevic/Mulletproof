package com.example.start.shared.data_classes.dtos

data class ChatMemberInfoDto(
    val userId: String,
    val fullName: String,
    val profileImageUrl: String?,
    val status: Int,
    val statusUpdatedAt: String?,
    val latitude: Double?,
    val longitude: Double?,
    val isLocationVisible: Boolean,
    val locationUpdatedAt: String?,
    val lastReadAt: String?,

    val presenceStatus: Int,
    val presenceUpdatedAt: String?,
    val lastSeenAt: String?
)