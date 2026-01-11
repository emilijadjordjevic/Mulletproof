package com.example.start.home.meetings

import MeetingDetailsViewModel
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.start.R
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

class MeetingInfoFragment : Fragment(R.layout.fragment_meeting_info) {

    private val vm: MeetingDetailsViewModel by activityViewModels()

    private val meetingId: String? by lazy {
        arguments?.getString(ARG_MEETING_ID)
    }

    companion object {
        private const val ARG_MEETING_ID = "MEETING_ID"

        fun newInstance(meetingId: String) = MeetingInfoFragment().apply {
            arguments = Bundle().apply { putString(ARG_MEETING_ID, meetingId) }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = meetingId
        if (id.isNullOrBlank()) {
            Toast.makeText(requireContext(), "MEETING_ID missing", Toast.LENGTH_SHORT).show()
            return
        }

        val tvTitle: TextView = view.findViewById(R.id.tvInfoTitle)
        val tvDateTime: TextView = view.findViewById(R.id.tvInfoDateTime)
        val tvLocation: TextView = view.findViewById(R.id.tvInfoLocation)
        val tvOrganizer: TextView = view.findViewById(R.id.tvInfoOrganizer)
        val tvDescription: TextView = view.findViewById(R.id.tvInfoDescription)

        vm.meeting.observe(viewLifecycleOwner) { m ->
            if (m == null) return@observe

            tvTitle.text = m.title
            tvLocation.text = m.location
            tvDescription.text = m.description ?: ""

            tvOrganizer.text = m.organizerName

            try {
                val odt = OffsetDateTime.parse(m.startsAt)
                val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy • HH:mm")
                tvDateTime.text = odt.toLocalDateTime().format(formatter)
            } catch (e: Exception) {
                // fallback
                tvDateTime.text = m.startsAt
            }
        }

        vm.error.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        }

        if (vm.meeting.value?.id != id) {
            vm.fetchMeetingDetails(id)
        }
    }

    override fun onResume() {
        super.onResume()
        val id = meetingId ?: return
        vm.fetchMeetingDetails(id)
    }
}