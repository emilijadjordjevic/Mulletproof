package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.start.R

class MeetingInfoFragment : Fragment(R.layout.fragment_meeting_info) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ovde bi inače išlo dovlačenje podataka iz baze ili prosleđivanje
        // Za sada XML već sadrži dummy podatke sa slike.
    }
}