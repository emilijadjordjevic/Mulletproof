package com.example.start

data class ValidationResponse(
    val isValid: Boolean,
    val rejectionReasons: List<String>
)
