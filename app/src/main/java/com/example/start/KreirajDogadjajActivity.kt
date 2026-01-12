package com.example.start

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.start.shared.api.RetrofitInstance
import com.example.start.CreateEventRequest
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager
import kotlinx.coroutines.launch
import java.util.*

class KreirajDogadjajActivity : AppCompatActivity() {

    private var pickedDateIso: String? = null
    private var pickedTimeIso: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kreiraj_dogadjaj)
        LocaleManager.applySavedLocale(this)

        val etNaslov = findViewById<EditText>(R.id.etNaslov)
        val etDatum = findViewById<EditText>(R.id.etDatum)
        val etVreme = findViewById<EditText>(R.id.etVreme)
        val etLokacija = findViewById<EditText>(R.id.etLokacija)
        val etOpis = findViewById<EditText>(R.id.etOpis)
        val btnKreiraj = findViewById<Button>(R.id.btnKreiraj)
        val btnSastanak = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSastanak)

        // Postavljanje pickera (isti metod kao u SastanakActivity)
        setupDateTimePickers(etDatum, etVreme)

        btnSastanak.setOnClickListener {
            startActivity(Intent(this, KreirajSastanakActivity::class.java))
            finish()
        }

        btnKreiraj.setOnClickListener {
            val title = etNaslov.text.toString().trim()
            val location = etLokacija.text.toString().trim()

            if (title.isBlank() || pickedDateIso == null || pickedTimeIso == null) {
                Toast.makeText(this, "Popunite sva polja", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                // 1. Parsiramo izabrani datum i vreme u Calendar objekat
                val dateParts = pickedDateIso!!.split("-") // YYYY-MM-DD
                val timeParts = pickedTimeIso!!.split(":") // HH:mm

                val calendar = Calendar.getInstance()
                calendar.set(dateParts[0].toInt(), dateParts[1].toInt() - 1, dateParts[2].toInt(),
                    timeParts[0].toInt(), timeParts[1].toInt(), 0)
                calendar.set(Calendar.MILLISECOND, 0)

                // 2. Formatiramo StartTime (ISO 8601)
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                val startTimeIso = sdf.format(calendar.time)

                // 3. Dodajemo tačno 2 sata za EndTime
                calendar.add(Calendar.HOUR_OF_DAY, 2)
                val endTimeIso = sdf.format(calendar.time)

                android.util.Log.d("VREME_DEBUG", "Start: $startTimeIso | End: $endTimeIso")

                val request = CreateEventRequest(
                    title = title,
                    description = etOpis.text.toString().ifBlank { null },
                    startTime = startTimeIso,
                    endTime = endTimeIso,
                    location = location,
                    universityId = "97795f66-dc41-4622-8c01-050cf3590fa9", // FIX: Proveri da li ovaj ID postoji u bazi!
                    optionIds = emptyList()
                )
                val sessionManager = SessionManager(this)
                val token = sessionManager.getToken()

                if (token.isNullOrBlank()) {
                    Toast.makeText(this, "Greška: Niste ulogovani!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                lifecycleScope.launch {
                    try {
                        // 2. VAŽNO: Dodaj prefiks "Bearer " ispred tokena
                        val authHeader = "Bearer $token"

                        val resp = RetrofitInstance.api.createEvent( request)

                        if (resp.isSuccessful) {
                            Toast.makeText(this@KreirajDogadjajActivity, "Uspeh!", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            // Ako dobiješ 401, token je nevažeći. Ako je 500, proveri bazu.
                            val errorMsg = resp.errorBody()?.string()
                            android.util.Log.e("API_ERROR", "Status: ${resp.code()} | Body: $errorMsg")
                            Toast.makeText(this@KreirajDogadjajActivity, "Greška servera!", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("API_EXCEPTION", e.message ?: "Mrežna greška")
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Greška u formatu datuma", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupDateTimePickers(etDatum: EditText, etVreme: EditText) {
        etDatum.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                pickedDateIso = "%04d-%02d-%02d".format(y, m + 1, d)
                etDatum.setText("%02d.%02d.%04d.".format(d, m + 1, y))
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        etVreme.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(this, { _, h, min ->
                pickedTimeIso = "%02d:%02d".format(h, min)
                etVreme.setText(pickedTimeIso)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }
    }
}