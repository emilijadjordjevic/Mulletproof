package com.example.start.shared.data_classes.dtos

data class UserQuerySearchRequestDto(
    val query: String,
    val limit: Int = 20
)