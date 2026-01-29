package com.example.start.shared.data_classes.dtos
import com.google.gson.annotations.SerializedName

data class ChatTypingDto(
    @SerializedName("chatId") val chatId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("isTyping") val isTyping: Boolean,
    @SerializedName("at") val at: String
)