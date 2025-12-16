package com.example.start
import com.google.gson.annotations.SerializedName

data class UploadPictureResponse(
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("message") val message: String
)