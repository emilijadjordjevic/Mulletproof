package com.example.start.shared.data_classes.dtos

data class ValidationResponse(
    val isValid: Boolean,
    val rejectionReasons: List<String>
)