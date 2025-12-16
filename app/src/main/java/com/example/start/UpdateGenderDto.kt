package com.example.start
import com.google.gson.annotations.SerializedName

data class UpdateGenderDto(
    @SerializedName("gender") val gender: Gender
)