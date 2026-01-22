package com.example.start.shared.data_classes.dtos.meetings

data class CreateMeetingRequest(
    val title: String,
    val startsAt: String,
    val location: String,
    val description: String?,
    val isPublic: Boolean,
    val activityTypeOptionId: Int,
    val invitedUserIds: List<String>,
    val maxParticipants: Int?,
    val isOnline: Boolean,
    val onlineMeetingUrl: String?
)
