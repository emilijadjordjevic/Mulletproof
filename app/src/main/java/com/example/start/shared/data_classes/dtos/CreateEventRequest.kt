package com.example.start.shared.data_classes.dtos

data class CreateEventRequest(
    val title: String,
    val description: String?,
    val startTime: String,
    val endTime: String,
    val location: String,
    val imageUrl: String? = null,
    val optionIds: List<Int> = emptyList()
)