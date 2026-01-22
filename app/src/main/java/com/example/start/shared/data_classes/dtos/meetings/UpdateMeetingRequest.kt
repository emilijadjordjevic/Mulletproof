package com.example.start.shared.data_classes.dtos.meetings

data class UpdateMeetingRequest(
    val title: String,
    val startsAt: String,
    val location: String,
    val description: String?,
    val isPublic: Boolean,
    val activityTypeOptionId: Int,
    val maxParticipants: Int?,
    val isOnline: Boolean,
    val onlineMeetingUrl: String?
)