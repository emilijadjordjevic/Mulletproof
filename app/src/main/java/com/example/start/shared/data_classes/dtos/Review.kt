package com.example.start.shared.data_classes.dtos

data class ReviewsResponse(
    val averageRating: Double?,
    val reviews: List<Review>
)

data class Review(
    val id: String,
    val rating: Double,
    val comment: String?
)

data class MeetingsCountResponse(
    val count: Int
)
