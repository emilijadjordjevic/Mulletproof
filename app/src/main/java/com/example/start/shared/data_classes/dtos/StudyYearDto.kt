package com.example.start.shared.data_classes.dtos

import com.example.start.shared.data_classes.enums.StudyLevel

data class StudyYearDto(
    val id: String,
    val code: String,
    val yearNumber: Int,
    val level: StudyLevel
)

