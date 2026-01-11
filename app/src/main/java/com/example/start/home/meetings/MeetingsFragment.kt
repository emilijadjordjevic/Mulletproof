package com.example.start.home.meetings

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import kotlinx.coroutines.launch
import com.example.start.KreirajSastanakActivity
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.data_classes.dtos.meetings.MeetingListItemDto

class MeetingsFragment : Fragment(R.layout.fragment_meetings) {

    private val meetingsList = mutableListOf<MeetingListItemDto>()
    private lateinit var adapter: MeetingsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        AppRealtime.start(requireContext()) { invite ->
//            Toast.makeText(requireContext(), "Stigao je poziv za chat!", Toast.LENGTH_LONG).show()
//            // TODO: refresh UI / show dialog
//        }
        val recycler = view.findViewById<RecyclerView>(R.id.meetingsRecycler)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        // Dummy sastanci
//        recycler.adapter = MeetingsAdapter(getDummyData()) { meeting ->
        adapter = MeetingsAdapter(meetingsList) { meeting ->
//            val intent = Intent(requireContext(), MeetingDetailsActivity::class.java).apply {
//                putExtra("MEETING_ID", meeting.id)
//                putExtra("MEETING_TITLE", meeting.title)
//                putExtra("MEETING_TIME", meeting.startsAt)
//                putExtra("MEETING_LOCATION", meeting.location)
//            }
            val intent = Intent(requireContext(), MeetingDetailsActivity::class.java).apply {
                putExtra("MEETING_ID", meeting.id)
            }
            startActivity(intent)
        }
        recycler.adapter = adapter

//        loadMeetings()

        val headerLayout = view.findViewById<View>(R.id.headerLayout)
        val meetingHistory = headerLayout.findViewById<FrameLayout>(R.id.meetingHistory)

        meetingHistory.setOnClickListener {
            val intent = Intent(requireContext(), MeetingHistoryActivity::class.java)
            startActivity(intent)
        }
        val addMeetingFab = view.findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.addMeetingFab)


        addMeetingFab.setOnClickListener {
            val intent = Intent(requireContext(), KreirajSastanakActivity::class.java)
            startActivity(intent)
        }


        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Napuštanje aplikacije")
                    .setMessage("Da li ste sigurni da želite da izađete? ")
                    .setPositiveButton("Da") { _, _ ->
                        requireActivity().finish()
                    }
                    .setNegativeButton("Ne", null)
                    .show()
            }
        })
    }

//    private fun getDummyData(): List<Meeting> {
//        return listOf(
//            Meeting("Projektni sastanak - PMF", "26.11.2025 • 14:00", "Svečana sala, PMF Kragujevac"),
//            Meeting("Predavanje: AI u medicini", "28.11.2025 • 18:00", "Amfiteatar A1"),
//            Meeting("Konsultacije – Statistika", "25.11.2025 • 10:00", "Kabinet A-II-28"),
//            Meeting("Sastanak sa mentorom", "27.11.2025 • 16:00", "Restoran Crown")
//        )
//    }

    private fun loadMeetings() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getMyMeetings()

                if (response.isSuccessful) {
                    updateUI(response.body().orEmpty())
                } else {
                    Toast.makeText(requireContext(), "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
                    updateUI(emptyList())
                }
            } catch (e: Exception) {
                Log.e("MeetingsFragment", "Mrežna greška: ${e.message}", e)
                Toast.makeText(requireContext(), "Proverite internet konekciju", Toast.LENGTH_SHORT).show()
                updateUI(emptyList())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadMeetings()
    }

    // refresh za meetinge - todo kasnije
//    private fun loadMeetings() {
//        val swipeRefresh = view?.findViewById<androidx.swiperefreshlayout.widget.SwipeRefreshLayout>(R.id.swipeRefresh)
//
//        // Aktiviraj kružić za učitavanje
//        swipeRefresh?.isRefreshing = true
//
//        lifecycleScope.launch {
//            try {
//                val response = RetrofitInstance.api.getMyMeetings()
//
//                if (response.isSuccessful) {
//                    val meetings = response.body() ?: emptyList()
//                    updateUI(meetings)
//                } else {
//                    Toast.makeText(requireContext(), "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
//                }
//            } catch (e: Exception) {
//                Log.e("MeetingsFragment", "Mrežna greška: ${e.message}")
//                Toast.makeText(requireContext(), "Proverite internet konekciju", Toast.LENGTH_SHORT).show()
//            } finally {
//                // OBAVEZNO: Ugasi kružić bez obzira na ishod (uspeh ili greška)
//                swipeRefresh?.isRefreshing = false
//            }
//        }
//    }

    private fun updateUI(meetings: List<MeetingListItemDto>) {
        val recycler = view?.findViewById<RecyclerView>(R.id.meetingsRecycler)
        val emptyState = view?.findViewById<View>(R.id.emptyStateLayout)

        meetingsList.clear()
        meetingsList.addAll(meetings)
        adapter.notifyDataSetChanged()

        if (meetingsList.isEmpty()) {
            recycler?.visibility = View.GONE
            emptyState?.visibility = View.VISIBLE
        } else {
            recycler?.visibility = View.VISIBLE
            emptyState?.visibility = View.GONE
        }
    }
}