package com.example.start.home.meetings

import MeetingDetailsViewModel
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.meetings.MeetingDetailsDto
import com.example.start.shared.data_classes.dtos.meetings.UpdateMeetingRequest
import com.example.start.shared.utils.LocaleManager
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.util.Calendar

class MeetingEditFragment : Fragment(R.layout.fragment_meeting_edit) {

    private var meetingId: String? = null
    private var pickedDateIso: String? = null
    private var pickedTimeIso: String? = null
    private var currentActivityTypeOptionId: Int? = null

    private val vm: MeetingDetailsViewModel by activityViewModels()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(requireContext())
        super.onViewCreated(view, savedInstanceState)

        meetingId = arguments?.getString(ARG_MEETING_ID)

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etDate = view.findViewById<EditText>(R.id.etDate)
        val etTime = view.findViewById<EditText>(R.id.etTime)
        val etLocation = view.findViewById<EditText>(R.id.etLocation)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val cbPublic = view.findViewById<CheckBox>(R.id.cbPublic)
        val cbOnline = view.findViewById<CheckBox>(R.id.cbOnline)
        val etOnlineUrl = view.findViewById<EditText>(R.id.etOnlineUrl)
        val etMaxParticipants = view.findViewById<EditText>(R.id.etMaxParticipants)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
//        val btnPending = view.findViewById<Button>(R.id.btnPendingRequests)

        // Toggle URL field visibility
        cbOnline.setOnCheckedChangeListener { _, isChecked ->
            etOnlineUrl.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (!isChecked) etOnlineUrl.setText("")
        }

        setupDateTimePickers(etDate, etTime)
        loadMeetingDetails(etTitle, etDate, etTime, etLocation, etDescription, cbPublic, cbOnline, etOnlineUrl, etMaxParticipants)

        btnSave.setOnClickListener {
            val id = meetingId ?: run {
                Toast.makeText(requireContext(), "MEETING_ID missing", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val title = etTitle.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val description = etDescription.text.toString().trim().ifBlank { null }
            val isPublic = cbPublic.isChecked
            val isOnline = cbOnline.isChecked
            val onlineUrl = etOnlineUrl.text.toString().trim().ifBlank { null }
            val maxParticipantsStr = etMaxParticipants.text.toString().trim()
            val maxParticipants = if (maxParticipantsStr.isNotBlank()) maxParticipantsStr.toIntOrNull() else null

            if (title.isBlank()) { etTitle.error = "Naslov je obavezan"; return@setOnClickListener }
            if (location.isBlank()) { etLocation.error = "Lokacija je obavezna"; return@setOnClickListener }

            if (isOnline && onlineUrl.isNullOrBlank()) {
                etOnlineUrl.error = "URL je obavezan za online sastanak"
                return@setOnClickListener
            }

            val dateIso = pickedDateIso ?: run {
                etDate.error = "Izaberi datum"
                return@setOnClickListener
            }

            val timeIso = pickedTimeIso ?: run {
                etTime.error = "Izaberi vreme"
                return@setOnClickListener
            }

            val optionId = currentActivityTypeOptionId ?: run {
                Toast.makeText(requireContext(), "Nedostaje tip aktivnosti", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val startsAtUtc = "${dateIso}T${timeIso}:00Z"

            val req = UpdateMeetingRequest(
                title = title,
                startsAt = startsAtUtc,
                location = location,
                description = description,
                isPublic = isPublic,
                activityTypeOptionId = optionId,
                maxParticipants = maxParticipants,
                isOnline = isOnline,
                onlineMeetingUrl = onlineUrl
            )

            saveChangesToBackend(id, req)
        }

//        btnPending.setOnClickListener {
//            val id = meetingId ?: run {
//                Toast.makeText(requireContext(), "MEETING_ID missing", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            val intent = Intent(requireContext(), PendingJoinRequestsActivity::class.java).apply {
//                putExtra("MEETING_ID", id)
//            }
//            startActivity(intent)
//        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadMeetingDetails(
        etTitle: EditText,
        etDate: EditText,
        etTime: EditText,
        etLocation: EditText,
        etDescription: EditText,
        cbPublic: CheckBox,
        cbOnline: CheckBox,
        etOnlineUrl: EditText,
        etMaxParticipants: EditText
    ) {
        val id = meetingId ?: return

        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getMeetingDetails(id)
                if (!resp.isSuccessful) {
                    Toast.makeText(requireContext(), "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val m: MeetingDetailsDto = resp.body() ?: return@launch

                etTitle.setText(m.title)
                etLocation.setText(m.location)
                etDescription.setText(m.description ?: "")
                cbPublic.isChecked = m.isPublic
                cbOnline.isChecked = m.isOnline
                etOnlineUrl.setText(m.onlineMeetingUrl ?: "")
                etOnlineUrl.visibility = if (m.isOnline) View.VISIBLE else View.GONE
                etMaxParticipants.setText(m.maxParticipants?.toString() ?: "")
                currentActivityTypeOptionId = m.activityTypeOptionId

                val odt = OffsetDateTime.parse(m.startsAt)
                val d = odt.toLocalDate()
                val t = odt.toLocalTime()

                pickedDateIso = "%04d-%02d-%02d".format(d.year, d.monthValue, d.dayOfMonth)
                pickedTimeIso = "%02d:%02d".format(t.hour, t.minute)

                etDate.setText(pickedDateIso)
                etTime.setText(pickedTimeIso)

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ne mogu da učitam detalje", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveChangesToBackend(meetingId: String, req: UpdateMeetingRequest) {
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.updateMeeting(meetingId, req)
                if (resp.isSuccessful) {
                    Toast.makeText(requireContext(), "Uspešno sačuvano!", Toast.LENGTH_SHORT).show()
                    vm.markDirty()
                    parentFragmentManager.popBackStack()
                } else {
                    Toast.makeText(requireContext(), "Greška: ${resp.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupDateTimePickers(etDate: EditText, etTime: EditText) {
        etDate.apply {
            isFocusable = false
            isClickable = true
            setOnClickListener { openDatePicker(this) }
        }
        etTime.apply {
            isFocusable = false
            isClickable = true
            setOnClickListener { openTimePicker(this) }
        }
    }

    private fun openDatePicker(etDate: EditText) {
        val c = Calendar.getInstance()

        pickedDateIso?.let { iso ->
            val parts = iso.split("-")
            if (parts.size == 3) c.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
        }

        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                pickedDateIso = "%04d-%02d-%02d".format(y, m + 1, d)
                etDate.setText(pickedDateIso)
                etDate.error = null
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun openTimePicker(etTime: EditText) {
        val c = Calendar.getInstance()

        pickedTimeIso?.let { iso ->
            val parts = iso.split(":")
            if (parts.size == 2) {
                c.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                c.set(Calendar.MINUTE, parts[1].toInt())
            }
        }

        TimePickerDialog(
            requireContext(),
            { _, h, min ->
                pickedTimeIso = "%02d:%02d".format(h, min)
                etTime.setText(pickedTimeIso)
                etTime.error = null
            },
            c.get(Calendar.HOUR_OF_DAY),
            c.get(Calendar.MINUTE),
            true
        ).show()
    }

    companion object {
        private const val ARG_MEETING_ID = "MEETING_ID"
        fun newInstance(meetingId: String) = MeetingEditFragment().apply {
            arguments = Bundle().apply { putString(ARG_MEETING_ID, meetingId) }
        }
    }
}