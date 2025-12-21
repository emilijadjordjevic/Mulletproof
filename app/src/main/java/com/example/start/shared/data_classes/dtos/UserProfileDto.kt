package com.example.start.shared.data_classes.dtos

import com.example.start.shared.data_classes.enums.Gender

data class UserProfileDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val profileImageUrl: String?,
    val gender: Gender,
    val city: String,
    val universityId: String?,
    val universityName: String,
    val facultyId: String?,
    val facultyName: String,
    val studyProgramId: String?,
    val studyProgramName: String,
    val studyYearId: String?,
    val studyYearCode: String
)
