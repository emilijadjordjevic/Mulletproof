package com.example.start.shared.data_classes.dtos

import com.google.gson.annotations.SerializedName

data class OptionDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("imageUrl")
    val imageUrl: String
)
