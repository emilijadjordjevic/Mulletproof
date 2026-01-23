package com.example.start.shared.data_classes.dtos.meetings

data class MeetingParticipantDto(
    val id: String,
    val fullName: String,
    val profileImageUrl: String?,
    val ratingByCurrentUser: Int?
)