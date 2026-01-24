package com.example.start

data class ResetPasswordRequest(
    val token: String,
    val newPassword: String
)
