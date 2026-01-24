package com.example.start.home.meetings

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.start.CreateEventRequest
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.*

class CreateDogadjajFragment : Fragment(R.layout.fragment_create_dogadjaj) {

    private var pickedDateIso: String? = null
    private var pickedTimeIso: String? = null
    private var selectedImageUri: Uri? = null
    private var currentSelectedOptionId: Int? = null

    private val pickImageLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            view?.findViewById<ImageView>(R.id.ivSelectedImage)?.apply {
                visibility = View.VISIBLE
                setImageURI(it)
            }
            view?.findViewById<ImageView>(R.id.ivPlaceholder)?.visibility = View.GONE
            view?.findViewById<TextView>(R.id.tvUploadText)?.visibility = View.GONE
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etNaslov = view.findViewById<EditText>(R.id.etNaslov)
        val etDatum = view.findViewById<EditText>(R.id.etDatum)
        val etVreme = view.findViewById<EditText>(R.id.etVreme)
        val etLokacija = view.findViewById<EditText>(R.id.etLokacija)
        val etOpis = view.findViewById<EditText>(R.id.etOpis)
        val btnKreiraj = view.findViewById<Button>(R.id.btnKreiraj)
        val cardAddImage = view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardAddImage)

        setupCategoryOptionDropdowns(view)
        setupDateTimePickers(etDatum, etVreme)

        cardAddImage.setOnClickListener { pickImageLauncher.launch("image/*") }

        btnKreiraj.setOnClickListener {
            val title = etNaslov.text.toString().trim()
            val location = etLokacija.text.toString().trim()
            val selectedOptionId = currentSelectedOptionId

            if (title.isBlank() || pickedDateIso == null || pickedTimeIso == null || selectedOptionId == null) {
                Toast.makeText(requireContext(), "Popunite sva polja", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val dateParts = pickedDateIso!!.split("-")
                val timeParts = pickedTimeIso!!.split(":")
                val calendar = Calendar.getInstance()
                calendar.set(dateParts[0].toInt(), dateParts[1].toInt() - 1, dateParts[2].toInt(),
                    timeParts[0].toInt(), timeParts[1].toInt(), 0)
                if (calendar.before(Calendar.getInstance())) {
                    Toast.makeText(requireContext(), "Vreme ne može biti u prošlosti!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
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
                    imageUrl = null,
                    optionIds = listOf(selectedOptionId)
                )

                val sessionManager = SessionManager(requireContext())
                val userId = sessionManager.getUserId() ?: ""

                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val resp = RetrofitInstance.api.createEvent(userId!!, request)

                        if (resp.isSuccessful) {
                            val eventId = resp.body()

                            if (!eventId.isNullOrBlank() && selectedImageUri != null) {
                                uploadEventImage(eventId, selectedImageUri!!)
                            }

                            Toast.makeText(requireContext(), "Uspešno kreirano!", Toast.LENGTH_SHORT).show()

                            val intent = Intent(requireContext(), HomeActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            requireActivity().finish()
                        }
                    } catch (e: Exception) {
                        Log.e("API_ERROR", "Greska: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Greška u formatu", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun uploadEventImage(eventId: String, uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val bytes = inputStream?.use { it.readBytes() } ?: return

            val requestFile = RequestBody.create("image/jpeg".toMediaTypeOrNull(), bytes)

            val body = MultipartBody.Part.createFormData("file", "event_image.jpg", requestFile)

            val resp = RetrofitInstance.api.uploadEventImage(eventId, body)

            if (resp.isSuccessful) {
                Log.d("UPLOAD", "Slika uspesno sacuvana na serveru!")
            } else {
                Log.e("UPLOAD", "Server vratio gresku: ${resp.code()} - ${resp.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            Log.e("UPLOAD", "Doslo je do greske: ${e.message}")
        }
    }

    private fun setupCategoryOptionDropdowns(view: View) {
        val spCategory = view.findViewById<Spinner>(R.id.spCategory)
        val spOption = view.findViewById<Spinner>(R.id.spOption)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val categories = RetrofitInstance.api.getAllCategories()

                val catAdapter = ArrayAdapter(requireContext(), R.layout.spiner_dizajn, categories.map { it.name })
                catAdapter.setDropDownViewResource(R.layout.spiner_dizajn)
                spCategory.adapter = catAdapter

                fun fillOptionsFor(catIndex: Int) {
                    val options = categories[catIndex].options
                    val optAdapter = ArrayAdapter(requireContext(), R.layout.spiner_dizajn, options.map { it.name })
                    optAdapter.setDropDownViewResource(R.layout.spiner_dizajn)
                    spOption.adapter = optAdapter
                    currentSelectedOptionId = options.firstOrNull()?.id
                }

                if (categories.isNotEmpty()) fillOptionsFor(0)

                spCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p0: AdapterView<*>?, v: View?, pos: Int, id: Long) { fillOptionsFor(pos) }
                    override fun onNothingSelected(p0: AdapterView<*>?) {}
                }

                spOption.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p0: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                        currentSelectedOptionId = categories[spCategory.selectedItemPosition].options[pos].id
                    }
                    override fun onNothingSelected(p0: AdapterView<*>?) {}
                }
            } catch (e: Exception) {
                Log.e("CAT_ERROR", e.message ?: "")
            }
        }
    }

    private fun setupDateTimePickers(etDatum: EditText, etVreme: EditText) {
        etDatum.setOnClickListener {
            val c = Calendar.getInstance()
            val datePicker = DatePickerDialog(requireContext(), { _, y, m, d ->
                pickedDateIso = "%04d-%02d-%02d".format(y, m + 1, d)
                etDatum.setText("%02d.%02d.%04d.".format(d, m + 1, y))
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))

            // Onemogućava izbor svih datuma pre današnjeg
            datePicker.datePicker.minDate = System.currentTimeMillis()
            datePicker.show()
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