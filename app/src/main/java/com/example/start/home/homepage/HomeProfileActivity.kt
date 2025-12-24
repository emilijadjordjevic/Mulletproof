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
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.enums.Gender
import com.google.android.material.button.MaterialButton
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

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
            "http://192.168.1.22:5050$it"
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
        genderBox.findViewById<TextView>(R.id.infoValue).text =
            GendertoText(user.gender!!)

        // City box
        val cityBox = findViewById<View>(R.id.infoCity)
        cityBox.findViewById<TextView>(R.id.infoLabel).text = "Grad"
        cityBox.findViewById<TextView>(R.id.infoValue).text =
            user.city
    }

    private fun GendertoText(gender: Gender): String {
        return when (gender) {
            Gender.Male -> "Muški"
            Gender.Female -> "Ženski"
            Gender.Other -> "Drugo"
            else -> "Greška"
        }
    }
}

