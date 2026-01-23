package com.example.start.shared.data_classes.dtos.meetings

data class MeetingDetailsDto(
    val id: String,
    val organizerId: String,
    val organizerName: String,
    val title: String,
    val startsAt: String,
    val location: String,
    val description: String?,
    val isPublic: Boolean,
    val activityTypeOptionId: Int,
    val chatId: String,
    val maxParticipants: Int?,
    val currentParticipantsCount: Int,
    val isOnline: Boolean,
    val onlineMeetingUrl: String?,
    val participants: List<MeetingParticipantDto>,
    val pendingInvitations: List<PendingInvitationDto>
)

data class MeetingParticipantDto(
    val userId: String,
    val firstName: String,
    val lastName: String,
    val isOrganizer: Boolean
)

data class PendingInvitationDto(
    val invitationId: String,
    val userId: String,
    val firstName: String,
    val lastName: String,
    val createdAt: String
)