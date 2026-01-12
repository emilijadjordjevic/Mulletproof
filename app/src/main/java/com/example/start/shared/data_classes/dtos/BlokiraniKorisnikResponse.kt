package com.example.start.shared.data_classes.dtos

import com.google.gson.annotations.SerializedName

data class BlokiraniKorisnikResponse(
    @SerializedName("userId") val userId: String,
    @SerializedName("username") val username: String
)