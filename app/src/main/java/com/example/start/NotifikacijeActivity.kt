package com.example.start

import android.content.Intent
import android.os.Bundle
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
import android.view.View
import android.widget.ImageView

class NotifikacijeActivity : AppCompatActivity() {

    private lateinit var adapter: NotifikacijeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifikacije)

        val header = findViewById<View>(R.id.headerBlock)
        val btnBack = header.findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val rv = findViewById<RecyclerView>(R.id.rvNotifikacije)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = NotifikacijeAdapter(
            onOpen = { n -> handleOpen(n) },
            onAccept = { n -> handleAccept(n) },
            onDecline = { n -> handleDecline(n) }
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
                val ui = list.map { NotifMapper.fromDto(it) }
                adapter.setAll(ui)

            } catch (e: Exception) {
                Toast.makeText(this@NotifikacijeActivity, "Ne mogu da učitam notifikacije: ${e.message}", Toast.LENGTH_LONG).show()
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

    private fun handleOpen(n: Notifikacija) {
        // mark as read (best effort)
        lifecycleScope.launch {
            try {
                RetrofitInstance.api.markNotificationRead(n.id)
            } catch (_: Exception) {}
            adapter.markRead(n.id)
        }

        // open destination
        when {
            n.meetingId != null -> {
                val i = Intent(this, MeetingDetailsActivity::class.java)
                i.putExtra("MEETING_ID", n.meetingId)

                // if it's a chat notification -> open chat tab inside details
                if (n.chatId != null) {
                    i.putExtra("OPEN_TAB", 1) // Chat tab
                }
                startActivity(i)
            }

            else -> {
                // fallback
                Toast.makeText(this, "Nema destinacije za ovu notifikaciju.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleAccept(n: Notifikacija) {
        val inviteId = n.meetingInviteId ?: return
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.acceptMeetingInvite(inviteId)
                if (!resp.isSuccessful) {
                    Toast.makeText(this@NotifikacijeActivity, "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // mark notif read too
                try { RetrofitInstance.api.markNotificationRead(n.id) } catch (_: Exception) {}
                adapter.markRead(n.id)

                Toast.makeText(this@NotifikacijeActivity, "Prihvaćeno ✅", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@NotifikacijeActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleDecline(n: Notifikacija) {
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

                Toast.makeText(this@NotifikacijeActivity, "Odbijeno ❌", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@NotifikacijeActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }
}