package com.example.start.shared.data_classes.dtos
import com.example.start.shared.data_classes.enums.Gender
import com.google.gson.annotations.SerializedName

data class UpdateUserProfileDto(
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("gender") val gender: Gender?,
    @SerializedName("city") val city: String?,
    @SerializedName("studyProgramId") val studyProgramId: String?,
    @SerializedName("studyYearId") val studyYearId: String?
)