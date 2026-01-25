package com.example.start

data class LocationRequest(
    val lat: Double,
    val lon: Double,
    val accuracyMeters: Double = 0.0,
    val source: String = "Gps",
    val isVisible: Boolean = true
)
