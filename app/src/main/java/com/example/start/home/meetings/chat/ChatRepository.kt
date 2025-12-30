package com.example.start.home.meetings.chat

import com.example.start.shared.api.ApiInterface
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.data_classes.dtos.SendMessageBody

class ChatRepository(private val api: ApiInterface) {
    suspend fun loadMessages(chatId: String): List<ChatMessageDto> = api.getMessages(chatId)
    suspend fun send(chatId: String, content: String): ChatMessageDto =
        api.sendMessage(chatId, SendMessageBody(content))
}
