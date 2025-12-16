package com.example.start;
import com.google.gson.annotations.SerializedName;

data class StudyYearDto(
    @SerializedName("id") val id: String,
    @SerializedName("code") val code: String,
    @SerializedName("yearNumber") val yearNumber: Int,
    @SerializedName("level") val level: StudyLevel
)