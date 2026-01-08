package com.example.start.shared.api

import android.content.Context
import android.util.Log
import com.example.start.home.meetings.chat.ChatHubManager
import com.example.start.shared.data_classes.dtos.ChatInviteDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object AppRealtime {

    private var hub: ChatHubManager? = null

    private val _messages = MutableSharedFlow<ChatMessageDto>(extraBufferCapacity = 64)
    val messages = _messages.asSharedFlow()

    private val _invites = MutableSharedFlow<ChatInviteDto>(extraBufferCapacity = 32)
    val invites = _invites.asSharedFlow()

    fun start(context: Context) {
        if (hub != null) return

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
                    }
                )
                Log.d("AppRealtime", "SignalR connected")
            } catch (e: Exception) {
                Log.e("AppRealtime", "SignalR connect failed", e)
                hub = null
            }
        }
    }

    fun getHub(): ChatHubManager? = hub

    fun stop() {
        hub?.disconnect()
        hub = null
    }
}