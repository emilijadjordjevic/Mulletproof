package com.example.start.shared.data_classes.dtos

data class NearbyUser(
    val id: String,
    val firstName: String,
    val lastName: String,
    val profileImageUrl: String?,
    val City: String?,
    val FacultyName: String?,
    val lat: Double,
    val lon: Double,
    val distanceMeters: Double
)