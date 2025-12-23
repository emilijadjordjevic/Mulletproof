package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.start.R

class MeetingEditFragment : Fragment(R.layout.fragment_meeting_edit) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val cbPublic = view.findViewById<CheckBox>(R.id.cbPublic) // Dodaj ID u XML
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        btnSave.setOnClickListener {
            val noviNaslov = etTitle.text.toString()
            // Logika za čuvanje u bazu ili slanje na server
            Toast.makeText(requireContext(), "Izmene za '$noviNaslov' su sačuvane!", Toast.LENGTH_SHORT).show()
        }
    }
}