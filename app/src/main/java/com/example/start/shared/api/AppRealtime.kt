package com.example.start.shared.api

import android.content.Context
import com.example.start.home.meetings.chat.ChatHubManager
import com.example.start.shared.data_classes.dtos.ChatInviteDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.storage.SessionManager

object AppRealtime {

    private var hub: ChatHubManager? = null

    fun start(context: Context, onInvite: (ChatInviteDto) -> Unit) {
        if (hub != null) return

        val token = SessionManager(context).getToken() ?: return
        val hubUrl = RetrofitInstance.BASE_URL.trimEnd('/') + "/hubs/chat"

        hub = ChatHubManager(hubUrl) { token }.also { h ->
            h.connect(
                onMessage = { _: ChatMessageDto -> },
                onInvite = { invite -> onInvite(invite) }
            )
        }
    }

    fun getHub(): ChatHubManager? = hub

    fun stop() {
        hub?.disconnect()
        hub = null
    }
}