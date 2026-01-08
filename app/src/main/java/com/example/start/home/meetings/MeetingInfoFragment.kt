package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.start.R

class MeetingInfoFragment : Fragment(R.layout.fragment_meeting_info) {

    private val meetingId by lazy { requireArguments().getString("MEETING_ID")!! }

    companion object {
        fun newInstance(meetingId: String) = MeetingInfoFragment().apply {
            arguments = Bundle().apply { putString("MEETING_ID", meetingId) }
        }
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ovde bi inače išlo dovlačenje podataka iz baze ili prosleđivanje
        // Za sada XML već sadrži dummy podatke sa slike.
    }
}