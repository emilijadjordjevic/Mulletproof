package com.example.start.home.meetings

import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import com.example.start.shared.data_classes.dtos.meetings.MeetingDetailsDto

class MeetingDetailsActivity : AppCompatActivity() {

    private lateinit var meetingId: String

    private var details: MeetingDetailsDto? = null
    private lateinit var tabInfo: TextView
    private lateinit var tabChat: TextView
    private lateinit var tabEdit: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meeting_details)

        tabInfo = findViewById(R.id.tabInfo)
        tabChat = findViewById(R.id.tabChat)
        tabEdit = findViewById(R.id.tabEdit)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // Početni tab
        selectTab(0)

        tabInfo.setOnClickListener { selectTab(0) }
        tabChat.setOnClickListener { selectTab(1) }
        tabEdit.setOnClickListener { selectTab(2) }
    }

    private fun selectTab(index: Int) {
        val fragment = when (index) {
            0 -> MeetingInfoFragment()
            1 -> MeetingChatFragment()
            else -> MeetingEditFragment()
        }

        // Zamena fragmenta
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()

        // Vizuelno ažuriranje dugmića (selektovan/neselektovan)
        updateTabStyles(index)
    }

    private fun updateTabStyles(selectedIndex: Int) {
        val tabs = listOf(tabInfo, tabChat, tabEdit)
        tabs.forEachIndexed { index, textView ->
            if (index == selectedIndex) {
                textView.setBackgroundResource(R.drawable.bg_tab_selected)
                textView.setTextColor(Color.WHITE)
            } else {
                textView.setBackgroundColor(Color.TRANSPARENT)
                textView.setTextColor(Color.parseColor("#6A1B9A"))
            }
        }
    }
}