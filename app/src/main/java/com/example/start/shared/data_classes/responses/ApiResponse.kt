package com.example.start.shared.data_classes.responses
import com.google.gson.annotations.SerializedName

data class ApiResponse(
    @SerializedName("message") val message: String
)