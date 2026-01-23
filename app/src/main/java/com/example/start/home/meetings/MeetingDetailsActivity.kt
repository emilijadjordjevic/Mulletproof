package com.example.start.home.meetings

import MeetingDetailsViewModel
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.meetings.MeetingDetailsDto
import kotlinx.coroutines.launch

class MeetingDetailsActivity : AppCompatActivity() {

    private lateinit var meetingId: String
    private var details: MeetingDetailsDto? = null

    private lateinit var tabInfo: TextView
    private lateinit var tabChat: TextView
    private lateinit var tabEdit: TextView

    private var pendingTab: Int? = null
    private var selectedTab: Int = 0
    private val vm: MeetingDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meeting_details)

        meetingId = intent.getStringExtra("MEETING_ID") ?: run {
            finish(); return
        }

        findViewById<ImageButton>(R.id.btnDelete).setOnClickListener {
            confirmDelete()
        }

        vm.fetchMeetingDetails(meetingId)
        tabInfo = findViewById(R.id.tabInfo)
        tabChat = findViewById(R.id.tabChat)
        tabEdit = findViewById(R.id.tabEdit)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

//        selectTab(0)
        val openTab = intent.getIntExtra("OPEN_TAB", 0)
        selectTab(openTab)

        tabInfo.setOnClickListener { selectTab(0) }
        tabChat.setOnClickListener { selectTab(1) }
        tabEdit.setOnClickListener { selectTab(2) }

        loadDetails()
    }

    private fun confirmDelete() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Brisanje sastanka")
            .setMessage("Da li ste sigurni da želite da obrišete ovaj sastanak? Ovo će obrisati i chat/pozive/notifikacije.")
            .setPositiveButton("Obriši") { _, _ -> deleteMeeting() }
            .setNegativeButton("Otkaži", null)
            .show()
    }

    private fun deleteMeeting() {
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.deleteMeeting(meetingId)
                if (resp.isSuccessful) {
                    Toast.makeText(this@MeetingDetailsActivity, "Sastanak obrisan ✅", Toast.LENGTH_SHORT).show()

                    // signal fragmentu da treba refresh
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this@MeetingDetailsActivity, "Ne može da obriše: ${resp.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MeetingDetailsActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

//    private fun loadDetails() {
//        lifecycleScope.launch {
//            try {
//                val resp = RetrofitInstance.api.getMeetingDetails(meetingId)
//                if (!resp.isSuccessful) {
//                    Toast.makeText(this@MeetingDetailsActivity, "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
//                    return@launch
//                }
//                details = resp.body()
//
//                if (pendingTab == 1 && !details?.chatId.isNullOrBlank()) {
//                    selectTab(1)
//                }
//
//            } catch (e: Exception) {
//                Toast.makeText(this@MeetingDetailsActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

    private fun loadDetails() {
        val sessionManager = com.example.start.shared.storage.SessionManager(this)
        val currentUserId = sessionManager.getUserId()

        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getMeetingDetails(meetingId)
                if (resp.isSuccessful) {
                    details = resp.body()

                    // Provera: Ako korisnik NIJE organizator, sakrij Edit tab
                    if (details?.organizerId != currentUserId) {
                        tabEdit.visibility = android.view.View.GONE
                        // sakrij i dugme za brisanje u toolbar-u
                        findViewById<ImageButton>(R.id.btnDelete).visibility = android.view.View.GONE
                    } else {
                        tabEdit.visibility = android.view.View.VISIBLE
                        findViewById<ImageButton>(R.id.btnDelete).visibility = android.view.View.VISIBLE
                    }

                    if (pendingTab == 1 && !details?.chatId.isNullOrBlank()) {
                        selectTab(1)
                    }

                }

            } catch (e: Exception) {
                Toast.makeText(this@MeetingDetailsActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

//    private fun selectTab(index: Int) {
//        selectedTab = index
//
//        if (index == 1 && details?.chatId.isNullOrBlank()) {
//            pendingTab = 1
//            Toast.makeText(this, "Učitavam chat...", Toast.LENGTH_SHORT).show()
//            return
//        }
//        pendingTab = null
//        val fragment = when (index) {
//            0 -> MeetingInfoFragment.newInstance(meetingId)
//
//            1 -> {
//                val chatId = details?.chatId
//                if (chatId.isNullOrBlank()) {
//                    Toast.makeText(this, "Učitavam chat...", Toast.LENGTH_SHORT).show()
//                    return
//                }
//                MeetingChatFragment.newInstance(chatId)
//            }
//
//            else -> MeetingEditFragment.newInstance(meetingId)
//        }
//
//        supportFragmentManager.beginTransaction()
//            .replace(R.id.fragmentContainer, fragment)
//            .commit()
//
//        updateTabStyles(index)
//    }

    private fun selectTab(index: Int) {

        val sessionManager = com.example.start.shared.storage.SessionManager(this)
        val currentUserId = sessionManager.getUserId()

        // Ako neko pokuša da otvori Edit (index 2), a nije organizator (i podaci su učitani)
        if (index == 2 && details != null && details?.organizerId != currentUserId) {
            Toast.makeText(this, "Samo organizator može da menja sastanak", Toast.LENGTH_SHORT).show()
            return
        }

        selectedTab = index

        if (index == 1 && details?.chatId.isNullOrBlank()) {
            pendingTab = 1
            Toast.makeText(this, "Učitavam chat...", Toast.LENGTH_SHORT).show()
            return
        }
        pendingTab = null
        val fragment = when (index) {
            0 -> MeetingInfoFragment.newInstance(meetingId)

            1 -> {
                val chatId = details?.chatId
                if (chatId.isNullOrBlank()) {
                    Toast.makeText(this, "Učitavam chat...", Toast.LENGTH_SHORT).show()
                    return
                }
                MeetingChatFragment.newInstance(chatId)
            }

            else -> MeetingEditFragment.newInstance(meetingId)
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()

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