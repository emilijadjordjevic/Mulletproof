package com.example.start

data class CreateEventRequest(
    val title: String,
    val description: String?,
    val startTime: String,
    val endTime: String,
    val location: String,
    val universityId: String? = null,
    val facultyId: String? = null,
    val studyProgramId: String? = null,
    val studyYearId: String? = null,
    val optionIds: List<Int> = emptyList()
)
