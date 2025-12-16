package com.example.start
import com.google.gson.annotations.SerializedName

data class ApiResponse(
    @SerializedName("message") val message: String
)