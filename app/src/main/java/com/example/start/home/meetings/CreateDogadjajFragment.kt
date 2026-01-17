package com.example.start.home.meetings

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.start.CreateEventRequest
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CreateDogadjajFragment : Fragment(R.layout.fragment_create_dogadjaj) {

    private var pickedDateIso: String? = null
    private var pickedTimeIso: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicijalizacija view-ova koristeći 'view.'
        val etNaslov = view.findViewById<EditText>(R.id.etNaslov)
        val etDatum = view.findViewById<EditText>(R.id.etDatum)
        val etVreme = view.findViewById<EditText>(R.id.etVreme)
        val etLokacija = view.findViewById<EditText>(R.id.etLokacija)
        val etOpis = view.findViewById<EditText>(R.id.etOpis)
        val btnKreiraj = view.findViewById<Button>(R.id.btnKreiraj)

        // Dugme btnSastanak uklanjamo jer tabovima upravlja glavni Activity

        setupDateTimePickers(etDatum, etVreme)
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val imeInsets = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.ime())
            val isKeyboardVisible = insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime())

            v.setPadding(0, 0, 0, imeInsets.bottom)

            if (isKeyboardVisible) {
                v.postDelayed({
                    val focusedView = v.findFocus()
                    if (focusedView != null) {
                        val scrollView = v as? ScrollView
                        scrollView?.smoothScrollTo(0, focusedView.top - 50)
                    }
                }, 100)
            }
            insets
        }

        btnKreiraj.setOnClickListener {
            val title = etNaslov.text.toString().trim()
            val location = etLokacija.text.toString().trim()

            if (title.isBlank() || pickedDateIso == null || pickedTimeIso == null) {
                Toast.makeText(requireContext(), "Popunite sva polja", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val dateParts = pickedDateIso!!.split("-")
                val timeParts = pickedTimeIso!!.split(":")

                val calendar = Calendar.getInstance()
                calendar.set(dateParts[0].toInt(), dateParts[1].toInt() - 1, dateParts[2].toInt(),
                    timeParts[0].toInt(), timeParts[1].toInt(), 0)
                calendar.set(Calendar.MILLISECOND, 0)

                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                val startTimeIso = sdf.format(calendar.time)

                calendar.add(Calendar.HOUR_OF_DAY, 2)
                val endTimeIso = sdf.format(calendar.time)

                val request = CreateEventRequest(
                    title = title,
                    description = etOpis.text.toString().ifBlank { null },
                    startTime = startTimeIso,
                    endTime = endTimeIso,
                    location = location,
                    universityId = "97795f66-dc41-4622-8c01-050cf3590fa9",
                    optionIds = emptyList()
                )

                val sessionManager = SessionManager(requireContext())
                val userId = sessionManager.getUserId()

                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val resp = RetrofitInstance.api.createEvent(userId, request)

                        if (resp.isSuccessful) {
                            Toast.makeText(requireContext(), "Uspeh!", Toast.LENGTH_SHORT).show()
                            requireActivity().finish() // Zatvara ceo Activity nakon uspeha
                        } else {
                            val errorMsg = resp.errorBody()?.string()
                            Log.e("API_ERROR", "Status: ${resp.code()} | Body: $errorMsg")
                            Toast.makeText(requireContext(), "Greška servera!", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Log.e("API_EXCEPTION", e.message ?: "Mrežna greška")
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Greška u formatu datuma", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupDateTimePickers(etDatum: EditText, etVreme: EditText) {
        etDatum.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                pickedDateIso = "%04d-%02d-%02d".format(y, m + 1, d)
                etDatum.setText("%02d.%02d.%04d.".format(d, m + 1, y))
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        etVreme.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(requireContext(), { _, h, min ->
                pickedTimeIso = "%02d:%02d".format(h, min)
                etVreme.setText(pickedTimeIso)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }
    }
}