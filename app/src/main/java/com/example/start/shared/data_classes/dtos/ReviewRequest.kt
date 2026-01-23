package com.example.start.shared.data_classes.dtos

data class ReviewRequest(
    val reviewedUserId: String,
    val rating: Int
)
