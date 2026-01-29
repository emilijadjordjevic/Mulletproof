package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.meetings.chat.ChatAdapter
import com.example.start.home.meetings.chat.ChatMembersAdapter
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.ChatMemberInfoDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.data_classes.dtos.SendMessageBody
import com.example.start.shared.storage.SessionManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.OffsetDateTime
import androidx.core.net.toUri
import kotlinx.coroutines.Job

class MeetingChatFragment : Fragment(R.layout.fragment_meeting_chat) {

    private var isReadOnly: Boolean = false
    private lateinit var recycler: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: com.google.android.material.floatingactionbutton.FloatingActionButton
    private lateinit var adapter: ChatAdapter
    private lateinit var session: SessionManager

    private lateinit var tvChatSubtitle: TextView
    private lateinit var btnChatInfo: View
    private var typingJob: Job? = null
    private var lastTypingSent = false

    private var cachedMembers: List<ChatMemberInfoDto> = emptyList()
    private var membersAdapter: ChatMembersAdapter? = null
    private var chatId: String? = null

    private lateinit var tvTyping: TextView
    private val typingUsers = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chatId = arguments?.getString(ARG_CHAT_ID)
        isReadOnly = arguments?.getBoolean(ARG_IS_READ_ONLY, false) ?: false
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
        tvTyping = view.findViewById(R.id.tvTyping)
        tvChatSubtitle = view.findViewById(R.id.tvChatSubtitle)
        btnChatInfo = view.findViewById(R.id.btnChatInfo)

        recycler.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
            if (bottom < oldBottom) { // Ako je novi dno manje od starog, znači da je tastatura iskočila
                recycler.postDelayed({
                    if (adapter.itemCount > 0) {
                        recycler.smoothScrollToPosition(adapter.itemCount - 1)
                    }
                }, 100)
            }
        }

        btnChatInfo.setOnClickListener {
            val id = chatId ?: return@setOnClickListener
            val meId = session.getUserId().orEmpty()
            loadChatInfo(id, meId)
            openMembersSheet()
        }

        adapter = ChatAdapter(
            myUserId = me,
            avatarUrlProvider = { uid ->
                absoluteUrl(cachedMembers.firstOrNull { it.userId.equals(uid, true) }?.profileImageUrl)
            },
            onUserClick = { uid -> openUserProfile(uid) },
            onMyMessageLongPress = { msg -> showDeleteDialog(msg) }
        )

        recycler.layoutManager = LinearLayoutManager(requireContext()).apply { stackFromEnd = true }
        recycler.adapter = adapter

        loadChatInfo(id, me)
        loadHistory(id)
//        setupSend(id)
//        setupTyping(id)

        if (isReadOnly) {
            etMessage.visibility = View.GONE
            btnSend.visibility = View.GONE


            tvTyping.visibility = View.VISIBLE
            tvTyping.text = "Sastanak je završen. Chat je u režimu čitanja."
        } else {
            setupSend(id)
            setupTyping(id)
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
                        if (ev.chatId == id) adapter.removeMessage(ev.messageId)
                    }
                }

                launch {
                    AppRealtime.presence.collect { ev ->
                        if (!ev.chatId.equals(id, ignoreCase = true)) return@collect

                        val updated = cachedMembers.map { m ->
                            if (m.userId.equals(ev.userId, true)) {
                                m.copy(
                                    presenceStatus = if (ev.isOnline) 1 else 0,
                                    presenceUpdatedAt = ev.presenceUpdatedAt ?: m.presenceUpdatedAt,
                                    lastSeenAt = ev.lastSeenAt ?: m.lastSeenAt
                                )
                            } else m
                        }

                        cachedMembers = updated
                        tvChatSubtitle.text = buildPresenceSubtitle(updated)
                        membersAdapter?.submitList(updated)
                    }
                }

                launch {
                    AppRealtime.editedMessages.collect { msg ->
                        if (msg.chatId == id) adapter.updateMessage(msg)
                    }
                }

                launch {
                    AppRealtime.readReceipts.collect { rr ->
                        if (rr.chatId != id) return@collect
                        cachedMembers = cachedMembers.map { m ->
                            if (m.userId.equals(rr.userId, true)) m.copy(lastReadAt = rr.readAt) else m
                        }
                        membersAdapter?.submitList(cachedMembers)
                    }
                }

                launch {
                    AppRealtime.typing.collect { t ->
                        if (t.chatId != id) return@collect
                        showTyping(t.userId, t.isTyping)
                    }
                }

                launch {
                    AppRealtime.presence.collect { ev ->
                        if (!ev.chatId.equals(id, ignoreCase = true)) return@collect

                        val updated = cachedMembers.map { m ->
                            if (m.userId.equals(ev.userId, true)) {
                                m.copy(
                                    presenceStatus = if (ev.isOnline) 1 else 0,
                                    presenceUpdatedAt = ev.presenceUpdatedAt ?: m.presenceUpdatedAt,
                                    lastSeenAt = ev.lastSeenAt ?: m.lastSeenAt
                                )
                            } else m
                        }

                        cachedMembers = updated
                        tvChatSubtitle.text = buildPresenceSubtitle(updated)
                        membersAdapter?.submitList(updated)
                    }
                }
            }
        }
    }

    private fun setupTyping(id: String) {
        etMessage.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val hub = AppRealtime.getHub() ?: return
                val hasText = !s.isNullOrBlank()

                if (hasText && !lastTypingSent) {
                    lastTypingSent = true
                    hub.typing(id, true)
                }

                typingJob?.cancel()
                typingJob = viewLifecycleOwner.lifecycleScope.launch {
                    kotlinx.coroutines.delay(900)
                    if (lastTypingSent) {
                        lastTypingSent = false
                        hub.typing(id, false)
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun showTyping(userId: String, isTyping: Boolean) {
        if (userId.equals(session.getUserId(), true)) return // ignore yourself

        if (isTyping) typingUsers.add(userId) else typingUsers.remove(userId)

        if (typingUsers.isEmpty()) {
            tvTyping.visibility = View.GONE
        } else {
            tvTyping.text = "Neko kuca..."
            tvTyping.visibility = View.VISIBLE
        }
    }

    private fun openUserProfile(userId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getUserByIdProfile(userId)
                if (!resp.isSuccessful) return@launch
                val user = resp.body() ?: return@launch

                val intent = android.content.Intent(
                    requireContext(),
                    com.example.start.home.homepage.HomeProfileActivity::class.java
                )
                intent.putExtra(com.example.start.home.homepage.HomeProfileActivity.EXTRA_USER, user)
                startActivity(intent)

            } catch (_: Exception) {
                Toast.makeText(requireContext(), getString(R.string.nemoguotvoritiprof), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openMembersSheet() {
        val dialog = BottomSheetDialog(requireContext())
        val v = layoutInflater.inflate(R.layout.bottomsheet_chat_members, null, false)

        val rv = v.findViewById<RecyclerView>(R.id.rvMembers)
        rv.layoutManager = LinearLayoutManager(requireContext())

        membersAdapter = ChatMembersAdapter { }
        rv.adapter = membersAdapter
        membersAdapter?.submitList(cachedMembers)

        dialog.setContentView(v)
        dialog.show()
    }

//    private fun openMap(m: ChatMemberInfoDto) {
//        if (!(m.isLocationVisible && m.latitude != null && m.longitude != null)) {
//            Toast.makeText(requireContext(), "Lokacija nije dostupna.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val uri = "geo:${m.latitude},${m.longitude}?q=${m.latitude},${m.longitude}(${
//            android.net.Uri.encode(m.fullName)
//        })".toUri()
//        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
//        try {
//            startActivity(intent)
//        } catch (_: Exception) {
//            Toast.makeText(requireContext(), "Ne mogu otvoriti mapu", Toast.LENGTH_SHORT).show()
//        }
//    }

    private fun loadChatInfo(chatId: String, meId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getChatMembers(chatId)
                if (!resp.isSuccessful) return@launch

                val list = resp.body().orEmpty()
                cachedMembers = list
                tvChatSubtitle.text = buildPresenceSubtitle(list)
                membersAdapter?.submitList(cachedMembers)
            } catch (_: Exception) {
            }
        }
    }

    private fun buildPresenceSubtitle(list: List<ChatMemberInfoDto>): String {
        val onlineCount = list.count { it.presenceStatus == 1 }
        val total = list.size

        // getString može da primi argument koji menja %1$d u XML-u
        val onlineText = getString(R.string.online_count, onlineCount)
        val totalText = getString(R.string.ucesnika_count, total)

        return "$onlineText • $totalText"
    }

    private fun buildSubtitle(list: List<ChatMemberInfoDto>, meId: String): String {
        val others = list.filter { !it.userId.equals(meId, ignoreCase = true) }
        val names = others.take(2).joinToString(", ") { it.fullName }
        val more = (others.size - 2).coerceAtLeast(0)

        // Sređujemo prvi deo (Imena)
        val namePart = when {
            others.isEmpty() -> getString(R.string.ti)
            more > 0 -> "$names ${getString(R.string.plus_vise, more)}"
            else -> names
        }

        val last = others
            .mapNotNull { it.statusUpdatedAt ?: it.locationUpdatedAt }
            .mapNotNull { runCatching { OffsetDateTime.parse(it) }.getOrNull() }
            .maxOrNull()

        // Sređujemo drugi deo (Vreme)
        val lastPart = last?.let {
            " • ${getString(R.string.aktivan_pre)} ${relativeTime(it)}"
        } ?: ""

        // Spajamo sve koristeći string resurs za "Učesnici"
        return "${getString(R.string.ucesnici)}: $namePart$lastPart"
    }

    private fun relativeTime(t: OffsetDateTime): String {
        val d = Duration.between(t, OffsetDateTime.now())
        val mins = d.toMinutes()
        return when {
            mins < 1 -> getString(R.string.sad)
            mins < 60 -> "${mins}m"
            mins < 60 * 24 -> "${mins / 60}h"
            else -> "${mins / (60 * 24)}d"
        }
    }

    private fun showDeleteDialog(msg: ChatMessageDto) {
        val chat = chatId ?: return

        android.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.obrporuku))
            .setMessage(msg.content)
            .setPositiveButton(getString(R.string.obrisi)) { _, _ ->
                deleteMessage(chat, msg.id)
                adapter.removeMessage(msg.id)
            }
            .setNegativeButton(getString(R.string.otkazi), null)
            .show()
    }

    override fun onStart() {
        super.onStart()
        val id = chatId ?: return
        AppRealtime.setActiveChat(id)
        AppRealtime.getHub()?.joinChat(id)
        AppRealtime.getHub()?.markRead(id, OffsetDateTime.now().toString())
    }

    override fun onStop() {
        super.onStop()
        val id = chatId ?: return
        typingJob?.cancel()
        if (lastTypingSent) {
            lastTypingSent = false
            AppRealtime.getHub()?.typing(id, false)
        }
        AppRealtime.setActiveChat(null)
        AppRealtime.getHub()?.leaveChat(id)
    }

    private fun loadHistory(id: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val msgs = RetrofitInstance.api.getMessages(id)
                adapter.setMessages(msgs)
                scrollBottom()
                AppRealtime.getHub()?.markRead(id, OffsetDateTime.now().toString()) // ✅ added
            } catch (_: Exception) {
                Toast.makeText(requireContext(), getString(R.string.neucitavam), Toast.LENGTH_SHORT).show()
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
                        Toast.makeText(requireContext(),getString(R.string.slanjeneuspesno) , Toast.LENGTH_SHORT).show()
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
                } catch (_: Exception) {
                    Toast.makeText(requireContext(), getString(R.string.slanjeneuspesno), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun deleteMessage(chatId: String, messageId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                RetrofitInstance.api.deleteMessage(chatId, messageId)
            } catch (_: Exception) {
                Toast.makeText(requireContext(), getString(R.string.brisanjeneuspesno), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun absoluteUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http://") || path.startsWith("https://")) return path

        val base = RetrofitInstance.BASE_URL.trimEnd('/')
        val p = if (path.startsWith("/")) path else "/$path"
        return base + p
    }

    private fun scrollBottom() {
        if (adapter.itemCount > 0) recycler.scrollToPosition(adapter.itemCount - 1)
    }

    companion object {
        private const val ARG_CHAT_ID = "CHAT_ID"
        private const val ARG_IS_READ_ONLY = "IS_READ_ONLY"
        fun newInstance(chatId: String, isReadOnly: Boolean = false) = MeetingChatFragment().apply {
            arguments = Bundle().apply {
                //a
                putString(ARG_CHAT_ID, chatId)
                putBoolean(ARG_IS_READ_ONLY, isReadOnly)
            }
        }
    }
}