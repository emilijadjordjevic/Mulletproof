package com.example.start.shared.data_classes.dtos

data class MeetingReviewRequest(
    val reviewedUserId: String,
    val rating: Int,
    val comment: String? = null
)
