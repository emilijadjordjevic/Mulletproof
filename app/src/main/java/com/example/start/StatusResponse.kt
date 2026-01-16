package com.example.start

data class StatusResponse(
    val status: String,
    val updateAt: String
)

data class UpdateStatusRequest(
    val status: String
)
