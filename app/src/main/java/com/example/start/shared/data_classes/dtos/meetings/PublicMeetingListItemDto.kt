package com.example.start.shared.data_classes.dtos.meetings

data class PublicMeetingListItemDto(
    val id: String,
    val title: String,
    val startsAt: String,
    val location: String,
    val maxParticipants: Int?,
    val participantsCount: Int,
    val hasFreeSpots: Boolean
)
