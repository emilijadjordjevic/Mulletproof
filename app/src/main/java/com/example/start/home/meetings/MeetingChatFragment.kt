package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.meetings.chat.ChatAdapter
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.data_classes.dtos.SendMessageBody
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.launch

class MeetingChatFragment : Fragment(R.layout.fragment_meeting_chat) {

    private lateinit var recycler: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var adapter: ChatAdapter
    private lateinit var session: SessionManager

    private val chatId: String by lazy {
        requireArguments().getString(ARG_CHAT_ID) ?: error("chatId missing")
    }

    private val myUserId: String by lazy {
        session.getUserId().orEmpty()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        recycler = view.findViewById(R.id.chatRecycler)
        etMessage = view.findViewById(R.id.etMessage)
        btnSend = view.findViewById(R.id.btnSend)

        adapter = ChatAdapter(myUserId)
        recycler.layoutManager = LinearLayoutManager(requireContext()).apply { stackFromEnd = true }
        recycler.adapter = adapter

        loadHistory()
        setupSend()
    }

    override fun onStart() {
        super.onStart()

        AppRealtime.getHub()?.joinChat(chatId)
    }

    override fun onStop() {
        super.onStop()
        AppRealtime.getHub()?.leaveChat(chatId)
    }

    private fun loadHistory() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val msgs = RetrofitInstance.api.getMessages(chatId)
                adapter.setMessages(msgs)
                scrollBottom()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ne mogu da učitam poruke.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSend() {
        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            val hub = AppRealtime.getHub()
            if (hub != null) {
                hub.sendMessage(chatId, text)
                etMessage.text.clear()
                return@setOnClickListener
            }


            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val sent = RetrofitInstance.api.sendMessage(chatId, SendMessageBody(text))
                    adapter.addMessage(sent)
                    etMessage.text.clear()
                    scrollBottom()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Slanje nije uspelo.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun scrollBottom() {
        if (adapter.itemCount > 0) recycler.scrollToPosition(adapter.itemCount - 1)
    }

    companion object {
        private const val ARG_CHAT_ID = "chatId"

        fun newInstance(chatId: String): MeetingChatFragment {
            return MeetingChatFragment().apply {
                arguments = Bundle().apply { putString(ARG_CHAT_ID, chatId) }
            }
        }
    }
}
