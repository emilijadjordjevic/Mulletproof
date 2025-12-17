package com.example.start.shared.data_classes.responses
import com.google.gson.annotations.SerializedName

data class UploadPictureResponse(
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("message") val message: String
)