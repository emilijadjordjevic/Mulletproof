package com.example.start.shared.data_classes.dtos.meetings

data class MeetingDetailsDto(
    val id: String,
    val title: String,
    val startsAt: String,
    val location: String,
    val description: String?,
    val isPublic: Boolean,
    val organizerId: String,
    val organizerName: String,
    val chatId: String,
    val activityTypeOptionId: Int
)