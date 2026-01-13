package com.example.start.shared.data_classes.dtos

import com.google.gson.annotations.SerializedName

data class BlokiraniKorisnikResponse(
    @SerializedName("id", alternate = ["userId"])
    val id: String?,

    @SerializedName("firstName", alternate = ["first_name"])
    val firstName: String?,

    @SerializedName("lastName", alternate = ["last_name"])
    val lastName: String?,

    @SerializedName("facultyName", alternate = ["faculty_name"])
    val facultyName: String?,

    @SerializedName("city")
    val city: String?,

    @SerializedName("profileImageUrl", alternate = ["profile_image_url"])
    val profileImageUrl: String?
)