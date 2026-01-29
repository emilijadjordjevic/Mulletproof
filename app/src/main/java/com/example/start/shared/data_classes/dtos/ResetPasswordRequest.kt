package com.example.start.shared.data_classes.dtos

data class ResetPasswordRequest(
    val token: String,
    val newPassword: String
)