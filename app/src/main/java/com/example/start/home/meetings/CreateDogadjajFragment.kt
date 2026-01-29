package com.example.start.home.meetings

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.util.Log
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.start.shared.data_classes.dtos.CreateEventRequest
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.*
import android.text.TextWatcher
import com.example.start.shared.utils.LocaleManager
import kotlinx.coroutines.delay

class CreateDogadjajFragment : Fragment(R.layout.fragment_create_dogadjaj) {

    private var pickedDateIso: String? = null
    private var pickedTimeIso: String? = null
    private var selectedImageUri: Uri? = null

    private var locationJob: Job? = null

    private val selectedOptionIds = mutableSetOf<Int>()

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
        LocaleManager.applySavedLocale(requireContext())
        super.onViewCreated(view, savedInstanceState)

        val etNaslov = view.findViewById<EditText>(R.id.etNaslov)
        val etDatum = view.findViewById<EditText>(R.id.etDatum)
        val etVreme = view.findViewById<EditText>(R.id.etVreme)
        val etLokacija = view.findViewById<EditText>(R.id.etLokacija)
        val etOpis = view.findViewById<EditText>(R.id.etOpis)
        val btnKreiraj = view.findViewById<Button>(R.id.btnKreiraj)
        val cardAddImage = view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardAddImage)

        setupMultiSelectOptions(view)
        setupDateTimePickers(etDatum, etVreme)
        setupLocationAutocomplete(view)

        cardAddImage.setOnClickListener { pickImageLauncher.launch("image/*") }

        btnKreiraj.setOnClickListener {
            val title = etNaslov.text.toString().trim()
            val rawLocation = etLokacija.text.toString().trim()
            val location = cyrillicToLatin(rawLocation)

            if (title.isBlank() || pickedDateIso == null || pickedTimeIso == null || selectedOptionIds.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.popunitesvapolja), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val dateParts = pickedDateIso!!.split("-")
                val timeParts = pickedTimeIso!!.split(":")
                val calendar = Calendar.getInstance()
                calendar.set(dateParts[0].toInt(), dateParts[1].toInt() - 1, dateParts[2].toInt(),
                    timeParts[0].toInt(), timeParts[1].toInt(), 0)
                if (calendar.before(Calendar.getInstance())) {
                    Toast.makeText(requireContext(), getString(R.string.vremenemozeproslost), Toast.LENGTH_SHORT).show()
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
                    optionIds = selectedOptionIds.toList()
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

                            Toast.makeText(requireContext(), getString(R.string.uspesnokreirano), Toast.LENGTH_SHORT).show()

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
                Toast.makeText(requireContext(), getString(R.string.greska), Toast.LENGTH_SHORT).show()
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

    private fun setupMultiSelectOptions(view: View) {
        val spCategory = view.findViewById<Spinner>(R.id.spCategory)
        val autoCompleteOptions = view.findViewById<AutoCompleteTextView>(R.id.autoCompleteOptions)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupOptions)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val rawCategories = RetrofitInstance.api.getAllCategories()
                val categories = rawCategories.dropLast(1)

                val catAdapter = ArrayAdapter(requireContext(), R.layout.spiner_dizajn, categories.map { it.name })
                spCategory.adapter = catAdapter

                spCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p0: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                        val currentOptions = categories[pos].options
                        val optAdapter = ArrayAdapter(requireContext(), R.layout.item_dropdown, currentOptions.map { it.name })

                        autoCompleteOptions.setAdapter(optAdapter)

                        autoCompleteOptions.setOnClickListener {
                            autoCompleteOptions.showDropDown()
                        }

                        autoCompleteOptions.setOnFocusChangeListener { _, hasFocus ->
                            if (hasFocus) autoCompleteOptions.showDropDown()
                        }

                        autoCompleteOptions.setOnItemClickListener { parent, _, position, _ ->
                            val selectedName = parent.getItemAtPosition(position) as String
                            val option = currentOptions.find { it.name == selectedName }

                            if (option != null && !selectedOptionIds.contains(option.id)) {
                                addOptionChip(option.id, option.name, chipGroup)

                                autoCompleteOptions.setText("", false)
                            }
                        }
                    }
                    override fun onNothingSelected(p0: AdapterView<*>?) {}
                }
            } catch (e: Exception) { Log.e("CAT_ERROR", e.message ?: "") }
        }
    }

    private fun addOptionChip(id: Int, name: String, chipGroup: ChipGroup) {
        selectedOptionIds.add(id)
        val chip = com.google.android.material.chip.Chip(requireContext()).apply {
            text = name
            isCloseIconVisible = true
            chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#540863")
            )
            typeface = androidx.core.content.res.ResourcesCompat.getFont(context, R.font.outfit)
            setTextColor(android.graphics.Color.WHITE)

            closeIconTint = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.WHITE
            )
            setOnCloseIconClickListener {
                selectedOptionIds.remove(id)
                chipGroup.removeView(this)
            }
        }
        chipGroup.addView(chip)
    }

    private fun setupDateTimePickers(etDatum: EditText, etVreme: EditText) {
        etDatum.setOnClickListener {
            val c = Calendar.getInstance()
            val datePicker = DatePickerDialog(requireContext(), { _, y, m, d ->
                pickedDateIso = "%04d-%02d-%02d".format(y, m + 1, d)
                etDatum.setText("%02d.%02d.%04d.".format(d, m + 1, y))
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))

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
    private fun setupLocationAutocomplete(view: View) {
        val etLokacija = view.findViewById<AutoCompleteTextView>(R.id.etLokacija)

        etLokacija.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.length < 3) return

                locationJob?.cancel()
                locationJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(500)
                    try {
                        val geocoder = android.location.Geocoder(requireContext(), Locale("sr"))
                        val addresses = geocoder.getFromLocationName(query, 5)

                        val suggestions = addresses?.map { addr ->
                            cyrillicToLatin(addr.getAddressLine(0)) // Konvertuje predlog pre nego što ga prikaže
                        } ?: emptyList()
//                        val suggestions = addresses?.map { addr ->
//                            "${addr.getAddressLine(0)}"
//                        } ?: emptyList()

                        val adapter = ArrayAdapter(requireContext(), R.layout.item_dropdown, suggestions)
                        etLokacija.setAdapter(adapter)
                        etLokacija.showDropDown()
                    } catch (e: Exception) {
                        Log.e("GEOCODE", "Error: ${e.message}")
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun cyrillicToLatin(input: String): String {
        val cyrillic = charArrayOf(
            'а', 'б', 'в', 'г', 'д', 'ђ', 'е', 'ж', 'з', 'и', 'ј', 'к', 'л', 'љ', 'м', 'н', 'њ', 'о', 'п', 'р', 'с', 'т', 'ћ', 'у', 'ф', 'х', 'ц', 'ч', 'џ', 'ш',
            'А', 'Б', 'В', 'Г', 'Д', 'Ђ', 'Е', 'Ž', 'З', 'И', 'Ј', 'К', 'Л', 'Љ', 'М', 'Н', 'Њ', 'О', 'П', 'Р', 'С', 'Т', 'Ћ', 'У', 'Ф', 'Х', 'Ц', 'Č', 'Џ', 'Š'
        )
        val latin = arrayOf(
            "a", "b", "v", "g", "d", "đ", "e", "ž", "z", "i", "j", "k", "l", "lj", "m", "n", "nj", "o", "p", "r", "s", "t", "ć", "u", "f", "h", "c", "č", "dž", "š",
            "A", "B", "V", "G", "D", "Đ", "E", "Ž", "Z", "I", "J", "K", "L", "Lj", "M", "N", "Nj", "O", "P", "R", "S", "T", "Ć", "U", "F", "H", "C", "Č", "Dž", "Š"
        )

        var output = input
        for (i in cyrillic.indices) {
            output = output.replace(cyrillic[i].toString(), latin[i])
        }
        return output
    }
}