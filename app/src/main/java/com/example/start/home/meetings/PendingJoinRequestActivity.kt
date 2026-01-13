package com.example.start.home.meetings

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.joinRequests.PendingJoinRequestDto
import kotlinx.coroutines.launch

class PendingJoinRequestsActivity : AppCompatActivity() {

    private lateinit var meetingId: String
    private val items = mutableListOf<PendingJoinRequestDto>()
    private lateinit var adapter: PendingJoinRequestsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending_join_requests)

        meetingId = intent.getStringExtra("MEETING_ID") ?: run {
            finish(); return
        }

        val rv = findViewById<RecyclerView>(R.id.rv)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = PendingJoinRequestsAdapter(
            items,
            onApprove = { approve(it) },
            onDecline = { decline(it) }
        )
        rv.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getPendingJoinRequests(meetingId)
                if (resp.isSuccessful) {
                    adapter.setAll(resp.body().orEmpty())
                } else {
                    Toast.makeText(this@PendingJoinRequestsActivity, "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
                    adapter.setAll(emptyList())
                }
            } catch (e: Exception) {
                Log.e("PendingJoinRequests", "Load error: ${e.message}", e)
                Toast.makeText(this@PendingJoinRequestsActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
                adapter.setAll(emptyList())
            }
        }
    }

    private fun approve(item: PendingJoinRequestDto) {
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.approveJoinRequest(item.requestId)
//                if (resp.isSuccessful) {
//                    Toast.makeText(this@PendingJoinRequestsActivity, "Odobreno ✅", Toast.LENGTH_SHORT).show()
//                    load()
//                } else {
//                    Toast.makeText(this@PendingJoinRequestsActivity, "Ne može: ${resp.code()}", Toast.LENGTH_SHORT).show()
//                }
                load()
            } catch (e: Exception) {
                Log.e("PendingJoinRequests", "Approve error: ${e.message}", e)
                Toast.makeText(this@PendingJoinRequestsActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun decline(item: PendingJoinRequestDto) {
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.declineJoinRequest(item.requestId)
//                if (resp.isSuccessful) {
//                    Toast.makeText(this@PendingJoinRequestsActivity, "Odbijeno", Toast.LENGTH_SHORT).show()
//                    load()
//                } else {
//                    Toast.makeText(this@PendingJoinRequestsActivity, "Ne može: ${resp.code()}", Toast.LENGTH_SHORT).show()
//                }
                load()
            } catch (e: Exception) {
                Log.e("PendingJoinRequests", "Decline error: ${e.message}", e)
                Toast.makeText(this@PendingJoinRequestsActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
