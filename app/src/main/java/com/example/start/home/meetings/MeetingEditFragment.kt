package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.Meeting
import kotlinx.coroutines.launch

class MeetingEditFragment : Fragment(R.layout.fragment_meeting_edit) {

    private var meetingId: String? = null // ID sastanka koji editujemo

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        meetingId = arguments?.getString("MEETING_ID")

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etDate = view.findViewById<EditText>(R.id.etDate)
        val etLocation = view.findViewById<EditText>(R.id.etLocation)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val cbPublic = view.findViewById<CheckBox>(R.id.cbPublic)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val date = etDate.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val isPublic = cbPublic.isChecked


            if (title.isEmpty()) {
                etTitle.error = "Naslov je obavezan"
                etTitle.requestFocus()
                return@setOnClickListener
            }

            // Ako je naslov popunjen, kreiramo objekat i šaljemo na backend
            val updatedMeeting = Meeting(
                id = meetingId ?: "",
                title = title,
                time = date,
                location = location,
                description = description
                // isPublic = isPublic // dodati u data klasu ako treba
            )

            saveChangesToBackend(updatedMeeting)
        }
    }

    companion object {
        private const val ARG_MEETING_ID = "MEETING_ID"

        fun newInstance(meetingId: String) = MeetingEditFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_MEETING_ID, meetingId)
            }
        }
    }

    private fun saveChangesToBackend(meeting: Meeting) {
        if (meeting.id.isEmpty()) {
            Toast.makeText(requireContext(), "Greška: ID sastanka nije pronađen", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.updateMeeting(meeting.id, meeting)

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Uspešno sačuvano!", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                } else {
                    Toast.makeText(requireContext(), "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }
}