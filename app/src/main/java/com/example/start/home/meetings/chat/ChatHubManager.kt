package com.example.start.home.meetings.chat

import com.example.start.shared.data_classes.dtos.ChatInviteDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import io.reactivex.rxjava3.core.Single
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.data_classes.dtos.notifications.NotificationDto

class ChatHubManager(
    private val hubUrl: String,
    private val tokenProvider: () -> String
) {
    private var conn: HubConnection? = null

    fun connect(
        onMessage: (ChatMessageDto) -> Unit,
        onInvite: (ChatInviteDto) -> Unit
    ) {
        conn = HubConnectionBuilder.create(hubUrl)
            .withAccessTokenProvider(Single.defer { Single.just(tokenProvider()) })
            .build()

        conn?.on("ChatMessageReceived", { msg: ChatMessageDto ->
            onMessage(msg)
        }, ChatMessageDto::class.java)

        conn?.on("ChatInviteReceived", { invite: ChatInviteDto ->
            onInvite(invite)
        }, ChatInviteDto::class.java)

        conn?.on("NotificationReceived", { n: NotificationDto ->

            val active = AppRealtime.activeChatId.value
            val sameChat = (n.chatId != null && n.chatId == active)

            val isChatNotif = n.chatId != null
            if (isChatNotif && sameChat) return@on

            AppRealtime.emitNotif(n)

        }, NotificationDto::class.java)

        conn?.start()
    }

    fun joinChat(chatId: String) {
        conn?.send("JoinChat", chatId)
    }

    fun leaveChat(chatId: String) {
        conn?.send("LeaveChat", chatId)
    }

    fun sendMessage(chatId: String, content: String, onSuccess: (ChatMessageDto) -> Unit, onError: (Throwable) -> Unit
    ) {
        conn?.invoke(ChatMessageDto::class.java, "SendMessage", chatId, content)
            ?.subscribe(onSuccess, onError)
            ?: onError(IllegalStateException("Hub not connected"))
    }

    fun disconnect() {
        conn?.stop()
        conn = null
    }
}