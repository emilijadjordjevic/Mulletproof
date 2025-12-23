package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.Meeting

class MeetingsFragment : Fragment(R.layout.fragment_meetings) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recycler = view.findViewById<RecyclerView>(R.id.meetingsRecycler)

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = MeetingsAdapter(getDummyData())
    }

    private fun getDummyData(): List<Meeting> {
        return listOf(
            Meeting("Projektni sastanak - PMF", "26.11.2025 • 14:00", "Svečana sala, PMF"),
            Meeting("Predavanje: AI u medicini", "28.11.2025 • 18:00", "Amfiteatar A1"),
            Meeting("Konsultacije – Statistika", "25.11.2025 • 10:00", "Kabinet A-II-28"),
            Meeting("Sastanak sa mentorom", "27.11.2025 • 16:00", "Restoran Crown"),
            Meeting("Projektni sastanak - PMF", "26.11.2025 • 14:00", "Svečana sala, PMF"),
            Meeting("Predavanje: AI u medicini", "28.11.2025 • 18:00", "Amfiteatar A1"),
            Meeting("Konsultacije – Statistika", "25.11.2025 • 10:00", "Kabinet A-II-28"),
            Meeting("Sastanak sa mentorom", "27.11.2025 • 16:00", "Restoran Crown")
        )
    }
}
