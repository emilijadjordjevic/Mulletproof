package com.example.start
import com.google.gson.annotations.SerializedName

data class StudyProgramDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String
)