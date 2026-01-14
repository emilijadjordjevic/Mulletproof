package com.example.start.home.homepage

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.enums.Gender
import com.google.android.material.button.MaterialButton
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.launch

class HomeProfileActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER = "EXTRA_USER"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_profile)

        val user: UserProfileDto1? =
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(
                    HomeProfileActivity.EXTRA_USER,
                    UserProfileDto1::class.java
                )
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(HomeProfileActivity.EXTRA_USER)
            }

        if (user == null) {
            finish()
            return
        }

        bindUser(user)
        bindInfoBoxes(user)

        Log.d("Korisnik", user.toString())

        val btnBack = findViewById<TextView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish() // goes back to the previous screen
        }

        val btnCreateMeeting = findViewById<MaterialButton>(R.id.btnCreateMeeting)
        val btnBlock = findViewById<MaterialButton>(R.id.btnBlock)
        val btnReport = findViewById<MaterialButton>(R.id.btnReport)

        val currentUserId = SessionManager(this).getUserId() ?: ""

        btnBlock.setOnClickListener {
            if(currentUserId == user.id){
                Toast.makeText(this, "Ne možete blokirati sebe.", Toast.LENGTH_SHORT).show()
            }
            android.app.AlertDialog.Builder(this)
                .setTitle("Blokiranje")
                .setMessage("Da li ste sigurni da želite da blokirate ovog korisnika?")
                .setPositiveButton("Da") { _, _ ->
                    lifecycleScope.launch {
                        try {
                            val response = RetrofitInstance.api.blockUser(currentUserId, user.id!!)
                            if (response.isSuccessful) {
                                Toast.makeText(this@HomeProfileActivity, "Korisnik blokiran", Toast.LENGTH_SHORT).show()
                                setResult(RESULT_OK)
                                finish() // Zatvori profil jer je korisnik blokiran
                            } else {
                                Toast.makeText(this@HomeProfileActivity, "Greška pri blokiranju", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@HomeProfileActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Ne", null)
                .show()
        }

        // KREIRAJ SASTANAK todo kad se poveze backend
        btnCreateMeeting.setOnClickListener {
            btnCreateMeeting.isEnabled = false
            btnCreateMeeting.text = "Slanje..."

            lifecycleScope.launch {
                try {
                    val response = RetrofitInstance.api.sendMeetingRequest(currentUserId, user.id!!)
                    if (response.isSuccessful) {
                        Toast.makeText(this@HomeProfileActivity, "Zahtev poslat!", Toast.LENGTH_SHORT).show()
                        btnCreateMeeting.text = "Zahtev poslat"
                    } else {
                        btnCreateMeeting.isEnabled = true
                        btnCreateMeeting.text = "Kreiraj sastanak"
                        Toast.makeText(this@HomeProfileActivity, "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    btnCreateMeeting.isEnabled = true
                    btnCreateMeeting.text = "Kreiraj sastanak"
                    Toast.makeText(this@HomeProfileActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // REPORT todo kad se poveze backend
        btnReport.setOnClickListener {
            Toast.makeText(this, "Prijava poslata administraciji", Toast.LENGTH_SHORT).show()
        }

    }

    @SuppressLint("SetTextI18n")
    private fun bindUser(user: UserProfileDto1) {

        // Name
        findViewById<TextView>(R.id.userName).text =
            "${user.firstName} ${user.lastName}"

        // Academic info
        findViewById<TextView>(R.id.tvUniversity).text =
            user.universityName

        findViewById<TextView>(R.id.tvFaculty).text =
            user.facultyName

        findViewById<TextView>(R.id.tvYear).text =
            user.studyYearCode

        findViewById<TextView>(R.id.tvDegree).text =
            user.studyProgramName


        val profileImage = findViewById<ImageView>(R.id.profileImage)

        val imageUrl = user.profileImageUrl?.let {
//            "http://softeng.pmf.kg.ac.rs:10000$it"
            "http://192.168.1.50:5050$it" // zare
//            "http://192.168.1.7:5050$it" // ana
        }

        Log.d("imggg", imageUrl.toString())

        Glide.with(this)
            .load(imageUrl)
            .circleCrop()
            .placeholder(R.drawable.user_image)
            .error(R.drawable.user_image)
            .into(profileImage)

    }

    private fun bindInfoBoxes(user: UserProfileDto1) {
        // Gender box
        val genderBox = findViewById<View>(R.id.infoGender)
        genderBox.findViewById<TextView>(R.id.infoLabel).text = "Pol"

        // FIX: Sklonili smo !!. Sada prosleđujemo nullable Gender
        genderBox.findViewById<TextView>(R.id.infoValue).text = GendertoText(user.gender)

        // City box
        val cityBox = findViewById<View>(R.id.infoCity)
        cityBox.findViewById<TextView>(R.id.infoLabel).text = "Grad"

        // FIX: Dodali smo default vrednost ako je grad null
        cityBox.findViewById<TextView>(R.id.infoValue).text = user.city ?: "Nije uneto"
    }

    private fun GendertoText(gender: Gender?): String {
        return when (gender) {
            Gender.Male -> "Muški"
            Gender.Female -> "Ženski"
            Gender.Other -> "Drugo"
            else -> "Greška"
        }
    }
}

