package com.example.start.home.meetings.chat

import android.util.Log
import com.example.start.shared.data_classes.dtos.ChatInviteDto
import com.example.start.shared.data_classes.dtos.ChatMessageDeletedDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.data_classes.dtos.ChatReadReceiptDto
import com.example.start.shared.data_classes.dtos.ChatTypingDto
import com.example.start.shared.data_classes.dtos.PresenceChangedDto
import com.example.start.shared.data_classes.dtos.notifications.NotificationDto
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers
import java.util.concurrent.ConcurrentLinkedQueue

class ChatHubManager(
    private val hubUrl: String,
    private val tokenProvider: () -> String
) {
    private var conn: HubConnection? = null

    private val pending = ConcurrentLinkedQueue<() -> Unit>()

    private fun isConnected(): Boolean =
        conn?.connectionState == HubConnectionState.CONNECTED

    private fun runOrQueue(action: () -> Unit) {
        if (isConnected()) action() else pending.add(action)
    }

    private fun flushPending() {
        while (true) {
            val a = pending.poll() ?: break
            try { a() } catch (_: Throwable) {}
        }
    }

    fun connect(
        onMessage: (ChatMessageDto) -> Unit,
        onInvite: (ChatInviteDto) -> Unit,
        onNotification: (NotificationDto) -> Unit,
        onDeleted: (ChatMessageDeletedDto) -> Unit,
        onPresence: (PresenceChangedDto) -> Unit,
        onTyping: (ChatTypingDto) -> Unit,
        onRead: (ChatReadReceiptDto) -> Unit,
        onEdited: (ChatMessageDto) -> Unit
    ) {
        if (conn != null) return

        conn = HubConnectionBuilder.create(hubUrl)
            .withAccessTokenProvider(Single.defer { Single.just(tokenProvider()) })
            .build()

        conn?.on("ChatMessageReceived", { msg: ChatMessageDto -> onMessage(msg) }, ChatMessageDto::class.java)
        conn?.on("ChatInviteReceived", { invite: ChatInviteDto -> onInvite(invite) }, ChatInviteDto::class.java)
        conn?.on("NotificationReceived", { notif: NotificationDto -> onNotification(notif) }, NotificationDto::class.java)
        conn?.on("ChatMessageDeleted", { ev: ChatMessageDeletedDto -> onDeleted(ev) }, ChatMessageDeletedDto::class.java)
        conn?.on("PresenceChanged", { dto: PresenceChangedDto -> onPresence(dto) }, PresenceChangedDto::class.java)
        conn?.on("ChatTyping", { dto: ChatTypingDto -> onTyping(dto) }, ChatTypingDto::class.java)
        conn?.on("ChatReadReceipt", { dto: ChatReadReceiptDto -> onRead(dto) }, ChatReadReceiptDto::class.java)
        conn?.on("ChatMessageEdited", { dto: ChatMessageDto -> onEdited(dto) }, ChatMessageDto::class.java)

        conn?.start()
            ?.subscribeOn(Schedulers.io())
            ?.subscribe(
                {
                    Log.d("ChatHubManager", "SignalR CONNECTED")
                    flushPending()
                },
                { e ->
                    Log.e("ChatHubManager", "SignalR START failed", e)
                }
            )
    }

    fun joinChat(chatId: String) {
        runOrQueue { conn?.send("JoinChat", chatId) }
    }

    fun leaveChat(chatId: String) {
        runOrQueue { conn?.send("LeaveChat", chatId) }
    }

    fun sendMessage(
        chatId: String,
        content: String,
        onSuccess: (ChatMessageDto) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        runOrQueue {
            conn?.invoke(ChatMessageDto::class.java, "SendMessage", chatId, content)
                ?.subscribeOn(Schedulers.io())
                ?.subscribe(onSuccess, onError)
                ?: onError(IllegalStateException("Hub not connected"))
        }
    }

    fun typing(chatId: String, isTyping: Boolean) {
        runOrQueue { conn?.send("Typing", chatId, isTyping) }
    }

    fun markRead(chatId: String, readAtIso: String) {
        runOrQueue { conn?.send("MarkRead", chatId, readAtIso) }
    }

    fun editMessage(
        chatId: String,
        messageId: String,
        content: String,
        onSuccess: (ChatMessageDto) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        runOrQueue {
            conn?.invoke(ChatMessageDto::class.java, "EditMessage", chatId, messageId, content)
                ?.subscribeOn(Schedulers.io())
                ?.subscribe(onSuccess, onError)
                ?: onError(IllegalStateException("Hub not connected"))
        }
    }

    fun setPresence(
        isOnline: Boolean,
        onDone: (() -> Unit)? = null,
        onError: ((Throwable) -> Unit)? = null
    ) {
        runOrQueue {
            try {
                conn?.send("SetPresence", isOnline)
                onDone?.invoke()
            } catch (t: Throwable) {
                onError?.invoke(t)
            }
        }
    }

    fun disconnect() {
        conn?.stop()
            ?.subscribeOn(Schedulers.io())
            ?.subscribe(
                { Log.d("ChatHubManager", "SignalR STOPPED") },
                { e -> Log.w("ChatHubManager", "SignalR STOP failed", e) }
            )
        conn = null
        pending.clear()
    }
}