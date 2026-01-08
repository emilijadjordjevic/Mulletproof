package com.example.start
//import com.example.start.R
import com.example.start.R
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import java.util.Calendar
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.annotation.RequiresApi
import kotlinx.coroutines.launch
import androidx.appcompat.app.AppCompatActivity
import java.time.format.DateTimeFormatter
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.utils.LocaleManager
import androidx.lifecycle.lifecycleScope
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.dtos.UserQuerySearchRequestDto
import com.example.start.shared.data_classes.dtos.meetings.CreateMeetingRequest
import com.example.start.shared.storage.SessionManager
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneOffset

class KreirajSastanakActivity : AppCompatActivity() {

    private var currentSelectedOptionId: Int? = null
    private val selectedUsers = linkedMapOf<String, UserProfileDto>()

    private var pickedDateIso: String? = null   // "YYYY-MM-DD"
    private var pickedTimeIso: String? = null   // "HH:mm"

    private var searchJob: kotlinx.coroutines.Job? = null

    private fun setupParticipantsSearch() {
        val etSearch = findViewById<EditText>(R.id.etParticipantSearch)
        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvParticipantResults)
        val card = findViewById<androidx.cardview.widget.CardView>(R.id.cardParticipantResults)

        rv.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)

        val adapter = ParticipantSearchAdapter(
            onClick = { user ->
                addParticipantChip(user)

                Toast.makeText(
                    this,
                    "Dodat: " + listOfNotNull(user.firstName, user.lastName).joinToString(" "),
                    Toast.LENGTH_SHORT
                ).show()

                card.visibility = View.GONE
                etSearch.setText("")
            }
        )

        rv.adapter = adapter

        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val q = s?.toString()?.trim().orEmpty()

                searchJob?.cancel()

                if (q.isBlank()) {
                    card.visibility = View.GONE
                    adapter.submit(emptyList())
                    return
                }

                searchJob = lifecycleScope.launch {
                    kotlinx.coroutines.delay(350)

                    try {
                        val body = UserQuerySearchRequestDto(query = q, limit = 20)
                        val resp = RetrofitInstance.api.searchUsersByQuery(body)

                        if (resp.isSuccessful) {
                            val list = resp.body().orEmpty()
                                .filter { it.id !in selectedUsers.keys }

                            adapter.submit(list)
                            card.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
                        } else {
                            card.visibility = View.GONE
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

    private fun addParticipantChip(user: UserProfileDto) {
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupParticipants)

        val id = user.id
        if (selectedUsers.containsKey(id)) return

        selectedUsers[id] = user

        val displayName = listOfNotNull(user.firstName, user.lastName).joinToString(" ").ifBlank { "Korisnik" }

        val chip = Chip(this).apply {
            text = displayName
            isCloseIconVisible = true
            setOnCloseIconClickListener {
                selectedUsers.remove(id)
                chipGroup.removeView(this)
            }
        }

        chipGroup.addView(chip)
    }

    private fun setupCategoryOptionDropdowns() {
        val spCategory = findViewById<Spinner>(R.id.spCategory)
        val spOption = findViewById<Spinner>(R.id.spOption)

        lifecycleScope.launch {
            try {
                val categories = RetrofitInstance.api.getAllCategories() // returns List<CategoryDto>

                val catAdapter = ArrayAdapter(
                    this@KreirajSastanakActivity,
                    R.layout.spinner_item_black,
                    categories.map { it.name }
                ).also {
                    it.setDropDownViewResource(R.layout.spinner_item_black)
                }

                spCategory.adapter = catAdapter

                fun fillOptionsFor(catIndex: Int) {
                    val options = categories[catIndex].options

                    val optAdapter = ArrayAdapter(
                        this@KreirajSastanakActivity,
                        R.layout.spinner_item_black,
                        options.map { it.name }
                    ).also {
                        it.setDropDownViewResource(R.layout.spinner_item_black)
                    }

                    spOption.adapter = optAdapter
                    currentSelectedOptionId = options.firstOrNull()?.id
                }

                fillOptionsFor(0)

                spCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        fillOptionsFor(position)
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }

                spOption.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        val catIndex = spCategory.selectedItemPosition
                        currentSelectedOptionId = categories[catIndex].options[position].id
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }

            } catch (e: Exception) {
                Toast.makeText(this@KreirajSastanakActivity, "Ne mogu da učitam kategorije", Toast.LENGTH_SHORT).show()
            }
        }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kreiraj_sastanak)
        setupCategoryOptionDropdowns()
        setupParticipantsSearch()
        LocaleManager.applySavedLocale(this)
        val etNaslov = findViewById<EditText>(R.id.etNaslov)
        val etDatum = findViewById<EditText>(R.id.etDatum)
        val etVreme = findViewById<EditText>(R.id.etVreme)
        setupDateTimePickers(etDatum, etVreme)
        val etLokacija = findViewById<EditText>(R.id.etLokacija)
        val etOpis = findViewById<EditText>(R.id.etOpis)
        val cbJavni = findViewById<CheckBox>(R.id.cbJavni)
        val btnKreiraj = findViewById<Button>(R.id.btnKreiraj)

        val btnDogadjaj = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnDogadjaj)

        btnDogadjaj.setOnClickListener {
            val intent = Intent(this, KreirajDogadjajActivity::class.java)
            startActivity(intent)

            finish()
        }

        btnKreiraj.setOnClickListener {
            try {
                android.util.Log.e("CREATE_MEETING", "CLICKED")

                val title = etNaslov.text.toString().trim()
                val location = etLokacija.text.toString().trim()
                val description = etOpis.text.toString().trim().ifBlank { null }
                val isPublic = cbJavni.isChecked

                if (title.isBlank()) { etNaslov.error = "Naslov je obavezan"; return@setOnClickListener }
                if (location.isBlank()) { etLokacija.error = "Lokacija je obavezna"; return@setOnClickListener }
                if (etDatum.text.isBlank()) { etDatum.error = "Datum je obavezan"; return@setOnClickListener }
                if (etVreme.text.isBlank()) { etVreme.error = "Vreme je obavezno"; return@setOnClickListener }

                val selectedOptionId = currentSelectedOptionId ?: run {
                    Toast.makeText(this, "Izaberi tip aktivnosti", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val invitedIds = selectedUsers.keys.toList()

                val dateIso = pickedDateIso ?: run {
                    etDatum.error = "Izaberi datum"
                    return@setOnClickListener
                }

                val timeIso = pickedTimeIso ?: run {
                    etVreme.error = "Izaberi vreme"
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
                    invitedUserIds = invitedIds
                )

                lifecycleScope.launch {
                    try {
                        android.util.Log.e("CREATE_MEETING", "calling backend... req=$req")
                        val resp = RetrofitInstance.api.createMeeting(req)
                        android.util.Log.e("CREATE_MEETING", "code=${resp.code()} ok=${resp.isSuccessful} body=${resp.body()}")

                        if (resp.isSuccessful) {
                            Toast.makeText(this@KreirajSastanakActivity, "Sastanak kreiran!", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@KreirajSastanakActivity, "Greška: ${resp.code()}", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("CREATE_MEETING", "NETWORK EXCEPTION", e)
                        Toast.makeText(this@KreirajSastanakActivity, "Mrežna greška", Toast.LENGTH_LONG).show()
                    }
                }

            } catch (e: Exception) {
                android.util.Log.e("CREATE_MEETING", "CLICK EXCEPTION", e)
                Toast.makeText(this, "Neispravan datum/vreme format", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupDateTimePickers(etDatum: EditText, etVreme: EditText) {
        etDatum.apply {
            isFocusable = false
            isClickable = true
            setOnClickListener { openDatePicker(this) }
        }

        etVreme.apply {
            isFocusable = false
            isClickable = true
            setOnClickListener { openTimePicker(this) }
        }
    }

    private fun openDatePicker(etDatum: EditText) {
        val c = Calendar.getInstance()

        pickedDateIso?.let { iso ->
            val parts = iso.split("-")
            if (parts.size == 3) {
                c.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
            }
        }

        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y, m, d ->
            pickedDateIso = "%04d-%02d-%02d".format(y, m + 1, d)

            etDatum.setText("%02d.%02d.%04d.".format(d, m + 1, y))
            etDatum.error = null
        }, year, month, day).show()
    }

    private fun openTimePicker(etVreme: EditText) {
        val c = Calendar.getInstance()

        pickedTimeIso?.let { iso ->
            val parts = iso.split(":")
            if (parts.size == 2) {
                c.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                c.set(Calendar.MINUTE, parts[1].toInt())
            }
        }

        val hour = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, h, min ->
            pickedTimeIso = "%02d:%02d".format(h, min)
            etVreme.setText(pickedTimeIso)
            etVreme.error = null
        }, hour, minute, true).show()
    }
}