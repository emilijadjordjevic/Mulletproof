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
import com.example.start.R
import com.example.start.home.homepage.UserProfileDto1
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.meetings.CreateMeetingRequest
import com.example.start.shared.storage.SessionManager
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

    // key = userId
    private val selectedUsers = linkedMapOf<String, UserProfileDto1>()

    private var pickedDateIso: String? = null
    private var pickedTimeIso: String? = null
    private var locationJob: Job? = null
    private var searchJob: Job? = null

    private var selectedCity: String? = null
    private var selectedUniversityId: String? = null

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

        cbOnline.setOnCheckedChangeListener { _, isChecked ->
            etOnlineUrl.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (!isChecked) etOnlineUrl.setText("")
            etLokacija.isEnabled = true
        }

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val imeInsets = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.ime())
            val isKeyboardVisible = insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime())
            v.setPadding(0, 0, 0, imeInsets.bottom)

            if (isKeyboardVisible) {
                v.postDelayed({
                    val focusedView = v.findFocus()
                    val scrollView = v as? ScrollView
                    if (focusedView != null) scrollView?.smoothScrollTo(0, focusedView.top - 50)
                }, 100)
            }
            insets
        }

        setupCategoryOptionDropdowns(view)
        setupParticipantsUI(view) // ✅ recommended + search dropdown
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

            val checkCalendar = Calendar.getInstance().apply {
                set(
                    dateParts[0].toInt(),
                    dateParts[1].toInt() - 1,
                    dateParts[2].toInt(),
                    timeParts[0].toInt(),
                    timeParts[1].toInt(),
                    0
                )
            }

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

    private fun setupParticipantsUI(view: View) {
        val tvRecTitle = view.findViewById<TextView>(R.id.tvRecommendedTitle)
        val rvRec = view.findViewById<RecyclerView>(R.id.rvRecommendedUsers)

        val etSearch = view.findViewById<EditText>(R.id.etParticipantSearch)
        val card = view.findViewById<CardView>(R.id.cardParticipantResults)
        val rvSearch = view.findViewById<RecyclerView>(R.id.rvParticipantResults)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupParticipants)

        val session = SessionManager(requireContext())
        val myId = session.getUserId().orEmpty()

        // 1. Setup Recommended List (Horizontal)
        rvRec.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        val recommendedAdapter = FilteredUserAdapter { user -> addParticipantChip(user, chipGroup) }
        rvRec.adapter = recommendedAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getUsersExceptMe(myId)
                if (resp.isSuccessful) {
                    val list = resp.body().orEmpty().filter { it.id !in selectedUsers.keys }.take(10)
                    recommendedAdapter.submit(list)
                    val hasData = list.isNotEmpty()
                    tvRecTitle.visibility = if (hasData) View.VISIBLE else View.GONE
                    rvRec.visibility = if (hasData) View.VISIBLE else View.GONE
                }
            } catch (e: Exception) { Log.e("API", "Rec error: ${e.message}") }
        }

        // 2. Setup Search List (Vertical Dropdown)
        rvSearch.layoutManager = LinearLayoutManager(requireContext())
        val searchAdapter = FilteredUserAdapter { user ->
            addParticipantChip(user, chipGroup)
            card.visibility = View.GONE
            etSearch.setText("")
        }
        rvSearch.adapter = searchAdapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim()?.lowercase() ?: ""
                searchJob?.cancel()

                if (query.length < 2) {
                    card.visibility = View.GONE
                    return
                }

                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(300) // Debounce typing
                    try {
                        val resp = RetrofitInstance.api.getFilteredUsers(
                            excludedUserId = myId,
                            city = selectedCity,
                            universityId = selectedUniversityId
                        )

                        if (resp.isSuccessful) {
                            val allUsers = resp.body().orEmpty()

                            // Local filter for the name substring
                            val filtered = allUsers.filter { user ->
                                val fullName = "${user.firstName} ${user.lastName}".lowercase()
                                user.id !in selectedUsers.keys && fullName.contains(query)
                            }.take(8)

                            if (filtered.isNotEmpty()) {
                                searchAdapter.submit(filtered)
                                card.visibility = View.VISIBLE
                            } else {
                                card.visibility = View.GONE
                            }
                        }
                    } catch (e: Exception) {
                        card.visibility = View.GONE
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun addParticipantChip(user: UserProfileDto1, chipGroup: ChipGroup) {
        val id = user.id ?: return
        if (selectedUsers.containsKey(id)) return
        selectedUsers[id] = user

        val displayName = listOfNotNull(user.firstName, user.lastName)
            .joinToString(" ")
            .ifBlank { "Korisnik" }

        val chip = Chip(requireContext()).apply {
            text = displayName
            isCloseIconVisible = true
            chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#540863")
            )
            setTextColor(android.graphics.Color.WHITE)
            closeIconTint = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
            setOnCloseIconClickListener {
                selectedUsers.remove(id)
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

                if (categories.isNotEmpty()) fillOptionsFor(0)

                spCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p0: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                        fillOptionsFor(pos)
                    }
                    override fun onNothingSelected(p0: AdapterView<*>?) {}
                }

                spOption.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p0: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                        currentSelectedOptionId = categories[spCategory.selectedItemPosition].options[pos].id
                    }
                    override fun onNothingSelected(p0: AdapterView<*>?) {}
                }
            } catch (e: Exception) {
                Log.e("SastanakFragment", "Error categories: ${e.message}", e)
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

    private fun openTimePicker(etVreme: EditText) {
        val c = Calendar.getInstance()
        TimePickerDialog(requireContext(), { _, h, min ->
            pickedTimeIso = "%02d:%02d".format(h, min)
            etVreme.setText(pickedTimeIso)
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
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
                        val suggestions = addresses?.map { addr -> cyrillicToLatin(addr.getAddressLine(0)) } ?: emptyList()
                        val adapter = ArrayAdapter(requireContext(), R.layout.item_dropdown, suggestions)
                        etLokacija.setAdapter(adapter)
                        etLokacija.showDropDown()
                    } catch (e: Exception) {
                        Log.e("GEOCODE", "Error: ${e.message}", e)
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun cyrillicToLatin(input: String): String {
        val cyrillic = charArrayOf(
            'а','б','в','г','д','ђ','е','ж','з','и','ј','к','л','љ','м','н','њ','о','п','р','с','т','ћ','у','ф','х','ц','ч','џ','ш',
            'А','Б','В','Г','Д','Ђ','Е','Ж','З','И','Ј','К','Л','Љ','М','Н','Њ','О','П','Р','С','Т','Ћ','У','Ф','Х','Ц','Ч','Џ','Ш'
        )
        val latin = arrayOf(
            "a","b","v","g","d","đ","e","ž","z","i","j","k","l","lj","m","n","nj","o","p","r","s","t","ć","u","f","h","c","č","dž","š",
            "A","B","V","G","D","Đ","E","Ž","Z","I","J","K","L","Lj","M","N","Nj","O","P","R","S","T","Ć","U","F","H","C","Č","Dž","Š"
        )

        var output = input
        for (i in cyrillic.indices) output = output.replace(cyrillic[i].toString(), latin[i])
        return output
    }
}