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
    private lateinit var btnTopAction: ImageButton

    private var pendingTab: Int? = null
    private var selectedTab: Int = 0
    private val vm: MeetingDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meeting_details)

        meetingId = intent.getStringExtra("MEETING_ID") ?: run {
            finish(); return
        }

//        findViewById<ImageButton>(R.id.btnDelete).setOnClickListener {
//            confirmDelete()
//        }
        btnTopAction = findViewById(R.id.btnTopAction)

        vm.fetchMeetingDetails(meetingId)
        tabInfo = findViewById(R.id.tabInfo)
        tabChat = findViewById(R.id.tabChat)
        tabEdit = findViewById(R.id.tabEdit)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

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


    private fun loadDetails() {
        val sessionManager = com.example.start.shared.storage.SessionManager(this)
        val currentUserId = sessionManager.getUserId()

        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getMeetingDetails(meetingId)
                if (resp.isSuccessful) {
                    details = resp.body()

                    // --- PROVERA DA LI JE SASTANAK GOTOV ---
                    val isPast = try {
                        val odt = java.time.OffsetDateTime.parse(details?.startsAt)
                        odt.isBefore(java.time.OffsetDateTime.now())
                    } catch (e: Exception) { false }

                    if (isPast) {
                        setupPastMeetingUI()
                    } else {
                        setupActiveMeetingUI(currentUserId)
                    }

//                    btnTopAction.visibility = android.view.View.VISIBLE
//
//                    if (details?.organizerId == currentUserId) {
//                        // ORGANIZATOR - Delete opcija
//                        tabEdit.visibility = android.view.View.VISIBLE
//                        btnTopAction.setImageResource(R.drawable.ic_delete)
//                        btnTopAction.setBackgroundResource(R.drawable.bg_meeting_delete)
//                        btnTopAction.setOnClickListener { confirmDelete() }
//                    } else {
//                        // UČESNIK - Leave opcija
//                        tabEdit.visibility = android.view.View.GONE
//                        btnTopAction.setImageResource(R.drawable.ic_logout) // Dodaj ikonu za izlaz/logout
//                        btnTopAction.setBackgroundResource(R.drawable.bg_meeting_delete)
//                        btnTopAction.imageTintList = android.content.res.ColorStateList.valueOf(Color.RED)
//                        btnTopAction.setOnClickListener { confirmLeave() }
//                    }

                    if (pendingTab == 1 && !details?.chatId.isNullOrBlank()) {
                        selectTab(1)
                    }

                }

            } catch (e: Exception) {
                Toast.makeText(this@MeetingDetailsActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }



    private fun selectTab(index: Int) {

        val sessionManager = com.example.start.shared.storage.SessionManager(this)
        val currentUserId = sessionManager.getUserId()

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

                val isPast = try {
                    val odt = java.time.OffsetDateTime.parse(details?.startsAt)
                    odt.isBefore(java.time.OffsetDateTime.now())
                } catch (e: Exception) { false }

                MeetingChatFragment.newInstance(chatId, isReadOnly = isPast)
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

    private fun confirmLeave() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Napuštanje sastanka")
            .setMessage("Da li ste sigurni da želite da napustite ovaj sastanak?")
            .setPositiveButton("Napusti") { _, _ -> leaveMeeting() }
            .setNegativeButton("Otkaži", null)
            .show()
    }

    private fun leaveMeeting() {
        lifecycleScope.launch {
            try {
                // Pretpostavljam da imaš ovaj endpoint u API-ju
                val resp = RetrofitInstance.api.leaveMeeting(meetingId)
                if (resp.isSuccessful) {
                    Toast.makeText(this@MeetingDetailsActivity, "Napustili ste sastanak", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this@MeetingDetailsActivity, "Greška pri napuštanju", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MeetingDetailsActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Funkcija za aktivni sastanak
    private fun setupActiveMeetingUI(currentUserId: String?) {
        btnTopAction.visibility = android.view.View.VISIBLE
        if (details?.organizerId == currentUserId) {
            tabEdit.visibility = android.view.View.VISIBLE
            btnTopAction.setImageResource(R.drawable.ic_delete)
            btnTopAction.setOnClickListener { confirmDelete() }
        } else {
            tabEdit.visibility = android.view.View.GONE
            btnTopAction.setImageResource(R.drawable.ic_logout)
            btnTopAction.imageTintList = android.content.res.ColorStateList.valueOf(Color.RED)
            btnTopAction.setOnClickListener { confirmLeave() }
        }
    }

    // Funkcija za završen sastanak
    private fun setupPastMeetingUI() {
        tabEdit.visibility = android.view.View.GONE
        btnTopAction.visibility = android.view.View.GONE // Obično ne brišemo/napuštamo arhivu

        val paramsInfo = tabInfo.layoutParams as android.widget.LinearLayout.LayoutParams
        paramsInfo.weight = 1.5f
        tabInfo.layoutParams = paramsInfo

        val paramsChat = tabChat.layoutParams as android.widget.LinearLayout.LayoutParams
        paramsChat.weight = 1.5f
        tabChat.layoutParams = paramsChat
    }

}