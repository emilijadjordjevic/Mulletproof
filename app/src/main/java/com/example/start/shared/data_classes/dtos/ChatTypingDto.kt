package com.example.start.shared.data_classes.dtos

import com.google.gson.annotations.SerializedName

data class ChatTypingDto(
    @SerializedName(value = "chatId", alternate = ["ChatId"])
    val chatId: String,

    @SerializedName(value = "userId", alternate = ["UserId"])
    val userId: String,

    @SerializedName(value = "isTyping", alternate = ["IsTyping"])
    val isTyping: Boolean,

    @SerializedName(value = "at", alternate = ["At"])
    val at: String
)