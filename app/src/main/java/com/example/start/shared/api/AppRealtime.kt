package com.example.start.shared.api

import android.content.Context
import android.util.Log
import com.example.start.home.meetings.chat.ChatHubManager
import com.example.start.shared.data_classes.dtos.ChatInviteDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.data_classes.dtos.notifications.NotificationDto
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object AppRealtime {

    private var hub: ChatHubManager? = null

    private val _messages = MutableSharedFlow<ChatMessageDto>(extraBufferCapacity = 64)
    val messages = _messages.asSharedFlow()

    private val _invites = MutableSharedFlow<ChatInviteDto>(extraBufferCapacity = 32)
    val invites = _invites.asSharedFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId = _activeChatId.asStateFlow()

    private val _notifs = MutableSharedFlow<NotificationDto>(extraBufferCapacity = 100)
    val notifs = _notifs.asSharedFlow()

    fun start(context: Context) {
        if (hub != null) {
            Log.d("AppRealtime", "SignalR already connected")
            return
        }

        val appCtx = context.applicationContext
        val session = SessionManager(appCtx)

        val hubUrl = RetrofitInstance.BASE_URL.trimEnd('/') + "/hubs/chat"

        hub = ChatHubManager(
            hubUrl = hubUrl,
            tokenProvider = { session.getToken().orEmpty() }
        ).also { h ->
            try {
                h.connect(
                    onMessage = { msg ->
                        _messages.tryEmit(msg)
                    },
                    onInvite = { invite ->
                        _invites.tryEmit(invite)
                    },
                    onNotification = { notif ->  // ADD THIS
                        _notifs.tryEmit(notif)
                        Log.d("AppRealtime", "Notification received via SignalR: ${notif.title}")
                    }
                )
                Log.d("AppRealtime", "SignalR connected successfully")
            } catch (e: Exception) {
                Log.e("AppRealtime", "SignalR connect failed", e)
                hub = null
            }
        }
    }

    fun setActiveChat(chatId: String?) {
        _activeChatId.value = chatId
    }

    fun emitNotif(n: NotificationDto) {
        _notifs.tryEmit(n)
        Log.d("AppRealtime", "Notification emitted: ${n.title}")
    }

    fun getHub(): ChatHubManager? = hub

    fun stop() {
        hub?.disconnect()
        hub = null
        Log.d("AppRealtime", "SignalR disconnected")
    }
}