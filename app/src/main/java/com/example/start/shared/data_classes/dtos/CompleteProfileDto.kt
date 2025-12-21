package com.example.start.shared.data_classes.dtos

data class CompleteProfileDto(
    val email: String,
    val firstName: String,
    val lastName: String,
    val city: String,
    val studyProgramId: String,
    val studyYearId: String
)