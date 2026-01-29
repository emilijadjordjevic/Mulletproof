package com.example.start.shared.data_classes.dtos

import com.google.gson.annotations.SerializedName

data class ChatReadReceiptDto(
    @SerializedName("chatId") val chatId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("readAt") val readAt: String
)