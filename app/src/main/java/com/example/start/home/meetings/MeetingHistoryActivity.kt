package com.example.start.home.meetings

import MeetingHistoryAdapter
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.meetings.MeetingListItemDto
import kotlinx.coroutines.launch

class MeetingHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meeting_history)

        // btnBack is an ImageView in header_istorija_sastanaka.xml
        val header = findViewById<View>(R.id.headerBlock)
        val btnBack = header.findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        loadPastMeetings()
    }

    private fun loadPastMeetings() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getMyPastMeetings()
                if (response.isSuccessful) {
                    setupRecyclerView(response.body().orEmpty())
                } else {
                    Toast.makeText(
                        this@MeetingHistoryActivity,
                        "Greška: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    setupRecyclerView(emptyList())
                }
            } catch (e: Exception) {
                Toast.makeText(this@MeetingHistoryActivity, "Greška na mreži", Toast.LENGTH_SHORT).show()
                setupRecyclerView(emptyList())
            }
        }
    }

    private fun setupRecyclerView(meetings: List<MeetingListItemDto>) {
        val recyclerView = findViewById<RecyclerView>(R.id.rvMeetings)
        val emptyState = findViewById<View>(R.id.contentLayout)

        if (meetings.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
            return
        }

        recyclerView.visibility = View.VISIBLE
        emptyState.visibility = View.GONE

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = MeetingHistoryAdapter(meetings) { meeting ->
            startActivity(
                Intent(this, MeetingDetailsActivity::class.java).apply {
                    putExtra("MEETING_ID", meeting.id)
                }
            )
        }
    }
}