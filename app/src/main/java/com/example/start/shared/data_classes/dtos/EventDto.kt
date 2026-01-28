package com.example.start.shared.data_classes.dtos

import com.google.gson.annotations.SerializedName
data class OptionsDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("imageUrl") val imageUrl: String?
)

data class AtendeeDto(
    @SerializedName("id") val id: String,
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("email") val email: String?
)

data class EventDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String?,
    @SerializedName("location") val location: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("createdByUserId") val createdByUserId: String,
    @SerializedName("universityId") val universityId: String?,
    @SerializedName("facultyId") val facultyId: String?,
    @SerializedName("studyProgramId") val studyProgramId: String?,
    @SerializedName("studyYearId") val studyYearId: String?,
    @SerializedName("attendeeCount") val attendeeCount: Int,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("options") val options: List<OptionsDto>? = null,
    @SerializedName("attendees") val attendees: List<AtendeeDto>? = null,
    @SerializedName("organizer") val organizer: AtendeeDto? = null
)
