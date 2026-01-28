package com.example.start

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.example.start.shared.data_classes.dtos.notifications.NotificationDto
//data class Notifikacija(
//    val id: String,
//    val naslov: String,
//    val opis: String,
//    val vremeRelativno: String,
//    val datum: String? = null,
//    val lokacija: String? = null,
//    val tip: NotifType,
//    val isUnread: Boolean = true,
//
//    val meetingId: String? = null,
//    val meetingInviteId: String? = null,
//    val chatId: String? = null
//)

data class Notifikacija(
    val id: String,
    val naslov: String,
    val opis: String,
    val vremeRelativno: String,
    val datum: String? = null,
    val lokacija: String? = null,

    val tip: NotifType,
    val action: NotifAction,
    val rawType: String,

    val isUnread: Boolean = true,

    val meetingId: String? = null,
    val meetingInviteId: String? = null,
    val chatId: String? = null,
    val meetingJoinRequestId: String? = null
)

enum class NotifType { SASTANAK, PORUKA, EVENT }
enum class NotifAction { NONE, INVITE_ACCEPT_DECLINE, JOINREQ_APPROVE_DECLINE }

//enum class NotifType {
//    SASTANAK, PORUKA, EVENT
//}

//object NotifMapper {
//
//    fun fromDto(dto: NotificationDto): Notifikacija {
//        val type = when (dto.type) {
//            "MeetingInvite" -> NotifType.SASTANAK
//            "ChatMessage" -> NotifType.PORUKA
//            else -> NotifType.EVENT
//        }
//
//        val timeAgo = TimeAgo.timeAgo(dto.createdAt)
//
//        val dateLine = dto.meetingId?.let { _ ->
//            try {
//                val odt = OffsetDateTime.parse(dto.createdAt)
//                val local = odt.atZoneSameInstant(ZoneId.systemDefault())
//                val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd • HH:mm")
//                local.format(fmt)
//            } catch (_: Exception) { null }
//        }
//
//        return Notifikacija(
//            id = dto.id,
//            naslov = dto.title,
//            opis = dto.body,
//            vremeRelativno = timeAgo,
//            datum = dateLine,
//            lokacija = null, // backend notif doesn't have location; keep null
//            tip = type,
//            isUnread = !dto.isRead,
//            meetingId = dto.meetingId,
//            meetingInviteId = dto.meetingInviteId,
//            chatId = dto.chatId
//        )
//    }
//}

object NotifMapper {

    fun fromDto(dto: NotificationDto): Notifikacija {

        val (uiType, action) = when (dto.type) {
            "MeetingInvite" -> NotifType.SASTANAK to NotifAction.INVITE_ACCEPT_DECLINE

            // This must be actionable for organizer notifications:
            "MeetingJoinRequest" -> NotifType.SASTANAK to NotifAction.JOINREQ_APPROVE_DECLINE

            "MeetingUpdated",
            "MeetingInviteAccepted",
            "MeetingInviteDeclined",
            "MeetingJoinRequestApproved",
            "MeetingJoinRequestDeclined" -> NotifType.SASTANAK to NotifAction.NONE

            "ChatMessage" -> NotifType.PORUKA to NotifAction.NONE
            else -> NotifType.EVENT to NotifAction.NONE
        }

        val timeAgo = TimeAgo.timeAgo(dto.createdAt)

        val dateLine = dto.meetingId?.let {
            try {
                val odt = OffsetDateTime.parse(dto.createdAt)
                val local = odt.atZoneSameInstant(ZoneId.systemDefault())
                val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd • HH:mm")
                local.format(fmt)
            } catch (_: Exception) { null }
        }

        return Notifikacija(
            id = dto.id,
            naslov = dto.title,
            opis = dto.body,
            vremeRelativno = timeAgo,
            datum = dateLine,
            lokacija = null,
            tip = uiType,
            action = action,
            rawType = dto.type,
            isUnread = !dto.isRead,
            meetingId = dto.meetingId,
            meetingInviteId = dto.meetingInviteId,
            chatId = dto.chatId,
            meetingJoinRequestId = dto.meetingJoinRequestId
        )

        android.util.Log.d(
            "NOTIF_MAP",
            "dtoType=${dto.type} -> action=$action unread=${!dto.isRead} joinReqId=${dto.meetingJoinRequestId} inviteId=${dto.meetingInviteId}"
        )
    }
}


object TimeAgo {
    fun timeAgo(createdAtIso: String): String {
        return try {
            val t = OffsetDateTime.parse(createdAtIso).toInstant()
            val now = java.time.Instant.now()
            val sec = java.time.Duration.between(t, now).seconds.coerceAtLeast(0)

            when {
                sec < 60 -> "Pre ${sec}s"
                sec < 3600 -> "Pre ${sec / 60} min"
                sec < 86400 -> "Pre ${sec / 3600} h"
                else -> "Pre ${sec / 86400} d"
            }
        } catch (_: Exception) {
            "Pre..."
        }
    }
}

