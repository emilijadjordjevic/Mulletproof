package com.example.start.shared.api

import android.content.Context
import android.util.Log
import com.example.start.home.meetings.chat.ChatHubManager
import com.example.start.shared.data_classes.dtos.ChatInviteDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.data_classes.dtos.notifications.NotificationDto
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.start.shared.data_classes.dtos.ChatMessageDeletedDto
import com.example.start.shared.data_classes.dtos.ChatReadReceiptDto
import com.example.start.shared.data_classes.dtos.ChatTypingDto
import com.example.start.shared.data_classes.dtos.PresenceChangedDto

object AppRealtime {

    private const val TAG = "AppRealtime"

    private var hub: ChatHubManager? = null

    private val _messages = MutableSharedFlow<ChatMessageDto>(extraBufferCapacity = 64)
    val messages = _messages.asSharedFlow()

    private val _invites = MutableSharedFlow<ChatInviteDto>(extraBufferCapacity = 32)
    val invites = _invites.asSharedFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId = _activeChatId.asStateFlow()

    private val _notifs = MutableSharedFlow<NotificationDto>(extraBufferCapacity = 100)
    val notifs = _notifs.asSharedFlow()

    private val _deletedMessages = MutableSharedFlow<ChatMessageDeletedDto>(extraBufferCapacity = 64)
    val deletedMessages = _deletedMessages.asSharedFlow()

    private val _presence = MutableSharedFlow<PresenceChangedDto>(extraBufferCapacity = 64)
    val presence = _presence.asSharedFlow()

    private val _typing = MutableSharedFlow<ChatTypingDto>(extraBufferCapacity = 64)
    val typing = _typing.asSharedFlow()

    private val _readReceipts = MutableSharedFlow<ChatReadReceiptDto>(extraBufferCapacity = 64)
    val readReceipts = _readReceipts.asSharedFlow()

    private val _editedMessages = MutableSharedFlow<ChatMessageDto>(extraBufferCapacity = 64)
    val editedMessages = _editedMessages.asSharedFlow()

    private fun norm(s: String?) = s?.trim()?.lowercase().orEmpty()

    fun start(context: Context, forceReconnect: Boolean = false) {
        val appCtx = context.applicationContext
        val session = SessionManager(appCtx)
        val token = session.getToken().orEmpty()

        if (token.isBlank()) {
            Log.w(TAG, "SignalR start skipped: token is blank")
            stop()
            return
        }

        if (hub != null) {
            if (!forceReconnect) {
                Log.d(TAG, "SignalR already connected (skip)")
                return
            }
            Log.d(TAG, "SignalR already connected -> force reconnect")
            stop()
        }

        val hubUrl = RetrofitInstance.BASE_URL.trimEnd('/') + "/hubs/chat"
        Log.d(TAG, "Connecting to hub: $hubUrl")

        hub = ChatHubManager(
            hubUrl = hubUrl,
            tokenProvider = { session.getToken().orEmpty() }
        ).also { h ->
            try {
                h.connect(
                    onMessage = { msg ->
                        val active = _activeChatId.value

                        val activeNorm = norm(active)
                        val msgChatNorm = norm(msg.chatId)

                        if (activeNorm.isNotEmpty() && msgChatNorm == activeNorm) {
                            val ok = _messages.tryEmit(msg)
                            if (!ok) Log.w(TAG, "messages buffer full; dropped msgId=${msg.id}")
                        } else {
                            Log.d(TAG, "Ignored message for other chat: ${msg.chatId}")
                        }
                    },
                    onInvite = { invite ->
                        val ok = _invites.tryEmit(invite)
                        if (!ok) Log.w(TAG, "invites buffer full; dropped invite")
                    },
                    onNotification = { notif ->
                        val ok = _notifs.tryEmit(notif)
                        if (!ok) Log.w(TAG, "notifs buffer full; dropped notifId=${notif.id}")
                        Log.d(TAG, "Notification received via SignalR: ${notif.title}")
                    },
                    onDeleted = { ev ->
                        val active = _activeChatId.value
                        val activeNorm = norm(active)
                        val evChatNorm = norm(ev.chatId)

                        if (activeNorm.isNotEmpty() && evChatNorm == activeNorm) {
                            val ok = _deletedMessages.tryEmit(ev)
                            if (!ok) Log.w(TAG, "deletedMessages buffer full; dropped messageId=${ev.messageId}")
                        } else {
                            Log.d(TAG, "Ignored delete for other chat: ${ev.chatId}")
                        }
                    },
                    onPresence = { dto ->
                        _presence.tryEmit(dto)
                    },
                    onTyping = { dto ->
                        if (norm(dto.chatId) == norm(_activeChatId.value)) _typing.tryEmit(dto)
                    },
                    onRead = { dto ->
                        if (norm(dto.chatId) == norm(_activeChatId.value)) _readReceipts.tryEmit(dto)
                    },
                    onEdited = { dto ->
                        if (norm(dto.chatId) == norm(_activeChatId.value)) _editedMessages.tryEmit(dto)
                    }
                )

                Log.d(TAG, "SignalR connected successfully")
            } catch (e: Exception) {
                Log.e(TAG, "SignalR connect failed", e)
                hub = null
            }
        }
    }

    fun emitNotif(n: NotificationDto) {
        val ok = _notifs.tryEmit(n)
        if (!ok) Log.w(TAG, "notifs buffer full; dropped notifId=${n.id}")
    }

    fun setActiveChat(chatId: String?) {
        _activeChatId.value = chatId
        Log.d(TAG, "Active chat set to: $chatId")
    }

    fun getHub(): ChatHubManager? = hub

    fun stop() {
        try {
            hub?.disconnect()
        } catch (e: Exception) {
            Log.w(TAG, "SignalR disconnect error", e)
        } finally {
            hub = null
            _activeChatId.value = null
            Log.d(TAG, "SignalR disconnected")
        }
    }
}