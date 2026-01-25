package com.example.start

data class NearbyUser(
    val id: String,
    val firstName: String,
    val lastName: String,
    val profileImageUrl: String?,
    val lat: Double,
    val lon: Double,
    val distanceMeters: Double
)
