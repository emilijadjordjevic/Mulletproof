package com.example.start.shared.data_classes.dtos

data class LocationRequest(
    val lat: Double,
    val lon: Double,
    val accuracyMeters: Double = 0.0,
    val source: String = "Gps",
    val isVisible: Boolean = true
)