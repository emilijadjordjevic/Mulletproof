package com.example.start.home.meetings

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.ParticipantSearchAdapter
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.dtos.UserQuerySearchRequestDto
import com.example.start.shared.data_classes.dtos.meetings.CreateMeetingRequest
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class CreateSastanakFragment : Fragment(R.layout.fragment_create_sastanak) {

    private var currentSelectedOptionId: Int? = null
    private val selectedUsers = linkedMapOf<String, UserProfileDto>()

    private var pickedDateIso: String? = null
    private var pickedTimeIso: String? = null
    private var locationJob: Job? = null

    private var searchJob: Job? = null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(requireContext())
        super.onViewCreated(view, savedInstanceState)

        val etNaslov = view.findViewById<EditText>(R.id.etNaslov)
        val etDatum = view.findViewById<EditText>(R.id.etDatum)
        val etVreme = view.findViewById<EditText>(R.id.etVreme)
        val etLokacija = view.findViewById<EditText>(R.id.etLokacija)
        val etOpis = view.findViewById<EditText>(R.id.etOpis)
        val cbJavni = view.findViewById<CheckBox>(R.id.cbJavni)
        val cbOnline = view.findViewById<CheckBox>(R.id.cbOnline)
        val etOnlineUrl = view.findViewById<EditText>(R.id.etOnlineUrl)
        val etMaxParticipants = view.findViewById<EditText>(R.id.etMaxParticipants)
        val btnKreiraj = view.findViewById<Button>(R.id.btnKreiraj)

        // Toggle URL field visibility based on online checkbox
        cbOnline.setOnCheckedChangeListener { _, isChecked ->
            etOnlineUrl.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (!isChecked) {
                etOnlineUrl.setText("")
                etLokacija.isEnabled = true
            } else {
                etLokacija.isEnabled = true // Keep enabled for online location description
            }
        }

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

        setupCategoryOptionDropdowns(view)
        setupParticipantsSearch(view)
        setupRecommendedUsers(view)
        setupDateTimePickers(etDatum, etVreme)
        setupLocationAutocomplete(view)

        btnKreiraj.setOnClickListener {
            val title = etNaslov.text.toString().trim()
            val location = etLokacija.text.toString().trim()
            val description = etOpis.text.toString().trim().ifBlank { null }
            val isPublic = cbJavni.isChecked
            val isOnline = cbOnline.isChecked
            val onlineUrl = etOnlineUrl.text.toString().trim().ifBlank { null }
            val maxParticipantsStr = etMaxParticipants.text.toString().trim()
            val maxParticipants = if (maxParticipantsStr.isNotBlank()) maxParticipantsStr.toIntOrNull() else null

            if (title.isBlank()) { etNaslov.error = getString(R.string.naslovobavezan); return@setOnClickListener }
            if (location.isBlank()) { etLokacija.error = getString(R.string.lokacijaobavezna); return@setOnClickListener }
            if (etDatum.text.isBlank()) { etDatum.error = getString(R.string.datobav); return@setOnClickListener }
            if (etVreme.text.isBlank()) { etVreme.error = getString(R.string.vremeobav); return@setOnClickListener }

            if (isOnline && onlineUrl.isNullOrBlank()) {
                etOnlineUrl.error = getString(R.string.urlobavezan)
                return@setOnClickListener
            }

            if (maxParticipants != null && maxParticipants < 2) {
                etMaxParticipants.error = getString(R.string.mindva)
                return@setOnClickListener
            }

            val selectedOptionId = currentSelectedOptionId ?: run {
                Toast.makeText(requireContext(), getString(R.string.izaberi_aktivnost), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val invitedIds = selectedUsers.keys.toList()
            val dateIso = pickedDateIso ?: return@setOnClickListener
            val timeIso = pickedTimeIso ?: return@setOnClickListener
            val dateParts = dateIso.split("-")
            val timeParts = timeIso.split(":")

            val checkCalendar = Calendar.getInstance()
            checkCalendar.set(
                dateParts[0].toInt(),
                dateParts[1].toInt() - 1,
                dateParts[2].toInt(),
                timeParts[0].toInt(),
                timeParts[1].toInt(),
                0
            )

            if (checkCalendar.before(Calendar.getInstance())) {
                Toast.makeText(requireContext(), getString(R.string.vremenemozeproslost), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val startsAtUtc = "${dateIso}T${timeIso}:00Z"

            val req = CreateMeetingRequest(
                title = title,
                startsAt = startsAtUtc,
                location = location,
                description = description,
                isPublic = isPublic,
                activityTypeOptionId = selectedOptionId,
                invitedUserIds = invitedIds,
                maxParticipants = maxParticipants,
                isOnline = isOnline,
                onlineMeetingUrl = onlineUrl
            )

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val resp = RetrofitInstance.api.createMeeting(req)
                    if (resp.isSuccessful) {
                        Toast.makeText(requireContext(), getString(R.string.uspesnokreirano), Toast.LENGTH_SHORT).show()
                        requireActivity().finish()
                    } else {
                        val errorBody = resp.errorBody()?.string()
                        Toast.makeText(requireContext(), "Error: ${resp.code()}\n$errorBody", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupRecommendedUsers(view: View) {
        val rv = view.findViewById<RecyclerView>(R.id.rvRecommendedUsers)
        val title = view.findViewById<TextView>(R.id.tvRecommendedTitle)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupParticipants)

        rv.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rv.setHasFixedSize(true)

        val adapter = RecommendedUserAdapter()
        rv.adapter = adapter

        adapter.onAdd = { user ->
            addParticipantChip(user, chipGroup)

            if (adapter.isEmpty()) {
                title.visibility = View.GONE
                rv.visibility = View.GONE
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getMyRecommendations()
                Log.d("RECO", "code=${resp.code()} success=${resp.isSuccessful}")

                val body = resp.body()
                Log.d("RECO", "body null? ${body == null} size=${body?.size ?: -1}")

                body?.take(5)?.forEach {
                    Log.d("RECO", "user: id='${it.id}' name='${it.firstName} ${it.lastName}'")
                }

                if (resp.isSuccessful) {
                    val list = body.orEmpty().filter { it.id !in selectedUsers.keys }
                    Log.d("RECO", "filtered size=${list.size}")
                }
            } catch (e: Exception) {
                Log.e("RECO", "error", e)
                title.visibility = View.GONE
                rv.visibility = View.GONE
            }
        }
    }

    private fun setupParticipantsSearch(view: View) {
        val etSearch = view.findViewById<EditText>(R.id.etParticipantSearch)
        val rv = view.findViewById<RecyclerView>(R.id.rvParticipantResults)
        val card = view.findViewById<CardView>(R.id.cardParticipantResults)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupParticipants)

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.isNestedScrollingEnabled = false
        val adapter = ParticipantSearchAdapter(onClick = { user ->
            addParticipantChip(user, chipGroup)
            card.visibility = View.GONE
            etSearch.setText("")
        })
        rv.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val q = s?.toString()?.trim().orEmpty()
                searchJob?.cancel()
                if (q.isBlank()) {
                    card.visibility = View.GONE
                    return
                }
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(350)
                    try {
                        val body = UserQuerySearchRequestDto(query = q, limit = 20)
                        val resp = RetrofitInstance.api.searchUsersByQuery(body)
                        if (resp.isSuccessful) {
                            val list = resp.body().orEmpty().filter { it.id !in selectedUsers.keys }
                            adapter.submit(list)
                            card.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
                        }
                    } catch (e: Exception) { card.visibility = View.GONE }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun addParticipantChip(user: UserProfileDto, chipGroup: ChipGroup) {
        if (selectedUsers.containsKey(user.id)) return
        selectedUsers[user.id] = user
        val displayName = listOfNotNull(user.firstName, user.lastName).joinToString(" ").ifBlank { "Korisnik" }

        val chip = Chip(requireContext()).apply {
            text = displayName
            Log.d("CHIP", "trying add id='${user.id}' already=${selectedUsers.containsKey(user.id)}")
            isCloseIconVisible = true
            chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#540863")
            )
            selectedUsers[user.id] = user
            Log.d("CHIP", "added. selectedUsers size=${selectedUsers.size}")

            if (user.id.isBlank()) {
                Toast.makeText(requireContext(), "User id is empty – DTO mapping problem", Toast.LENGTH_LONG).show()
                return
            }
            typeface = androidx.core.content.res.ResourcesCompat.getFont(context, R.font.outfit)
            setTextColor(android.graphics.Color.WHITE)

            closeIconTint = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.WHITE
            )
            setOnCloseIconClickListener {
                selectedUsers.remove(user.id)
                chipGroup.removeView(this)
            }
        }
        chipGroup.addView(chip)
    }

    private fun setupCategoryOptionDropdowns(view: View) {
        val spCategory = view.findViewById<Spinner>(R.id.spCategory)
        val spOption = view.findViewById<Spinner>(R.id.spOption)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val categories = RetrofitInstance.api.getAllCategories()
                val catAdapter = ArrayAdapter(requireContext(), R.layout.spiner_dizajn, categories.map { it.name })
                spCategory.adapter = catAdapter

                fun fillOptionsFor(catIndex: Int) {
                    val options = categories[catIndex].options
                    val optAdapter = ArrayAdapter(requireContext(), R.layout.spiner_dizajn, options.map { it.name })
                    spOption.adapter = optAdapter
                    currentSelectedOptionId = options.firstOrNull()?.id
                }

                fillOptionsFor(0)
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
                Log.e("SastanakFragment", "Error categories: ${e.message}")
            }
        }
    }

    private fun setupDateTimePickers(etDatum: EditText, etVreme: EditText) {
        etDatum.setOnClickListener { openDatePicker(etDatum) }
        etVreme.setOnClickListener { openTimePicker(etVreme) }
    }

    private fun openDatePicker(etDatum: EditText) {
        val c = Calendar.getInstance()
        val datePicker = DatePickerDialog(requireContext(), { _, y, m, d ->
            pickedDateIso = "%04d-%02d-%02d".format(y, m + 1, d)
            etDatum.setText("%02d.%02d.%04d.".format(d, m + 1, y))
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
        datePicker.datePicker.minDate = System.currentTimeMillis()

        datePicker.show()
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

//                        val suggestions = addresses?.map { addr ->
//                            "${addr.getAddressLine(0)}"
//                        } ?: emptyList()
                        val suggestions = addresses?.map { addr ->
                            cyrillicToLatin(addr.getAddressLine(0)) // Konvertuje predlog pre nego što ga prikaže
                        } ?: emptyList()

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

    private fun openTimePicker(etVreme: EditText) {
        val c = Calendar.getInstance()
        TimePickerDialog(requireContext(), { _, h, min ->
            pickedTimeIso = "%02d:%02d".format(h, min)
            etVreme.setText(pickedTimeIso)
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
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