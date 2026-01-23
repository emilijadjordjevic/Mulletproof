package com.example.start.shared.data_classes.dtos.notifications

import com.google.gson.annotations.SerializedName

data class NotificationDto(
    val id: String,
    val type: String,
    val title: String,
    val body: String,
    val isRead: Boolean,
    val createdAt: String,
    val meetingId: String?,
    val meetingInviteId: String?,
    val chatId: String?,
    val chatMessageId: String?,
    @SerializedName("meetingJoinRequestId")
    val meetingJoinRequestId: String?
)
