package com.example.start.shared.data_classes.dtos

//data class Meeting( val title: String,
//                    val time: String,
//                    val location: String)
data class Meeting(
    val id: String,         // GUID sa backenda
    val title: String,
    val time: String,       // Ili Date, pa formatiraj u adapteru
    val location: String,
    val description: String? = null
)