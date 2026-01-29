package com.example.start.home.homepage

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.enums.Gender
import com.google.android.material.button.MaterialButton
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.start.StatusResponse
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.ReportRequest
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.chip.Chip
import com.google.gson.Gson
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeProfileActivity : AppCompatActivity() {
    private var user: UserProfileDto1? = null
    companion object {
        const val EXTRA_USER = "EXTRA_USER_NEW_VERSION"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_profile)

//        val user: UserProfileDto1? =
//            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
//                intent.getParcelableExtra(
//                    HomeProfileActivity.EXTRA_USER,
//                    UserProfileDto1::class.java
//                )
//            } else {
//                @Suppress("DEPRECATION")
//                intent.getParcelableExtra(HomeProfileActivity.EXTRA_USER)
//            }
//        intent.extras?.classLoader = UserProfileDto1::class.java.classLoader
//
//        val user: UserProfileDto1? =
//            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
//                intent.getParcelableExtra(EXTRA_USER, UserProfileDto1::class.java)
//            } else {
//                @Suppress("DEPRECATION")
//                intent.getParcelableExtra(EXTRA_USER)
//            }
//
//        if (user == null) {
//            finish()
//            return
//        }
//
//        bindUser(user)
//        bindInfoBoxes(user)
//
//        loadUserInterests(user.id!!)
//        loadUserStatistics(user.id)
        val userJson = intent.getStringExtra("USER_JSON")

        // 2. Pretvori ga nazad u objekat
        user = try {
            Gson().fromJson(userJson, UserProfileDto1::class.java)
        } catch (e: Exception) {
            null
        }

        // 3. Ako je nešto pošlo po zlu, zatvori ekran
        if (user == null) {
            Toast.makeText(this, getString(R.string.greska_pri_ucitavanju_prof), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 4. Sada koristi 'user!!' za sve funkcije
        val finalUser = user!!

        bindUser(finalUser)
        bindInfoBoxes(finalUser)
        loadUserInterests(finalUser.id!!)
        loadUserStatistics(finalUser.id)
        loadUserStatus(finalUser.id)

        Log.d("Korisnik", user.toString())

        val btnBack = findViewById<TextView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish() // goes back to the previous screen
        }

//        val btnCreateMeeting = findViewById<MaterialButton>(R.id.btnCreateMeeting)
        val btnBlock = findViewById<MaterialButton>(R.id.btnBlock)
        val btnReport = findViewById<MaterialButton>(R.id.btnReport)

        val currentUserId = SessionManager(this).getUserId() ?: ""

        btnBlock.setOnClickListener {
            if(currentUserId == finalUser.id){
                Toast.makeText(this, getString(R.string.neblokirajsebe), Toast.LENGTH_SHORT).show()
            }
            android.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.blokiranje))
                .setMessage(getString(R.string.sigblokiras))
                .setPositiveButton(getString(R.string.da)) { _, _ ->
                    lifecycleScope.launch {
                        try {
                            val response = RetrofitInstance.api.blockUser(currentUserId, finalUser.id!!)
                            if (response.isSuccessful) {
                                Toast.makeText(this@HomeProfileActivity, getString(R.string.sviublokade), Toast.LENGTH_SHORT).show()
                                setResult(RESULT_OK)
                                finish() // Zatvori profil jer je korisnik blokiran
                            } else {
                                Toast.makeText(this@HomeProfileActivity, getString(R.string.greskablokiranje), Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@HomeProfileActivity, getString(R.string.report_network_error), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton(getString(R.string.ne), null)
                .show()
        }

        // KREIRAJ SASTANAK todo kad se poveze backend
//        btnCreateMeeting.setOnClickListener {
//            btnCreateMeeting.isEnabled = false
//            btnCreateMeeting.text = getString(R.string.slanje)
//
//            lifecycleScope.launch {
//                try {
//                    val response = RetrofitInstance.api.sendMeetingRequest(currentUserId, finalUser.id!!)
//                    if (response.isSuccessful) {
//                        Toast.makeText(this@HomeProfileActivity, "Zahtev poslat!", Toast.LENGTH_SHORT).show()
//                        btnCreateMeeting.text = "Zahtev poslat"
//                    } else {
//                        btnCreateMeeting.isEnabled = true
//                        btnCreateMeeting.text = "Kreiraj sastanak"
//                        Toast.makeText(this@HomeProfileActivity, "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
//                    }
//                } catch (e: Exception) {
//                    btnCreateMeeting.isEnabled = true
//                    btnCreateMeeting.text = getString(R.string.kreiraj_sastanak)
//                    Toast.makeText(this@HomeProfileActivity, getString(R.string.report_network_error), Toast.LENGTH_SHORT).show()
//                }
//            }
//        }

        // REPORT todo kad se poveze backend
        btnReport.setOnClickListener {
            showReportDialog(finalUser.id)
//            Toast.makeText(this, "Prijava poslata administraciji", Toast.LENGTH_SHORT).show()
        }

    }

    private fun showReportDialog(targetUserId: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_report, null)

        val reasonsMap = mapOf(
            getString(R.string.report_spam) to 1,
            getString(R.string.report_inappropriate) to 2,
            getString(R.string.report_harassment) to 3,
            getString(R.string.report_fake_profile) to 4,
            getString(R.string.report_other) to 5
        )

        val dropdown = dialogView.findViewById<AutoCompleteTextView>(R.id.tvReasonDropdown)
        val reasonLayout = dialogView.findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.reasonLayout)
        val etDescription = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDescription)


        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, reasonsMap.keys.toList())
        dropdown.setAdapter(adapter)

        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setPositiveButton(getString(R.string.report_send), null)
            .setNegativeButton(getString(R.string.report_cancel), null)
            .create()

        dialog.show()

        val positiveButton = dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE)
        val negativeButton = dialog.getButton(android.content.DialogInterface.BUTTON_NEGATIVE)

        positiveButton.setTextColor(ContextCompat.getColor(this, R.color.purple_figma))
        negativeButton.setTextColor(ContextCompat.getColor(this, R.color.purple_figma))
        dialog.window?.setBackgroundDrawableResource(android.R.color.white)

        positiveButton.setOnClickListener {
            val selectedReasonText = dropdown.text.toString()
            val reasonId = reasonsMap[selectedReasonText]
            val description = etDescription.text.toString().trim()

            if (reasonId != null) {
                reasonLayout.error = null
                sendReport(targetUserId, reasonId, description)
                dialog.dismiss()
            } else {
                reasonLayout.error = getString(R.string.report_select_reason)
            }
        }

        dropdown.setOnItemClickListener { _, _, _, _ ->
            reasonLayout.error = null
            dropdown.clearFocus()
        }
    }

    private fun sendReport(userId: String, reasonId: Int, description: String) {
        lifecycleScope.launch {
            try {
                val request = ReportRequest(reason = reasonId, description = description)
                val response = RetrofitInstance.api.reportUser(userId, request)

                if (response.isSuccessful) {
                    Toast.makeText(this@HomeProfileActivity, getString(R.string.report_success), Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    if (response.code() == 500) {
                        Toast.makeText(
                            this@HomeProfileActivity,
                            getString(R.string.vecsiprijavio), // Možeš dodati u strings.xml
                            Toast.LENGTH_LONG
                        ).show()
                    } else {

                        Log.e("REPORT_ERROR", "Kod: ${response.code()}")
                        Log.e("REPORT_ERROR", "Kod: ${response.body()}")
                        Toast.makeText(
                            this@HomeProfileActivity,
                            getString(R.string.report_error),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("REPORT_ERROR", "Greška: ${e.message}")
                Toast.makeText(this@HomeProfileActivity, getString(R.string.report_network_error), Toast.LENGTH_SHORT).show()
            }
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
            "http://softeng.pmf.kg.ac.rs:10000$it"
//            "http://192.168.1.50:5050$it" // zare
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

    private fun loadUserInterests(userId: String) {
        val flexInterests = findViewById<com.google.android.flexbox.FlexboxLayout>(R.id.flexInterests)

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getUserOptionIds(userId)

                if (response.isSuccessful) {
                    val interests = response.body().orEmpty()

                    flexInterests.removeAllViews()

//                    if (interests.isEmpty()) {
//                        // ako je lista prazna -> sakriti ceo naslov "Interesovanja"
//                        // ili dodati "Korisnik nema interesovanja"
//                        return@launch
//                    }

                    interests.forEach { item ->

                        val chip = createInterestChip(item.name)
                        flexInterests.addView(chip)
                    }
                } else {
                    Log.e("API_ERROR", "Greška: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("Interests", "Greška pri učitavanju: ${e.message}")
            }
        }
    }

    private fun createInterestChip(interestName: String): Chip {
        return Chip(this).apply {
            text = interestName
            isCheckable = false
            isClickable = false


            chipBackgroundColor = ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.white)
            )
            setTextColor(ContextCompat.getColor(context, R.color.purple_figma))
            chipStrokeColor =ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.purple_figma)
            )
            chipStrokeWidth = 2f


            val params = com.google.android.flexbox.FlexboxLayout.LayoutParams(
                com.google.android.flexbox.FlexboxLayout.LayoutParams.WRAP_CONTENT,
                com.google.android.flexbox.FlexboxLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 16, 16) // desna i donja margina
            layoutParams = params
        }
    }

    private fun bindInfoBoxes(user: UserProfileDto1) {

        val genderBox = findViewById<View>(R.id.infoGender)
        genderBox.findViewById<TextView>(R.id.infoLabel).text = getString(R.string.gender)


        genderBox.findViewById<TextView>(R.id.infoValue).text = GendertoText(user.gender)


        val cityBox = findViewById<View>(R.id.infoCity)
        cityBox.findViewById<TextView>(R.id.infoLabel).text = getString(R.string.city)


        cityBox.findViewById<TextView>(R.id.infoValue).text = user.city ?: getString(R.string.error_generic)
    }

    private fun GendertoText(gender: Gender?): String {
        return when (gender) {
            Gender.Male -> getString(R.string.male)
            Gender.Female -> getString(R.string.female)
            Gender.Other -> getString(R.string.other)
            else -> getString(R.string.error_generic)
        }
    }

    private fun loadUserStatistics(targetUserId: String) {
        lifecycleScope.launch {
            try {
                val reviewsDeferred = async { RetrofitInstance.api.getUserReviews(targetUserId) }
                val meetingsDeferred = async { RetrofitInstance.api.getUserMeetingsCount(targetUserId) }

                val reviewsRes = reviewsDeferred.await()
                val meetingsRes = meetingsDeferred.await()

                if (reviewsRes.isSuccessful && meetingsRes.isSuccessful) {
                    val reviewsData = reviewsRes.body()
                    val avgRating = reviewsData?.averageRating ?: 0.0
                    val reviewsCount = reviewsData?.reviews?.size ?: 0

                    val meetingsCount = meetingsRes.body()?.count ?: 0

                    updateStatisticsUI(avgRating, reviewsCount, meetingsCount)
                } else {
                    Log.e("STAT_ERROR", "Greška: ${reviewsRes.code()} / ${meetingsRes.code()}")
                }
            } catch (e: Exception) {
                Log.e("STAT_ERROR", "Mrežna greška: ${e.message}")
            }
        }
    }

    private fun updateStatisticsUI(rating: Double, reviewsCount: Int, meetingsCount: Int) {
        val tvRatingValue = findViewById<TextView>(R.id.tvRatingValue)
        val tvMeetingsCount = findViewById<TextView>(R.id.tvMeetingsCount)
        val tvReviewsCount = findViewById<TextView>(R.id.tvReviewsCount)

        tvRatingValue.text = "★ ${String.format("%.1f", rating)}"

        tvMeetingsCount.text = meetingsCount.toString()
        tvReviewsCount.text = reviewsCount.toString()
    }

    private fun loadUserStatus(userId: String) {
        val statusDot = findViewById<View>(R.id.viewStatusDot)
        val statusText = findViewById<TextView>(R.id.tvStatusText)

        RetrofitInstance.api.getUserStatus(userId).enqueue(object : Callback<StatusResponse> {
            override fun onResponse(call: Call<StatusResponse>, response: Response<StatusResponse>) {
                if (response.isSuccessful) {
                    val status = response.body()?.status

                    when (status) {
                        "AvailableForStudying" -> {
                            statusText.text = getString(R.string.dostupan_ucenje)
                            statusText.setTextColor(ContextCompat.getColor(this@HomeProfileActivity, android.R.color.holo_green_dark))
                            statusDot.setBackgroundResource(R.drawable.circle_green)
                        }
                        "AvailableForCoffee" -> {
                            statusText.text = getString(R.string.status_kafa)
                            statusText.setTextColor(ContextCompat.getColor(this@HomeProfileActivity, R.color.purple_figma))
                            statusDot.setBackgroundResource(R.drawable.circle_purple)
                        }
                        "Busy" -> {
                            statusText.text = getString(R.string.status_zauzet)
                            statusText.setTextColor(ContextCompat.getColor(this@HomeProfileActivity, android.R.color.holo_red_dark))
                            statusDot.setBackgroundResource(R.drawable.circle_red)
                        }
                        else -> {
                            statusText.text = getString(R.string.statusnedostupan)
                            statusDot.setBackgroundResource(R.drawable.circle_purple) // default boja
                        }
                    }
                }
            }

            override fun onFailure(call: Call<StatusResponse>, t: Throwable) {
                Log.e("STATUS_ERROR", "Greška: ${t.message}")
                statusText.text = getString(R.string.statusnedostupan)
            }
        })
    }
}

