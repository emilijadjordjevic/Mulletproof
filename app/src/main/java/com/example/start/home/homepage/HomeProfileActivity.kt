package com.example.start.home.homepage

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.google.android.material.button.MaterialButton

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

//        bindUser(user)

        Log.d("Korisnik", user.lastName)
    }

//    private fun bindUser(user: UserProfileDto) {
//        findViewById<TextView>(R.id.profileName).text =
//            "${user.firstName} ${user.lastName}"
//
//        findViewById<TextView>(R.id.profileCity).text = user.city
//        findViewById<TextView>(R.id.profileFaculty).text = user.facultyName
//        findViewById<TextView>(R.id.profileYear).text = user.studyYearCode
//
//        setupInterests(user.interests)
//    }

//    private fun setupInterests(interests: List<String>) {
//        // populate ChipGroup or FlexboxLayout
//    }
}
