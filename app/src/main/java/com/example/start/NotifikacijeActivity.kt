package com.example.start

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.home.meetings.MeetingDetailsActivity
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import kotlinx.coroutines.launch
import com.example.start.shared.utils.LocaleManager

class NotifikacijeActivity : AppCompatActivity() {

    private lateinit var adapter: NotifikacijeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifikacije)

        val header = findViewById<View>(R.id.headerBlock)
        val btnBack = header.findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val rv = findViewById<RecyclerView>(R.id.rvNotifikacije)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = NotifikacijeAdapter(
            onOpen = { n -> handleOpen(n) },

            onInviteAccept = { n -> handleInviteAccept(n) },
            onInviteDecline = { n -> handleInviteDecline(n) },

            onJoinReqApprove = { n -> handleJoinReqApprove(n) },
            onJoinReqDecline = { n -> handleJoinReqDecline(n) },
        )
        rv.adapter = adapter

        loadInitial()
        listenRealtime()
    }

    private fun loadInitial() {
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getMyNotifications(page = 1, batchSize = 50)
                if (!resp.isSuccessful) {
                    Toast.makeText(
                        this@NotifikacijeActivity,
                        "Greška: ${resp.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                val list = resp.body().orEmpty()
                android.util.Log.d("NOTIF_FETCH", "count=${list.size}")
                list.forEach {
                    android.util.Log.d(
                        "NOTIF_FETCH",
                        "dto id=${it.id} type=${it.type} isRead=${it.isRead} meetingId=${it.meetingId} inviteId=${it.meetingInviteId} joinReqId=${it.meetingJoinRequestId}"
                    )
                }
                val ui = list.map { NotifMapper.fromDto(it) }
                adapter.setAll(ui)
            } catch (e: Exception) {
                Toast.makeText(
                    this@NotifikacijeActivity,
                    "Ne mogu da učitam notifikacije: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun listenRealtime() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppRealtime.notifs.collect { dto ->
                    val ui = NotifMapper.fromDto(dto)
                    adapter.prepend(ui)
                }
            }
        }
    }

//    private fun handleOpen(n: Notifikacija) {
//        lifecycleScope.launch {
//            try {
//                RetrofitInstance.api.markNotificationRead(n.id)
//            } catch (_: Exception) {
//            }
//            adapter.markRead(n.id)
//        }
//
//        when {
//            n.meetingId != null -> {
//                val i = Intent(this, MeetingDetailsActivity::class.java)
//                i.putExtra("MEETING_ID", n.meetingId)
//
//                if (n.rawType == "ChatMessage" && n.chatId != null) {
//                    i.putExtra("OPEN_TAB", 1)
//                }
//
//                startActivity(i)
//            }
//
//            else -> {
//                Toast.makeText(this, "Nema destinacije za ovu notifikaciju.", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

    private fun handleOpen(n: Notifikacija) {
        lifecycleScope.launch {
            try { RetrofitInstance.api.markNotificationRead(n.id) } catch (_: Exception) {}
            adapter.markRead(n.id)
        }

        if (n.rawType == "MeetingJoinRequestDeclined" || n.rawType == "MeetingInviteDeclined") {
            Toast.makeText(this, "Nemaš pristup ovom sastanku (odbijeno).", Toast.LENGTH_SHORT).show()
            return
        }

        if (n.action == NotifAction.NONE && n.rawType == "MeetingJoinRequest") {
        }

        if (n.meetingId != null) {
            val i = Intent(this, MeetingDetailsActivity::class.java).apply {
                putExtra("MEETING_ID", n.meetingId)
                if (n.rawType == "ChatMessage" && n.chatId != null) putExtra("OPEN_TAB", 1)
            }
            startActivity(i)
        } else {
            Toast.makeText(this, "Nema destinacije za ovu notifikaciju.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleInviteAccept(n: Notifikacija) {
        val inviteId = n.meetingInviteId ?: return
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.acceptMeetingInvite(inviteId)
                if (!resp.isSuccessful) {
                    Toast.makeText(this@NotifikacijeActivity, "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                try { RetrofitInstance.api.markNotificationRead(n.id) } catch (_: Exception) {}
                adapter.markRead(n.id)

                adapter.removeById(n.id)

                Toast.makeText(this@NotifikacijeActivity, "Prihvaćeno ✅", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@NotifikacijeActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleInviteDecline(n: Notifikacija) {
        val inviteId = n.meetingInviteId ?: return
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.declineMeetingInvite(inviteId)
                if (!resp.isSuccessful) {
                    Toast.makeText(this@NotifikacijeActivity, "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                try { RetrofitInstance.api.markNotificationRead(n.id) } catch (_: Exception) {}
                adapter.markRead(n.id)

                adapter.removeById(n.id)

                Toast.makeText(this@NotifikacijeActivity, "Odbijeno ❌", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@NotifikacijeActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun handleJoinReqApprove(n: Notifikacija) {
        val reqId = n.meetingJoinRequestId ?: return
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.approveJoinRequest(reqId)
                if (!resp.isSuccessful) {
                    Toast.makeText(this@NotifikacijeActivity, "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                try { RetrofitInstance.api.markNotificationRead(n.id) } catch (_: Exception) {}
                adapter.markRead(n.id)
                adapter.removeById(n.id)

                Toast.makeText(this@NotifikacijeActivity, "Odobreno ✅", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@NotifikacijeActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleJoinReqDecline(n: Notifikacija) {
        val reqId = n.meetingJoinRequestId ?: return
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.declineJoinRequest(reqId)
                if (!resp.isSuccessful) {
                    Toast.makeText(this@NotifikacijeActivity, "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                try { RetrofitInstance.api.markNotificationRead(n.id) } catch (_: Exception) {}
                adapter.markRead(n.id)
                adapter.removeById(n.id)

                Toast.makeText(this@NotifikacijeActivity, "Odbijeno ❌", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@NotifikacijeActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }
}