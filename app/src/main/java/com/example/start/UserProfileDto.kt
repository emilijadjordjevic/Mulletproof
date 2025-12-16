package com.example.start

data class UserProfileDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val profileImageUrl: String?,
    val gender: String,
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
