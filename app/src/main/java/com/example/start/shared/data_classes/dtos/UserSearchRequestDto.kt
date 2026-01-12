package com.example.start.shared.data_classes.dtos

import com.example.start.shared.data_classes.enums.Gender

data class UserSearchRequestDto(
    val universityId: String? = null,
    val facultyId: String? = null,
    val city: String? = null,
    val gender: Gender? = null,
    val studyYearId: String? = null,
    val optionId: Int? = null,
    val programId: String? = null,
)