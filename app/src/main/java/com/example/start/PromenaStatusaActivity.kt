package com.example.start

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.start.shared.api.ApiInterface
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class PromenaStatusaActivity : AppCompatActivity() {

    private lateinit var radioGroup: RadioGroup

    private lateinit var sessionManager: SessionManager
    private lateinit var btnSave: MaterialButton
    private lateinit var currentStatusText: TextView
    private lateinit var statusDot: View
    private lateinit var apiService: ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promena_statusa)

        apiService = RetrofitInstance.api

        radioGroup = findViewById(R.id.statusRadioGroup)
        btnSave = findViewById(R.id.btnSaveStatus)
        currentStatusText = findViewById(R.id.currentStatusText)
        statusDot = findViewById(R.id.statusDot)

        val toolbar = findViewById<LinearLayout>(R.id.headerBlock)
        toolbar.findViewById<FrameLayout>(R.id.backCircle).setOnClickListener {
            finish()
        }

        sessionManager = SessionManager(this)
        val currentUserId = sessionManager.getUserId()
        if (!currentUserId.isNullOrBlank()) {
            fetchCurrentStatus(currentUserId)
        } else {
            Toast.makeText(this, "Greška: ID korisnika nije pronađen", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val selectedId = radioGroup.checkedRadioButtonId
            val statusString = getStatusString(selectedId)

            val request = UpdateStatusRequest(statusString)

            apiService.updateMyStatus(request).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@PromenaStatusaActivity, "Status uspešno ažuriran!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@PromenaStatusaActivity, "Greška pri ažuriranju: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@PromenaStatusaActivity, "Mrežna greška: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun getStatusString(id: Int): String {
        return when (id) {
            R.id.radioStudying -> "AvailableForStudying"
            R.id.radioCoffee -> "AvailableForCoffee"
            R.id.radioBusy -> "Busy"
            else -> "AvailableForStudying"
        }
    }

    private fun fetchCurrentStatus(userId: String) {
        apiService.getUserStatus(userId).enqueue(object : Callback<StatusResponse> {
            override fun onResponse(call: Call<StatusResponse>, response: Response<StatusResponse>) {
                if (response.isSuccessful) {
                    val currentStatus = response.body()?.status
                    updateUIWithStatus(currentStatus)
                }
            }
            override fun onFailure(call: Call<StatusResponse>, t: Throwable) {
            }
        })
    }

    private fun updateUIWithStatus(status: String?) {
        when (status) {
            "AvailableForStudying" -> {
                radioGroup.check(R.id.radioStudying)
                currentStatusText.text = getString(R.string.dostupan_ucenje)
                statusDot.setBackgroundResource(R.drawable.circle_green)
            }
            "AvailableForCoffee" -> {
                radioGroup.check(R.id.radioCoffee)
                currentStatusText.text = getString(R.string.status_kafa)
                statusDot.setBackgroundResource(R.drawable.circle_purple)
            }
            "Busy" -> {
                radioGroup.check(R.id.radioBusy)
                currentStatusText.text = getString(R.string.status_zauzet)
                statusDot.setBackgroundResource(R.drawable.circle_red)
            }
        }
    }

    fun formatirajDatum(rawDate: String): String {
        return try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date = sdfInput.parse(rawDate)

            val sdfOutput = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            sdfOutput.format(date!!)
        } catch (e: Exception) {
            rawDate
        }
    }
}