package com.example.start.home.homepage


import com.example.start.shared.data_classes.enums.Gender
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserProfileDto1(
    val id: String,
    val firstName: String,
    val lastName: String,
    val profileImageUrl: String?,
    val gender: Gender?,
    val city: String,
    val universityId: String?,
    val universityName: String,
    val facultyId: String?,
    val facultyName: String,
    val studyProgramId: String?,
    val studyProgramName: String,
    val studyYearId: String?,
    val studyYearCode: String
) : Parcelable
