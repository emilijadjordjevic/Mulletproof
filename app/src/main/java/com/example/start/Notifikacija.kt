package com.example.start

data class Notifikacija(
    val id: Int,
    val naslov: String,
    val opis: String,
    val vremeRelativno: String,
    val datum: String? = null,
    val lokacija: String? = null,
    val tip: NotifType,
    val isUnread: Boolean = true
)

enum class NotifType {
    SASTANAK, EVENT, PORUKA
}
