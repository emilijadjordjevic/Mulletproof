package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.meetings.chat.ChatAdapter
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.SendMessageBody
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.launch

class MeetingChatFragment : Fragment(R.layout.fragment_meeting_chat) {

    private lateinit var recycler: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var adapter: ChatAdapter
    private lateinit var session: SessionManager

    private var chatId: String? = null

    private val myUserId: String
        get() = session.getUserId().orEmpty()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chatId = arguments?.getString(ARG_CHAT_ID)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        val id = chatId
        if (id.isNullOrBlank()) {
            Toast.makeText(requireContext(), "Chat ID missing", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
            return
        }

        val me = session.getUserId().orEmpty()
        if (me.isBlank()) {
            Toast.makeText(requireContext(), "UserId missing in session (relogin?)", Toast.LENGTH_LONG).show()
            return
        }

        recycler = view.findViewById(R.id.chatRecycler)
        etMessage = view.findViewById(R.id.etMessage)
        btnSend = view.findViewById(R.id.btnSend)

        adapter = ChatAdapter(me) { msg ->
            showDeleteDialog(msg)
        }
        recycler.layoutManager = LinearLayoutManager(requireContext()).apply { stackFromEnd = true }
        recycler.adapter = adapter

        loadHistory(id)
        setupSend(id)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppRealtime.messages.collect { msg ->
                    if (msg.chatId == id) {
                        adapter.addMessage(msg)
                        scrollBottom()
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    AppRealtime.messages.collect { msg ->
                        if (msg.chatId == id) {
                            adapter.addMessage(msg)
                            scrollBottom()
                        }
                    }
                }

                launch {
                    AppRealtime.deletedMessages.collect { ev ->
                        if (ev.chatId == id) {
                            adapter.removeMessage(ev.messageId)
                        }
                    }
                }
            }
        }
    }

    private fun showDeleteDialog(msg: com.example.start.shared.data_classes.dtos.ChatMessageDto) {
        val chat = chatId ?: return

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Obriši poruku?")
            .setMessage(msg.content)
            .setPositiveButton("Obriši") { _, _ ->
                deleteMessage(chat, msg.id)

                // Optional: optimistic UI (remove immediately)
                adapter.removeMessage(msg.id)
            }
            .setNegativeButton("Otkaži", null)
            .show()
    }

    override fun onStart() {
        super.onStart()
        val id = chatId ?: return
        AppRealtime.setActiveChat(id)
        AppRealtime.getHub()?.joinChat(id)
    }

    override fun onStop() {
        super.onStop()
        val id = chatId ?: return
        AppRealtime.setActiveChat(null)
        AppRealtime.getHub()?.leaveChat(id)
    }

    private fun loadHistory(id: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val msgs = RetrofitInstance.api.getMessages(id)
                android.util.Log.d("CHAT", "history loaded size=${msgs.size}")
                adapter.setMessages(msgs)
                scrollBottom()
            } catch (e: Exception) {
                android.util.Log.e("CHAT", "history failed", e)
                Toast.makeText(requireContext(), "Ne mogu da učitam poruke.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSend(id: String) {
        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            val hub = AppRealtime.getHub()
            if (hub != null) {
                hub.sendMessage(
                    id,
                    text,
                    onSuccess = { sent ->
                        requireActivity().runOnUiThread {
                            adapter.addMessage(sent)
                            scrollBottom()
                        }
                    },
                    onError = {
                        Toast.makeText(requireContext(), "Slanje nije uspelo.", Toast.LENGTH_SHORT).show()
                    }
                )
                etMessage.text.clear()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val sent = RetrofitInstance.api.sendMessage(id, SendMessageBody(text))
                    adapter.addMessage(sent)
                    etMessage.text.clear()
                    scrollBottom()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Slanje nije uspelo.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun deleteMessage(chatId: String, messageId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.deleteMessage(chatId, messageId)
                if (!resp.isSuccessful) {
                    Toast.makeText(requireContext(), "Delete failed: ${resp.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Delete failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun scrollBottom() {
        if (adapter.itemCount > 0) recycler.scrollToPosition(adapter.itemCount - 1)
    }

    companion object {
        private const val ARG_CHAT_ID = "CHAT_ID"

        fun newInstance(chatId: String) = MeetingChatFragment().apply {
            arguments = Bundle().apply { putString(ARG_CHAT_ID, chatId) }
        }
    }
}