package com.example.start.home.meetings.chat

import com.example.start.shared.data_classes.dtos.ChatInviteDto
import com.example.start.shared.data_classes.dtos.ChatMessageDeletedDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.data_classes.dtos.notifications.NotificationDto
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import io.reactivex.rxjava3.core.Single

class ChatHubManager(
    private val hubUrl: String,
    private val tokenProvider: () -> String
) {
    private var conn: HubConnection? = null

    fun connect(
        onMessage: (ChatMessageDto) -> Unit,
        onInvite: (ChatInviteDto) -> Unit,
        onNotification: (NotificationDto) -> Unit,
        onDeleted: (ChatMessageDeletedDto) -> Unit
    )
    {
        conn = HubConnectionBuilder.create(hubUrl)
            .withAccessTokenProvider(Single.defer { Single.just(tokenProvider()) })
            .build()

        // Listen for chat messages
        conn?.on("ChatMessageReceived", { msg: ChatMessageDto ->
            onMessage(msg)
        }, ChatMessageDto::class.java)

        // Listen for chat invites
        conn?.on("ChatInviteReceived", { invite: ChatInviteDto ->
            onInvite(invite)
        }, ChatInviteDto::class.java)

        // Listen for notifications
        conn?.on("NotificationReceived", { notif: NotificationDto ->
            onNotification(notif)
        }, NotificationDto::class.java)

        conn?.on("ChatMessageDeleted", { ev: ChatMessageDeletedDto ->
            onDeleted(ev)
        }, ChatMessageDeletedDto::class.java)
        conn?.start()
    }

    fun joinChat(chatId: String) {
        conn?.send("JoinChat", chatId)
    }

    fun leaveChat(chatId: String) {
        conn?.send("LeaveChat", chatId)
    }

    fun sendMessage(
        chatId: String,
        content: String,
        onSuccess: (ChatMessageDto) -> Unit,
        onError: (Throwable) -> Unit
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