package com.example.start.home.homepage

import android.os.Parcelable
import com.example.start.shared.data_classes.enums.Gender
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserProfileDto1(
    @SerializedName("id")
    val id: String?,
//
//    @SerializedName("username")
//    val username: String?,

    @SerializedName("firstName")
    val firstName: String?,

    @SerializedName("lastName")
    val lastName: String?,

    @SerializedName("profileImageUrl")
    val profileImageUrl: String?,

    @SerializedName("gender")
    val gender: Gender?,

    @SerializedName("city")
    val city: String?,

    @SerializedName("universityId")
    val universityId: String?,

    @SerializedName("universityName")
    val universityName: String?,

    @SerializedName("facultyId")
    val facultyId: String?,

    @SerializedName("facultyName")
    val facultyName: String?,

    @SerializedName("studyProgramId")
    val studyProgramId: String?,

    @SerializedName("studyProgramName")
    val studyProgramName: String?,

    @SerializedName("studyYearId")
    val studyYearId: String?,

    @SerializedName("studyYearCode")
    val studyYearCode: String?
) : Parcelable