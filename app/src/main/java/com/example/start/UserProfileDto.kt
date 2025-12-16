package com.example.start

import com.google.gson.annotations.SerializedName

data class UserProfileDto(
    @SerializedName("id") val id: String,
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("profileImageUrl") val profileImageUrl: String?,
    @SerializedName("gender") val gender: Gender?,
    @SerializedName("city") val city: String?,
    @SerializedName("universityId") val universityId: String?,
    @SerializedName("universityName") val universityName: String?,
    @SerializedName("facultyId") val facultyId: String?,
    @SerializedName("facultyName") val facultyName: String?,
    @SerializedName("studyProgramId") val studyProgramId: String?,
    @SerializedName("studyProgramName") val studyProgramName: String?,
    @SerializedName("studyYearId") val studyYearId: String?,
    @SerializedName("studyYearCode") val studyYearCode: String?
)