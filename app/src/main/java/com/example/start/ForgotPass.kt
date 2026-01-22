package com.example.start

data class PasswordResetRequest(
    val email: String
)

data class PasswordResetConfirm(
    val token: String,
    val newPassword: String
)
