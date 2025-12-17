package com.example.start.shared.data_classes.dtos
import com.example.start.shared.data_classes.enums.Gender
import com.google.gson.annotations.SerializedName

data class UpdateGenderDto(
    @SerializedName("gender") val gender: Gender
)