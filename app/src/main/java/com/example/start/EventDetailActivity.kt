package com.example.start

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.EventDto
import com.example.start.shared.data_classes.dtos.OptionsDto

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.core.graphics.toColorInt
import com.example.start.shared.utils.LocaleManager

class EventDetailActivity : AppCompatActivity() {

    private var isJoined: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_info_dogadjaji)

        val header = findViewById<View>(R.id.headerBlock)
        header.findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        isJoined = intent.getBooleanExtra("IS_JOINED", false)

        val eventId = intent.getStringExtra("EVENT_ID")
        if (eventId != null) {
            fetchEventDetails(eventId)
        }
    }

    private fun fetchEventDetails(id: String) {
        RetrofitInstance.api.getEventById(id).enqueue(object : Callback<EventDto> {
            override fun onResponse(call: Call<EventDto>, response: Response<EventDto>) {
                if (response.isSuccessful) {
                    response.body()?.let {
                        Log.d("eventss", response.body().toString())
                        populateUI(it)
                        setupActionButton(id)
                    }
                }
            }

            override fun onFailure(call: Call<EventDto>, t: Throwable) {
                Toast.makeText(this@EventDetailActivity, "Greška pri učitavanju", Toast.LENGTH_SHORT).show()
            }
        })
    }
    private fun getInterestNameById(id: Int): String {
        return when (id) {
            1 -> "Učenje"
            2 -> "Projekti"
            3 -> "Kafa"
            4 -> "Bioskop"
            5 -> "Sport"
            6 -> "Muzika"
            7 -> "Shopping"
            8 -> "Restoran"
            9 -> "Igrice"
            10 -> "Matematika"
            11 -> "Informatika"
            12 -> "Programiranje"
            13 -> "Ekonomija"
            14 -> "Medicina"
            15 -> "Hemija"
            16 -> "Pravo"
            17 -> "Umetnost"
            18 -> "Geografija"
            19 -> "Fizika"
            20 -> "Jezici"
            21 -> "Mala grupa"
            22 -> "Veća grupa"
            23 -> "Online"
            24 -> "Uživo"
            25 -> "1 na 1"
            26 -> "Tim"
            27 -> "Hibridno"
            28 -> "Radionica"
            else -> "Ostalo"
        }
    }
    private fun addInterestsToFlexbox(options: List<OptionsDto>?) {
        val flexbox = findViewById<com.google.android.flexbox.FlexboxLayout>(R.id.flexboxInterests)
        val card = findViewById<View>(R.id.interestsCard)

        flexbox.removeAllViews()

        if (options.isNullOrEmpty()) {
            card?.visibility = View.GONE
            return
        }

        card?.visibility = View.VISIBLE

        options.forEach { option ->
            val textView = TextView(this)
            textView.text = option.name
            textView.setTextColor(android.graphics.Color.WHITE)
            textView.setBackgroundResource(R.drawable.bg_purple_badge)
            textView.setPadding(35, 15, 35, 15)
            textView.typeface = android.graphics.Typeface.DEFAULT_BOLD

            val params = com.google.android.flexbox.FlexboxLayout.LayoutParams(
                com.google.android.flexbox.FlexboxLayout.LayoutParams.WRAP_CONTENT,
                com.google.android.flexbox.FlexboxLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 20, 20)
            textView.layoutParams = params

            flexbox.addView(textView)
        }
    }

    private fun addDebugTag(flexbox: com.google.android.flexbox.FlexboxLayout, message: String) {
        val tv = TextView(this)
        tv.text = message
        tv.setTextColor(android.graphics.Color.RED)
        flexbox.addView(tv)
    }

    @SuppressLint("SetTextI18n")
    private fun populateUI(event: EventDto) {
        val titleTv = findViewById<TextView>(R.id.tvEventTitle)
        val timeTv = findViewById<TextView>(R.id.tvEventTime)
        val locationTv = findViewById<TextView>(R.id.tvEventLocation)
        val imageIv = findViewById<ImageView>(R.id.ivEventImage)

        titleTv.text = event.title
        timeTv.text = "Vreme: ${formatDateTime(event.startTime)}"
        locationTv.text = "Lokacija: ${event.location ?: "Nije navedena"}"

//        val BASE_URL = "http://softeng.pmf.kg.ac.rs:10000"
        val BASE_URL = "http://192.168.1.50:5050"


        val finalImageUrl = when {
            event.imageUrl.isNullOrEmpty() -> null
            event.imageUrl.startsWith("http") -> event.imageUrl
            else -> "$BASE_URL${if (event.imageUrl.startsWith("/")) "" else "/"}${event.imageUrl}"
        }
        addInterestsToFlexbox(event.options)

        Glide.with(this)
            .load(finalImageUrl)
            .placeholder(R.drawable.event_placeholder)
            .error(R.drawable.event_placeholder)
            .centerCrop()
            .into(imageIv)

        setupOrganizerUI(event)

        setupAttendeesUI(event)
    }
    private fun formatDateTime(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return "Nema datuma"
        return try {
            val odt = java.time.OffsetDateTime.parse(rawDate)
            val formatter = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy • HH:mm")
            odt.toLocalDateTime().format(formatter)
        } catch (e: Exception) {
            rawDate
        }
    }

//    private fun setupJoinButton(eventId: String) {
//        val btnJoinEvent = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnJoinEvent)
//        val sessionManager = com.example.start.shared.storage.SessionManager(this)
//        val currentUserId = sessionManager.getUserId()
//
//        btnJoinEvent.setOnClickListener {
//            if (currentUserId == null) {
//                Toast.makeText(this, "Morate biti prijavljeni", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            // Vizuelni feedback - onemogući dugme dok se šalje
//            btnJoinEvent.isEnabled = false
//            btnJoinEvent.text = "Slanje..."
//
//            RetrofitInstance.api.joinEvent(eventId).enqueue(object : Callback<Unit> {
//                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
//                    if (response.isSuccessful) {
//                        Toast.makeText(this@EventDetailActivity, "Uspešno ste se prijavili!", Toast.LENGTH_SHORT).show()
//
//                        setResult(RESULT_OK)
//                        finish()
//                    } else {
//                        btnJoinEvent.isEnabled = true
//                        btnJoinEvent.text = getString(R.string.prikljuci_se_dogadjaju)
//                        Toast.makeText(this@EventDetailActivity, "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<Unit>, t: Throwable) {
//                    btnJoinEvent.isEnabled = true
//                    btnJoinEvent.text = getString(R.string.prikljuci_se_dogadjaju)
//                    Toast.makeText(this@EventDetailActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
//                }
//            })
//        }
//    }

    private fun setupActionButton(eventId: String) {
        val btnAction = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnJoinEvent)

        // Podešavanje izgleda na osnovu isJoined
        if (isJoined) {
            btnAction.text = "Napusti događaj"
            btnAction.setBackgroundColor(android.graphics.Color.parseColor("#EF4444")) // Crvena
            btnAction.setIconResource(R.drawable.ic_close)
        } else {
            btnAction.text = getString(R.string.prikljuci_se_dogadjaju)
            btnAction.setBackgroundColor(getColor(R.color.purple_figma))
            btnAction.setIconResource(R.drawable.ic_calendar)
        }

        btnAction.setOnClickListener {
            btnAction.isEnabled = false

            // Odlučujemo koju rutu zovemo
            val call = if (isJoined) {
                RetrofitInstance.api.leaveEvent(eventId)
            } else {
                RetrofitInstance.api.joinEvent(eventId)
            }

            call.enqueue(object : Callback<Unit> {
                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if (response.isSuccessful) {
                        val message = if (isJoined) "Napustili ste događaj" else "Prijavljeni ste!"
                        Toast.makeText(this@EventDetailActivity, message, Toast.LENGTH_SHORT).show()

                        // Javljamo launcherima da urade REFRESH na oba fragmenta
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        btnAction.isEnabled = true
                        Toast.makeText(this@EventDetailActivity, "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    btnAction.isEnabled = true
                    Toast.makeText(this@EventDetailActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    @SuppressLint("SetTextI18n")
    private fun setupAttendeesUI(event: EventDto) {
        val attendeeCountTv = findViewById<TextView>(R.id.tvAttendeeCount)
        val attendeesListLl = findViewById<LinearLayout>(R.id.llAttendeesList)
        val card = findViewById<View>(R.id.attendeesCard)

        attendeesListLl.removeAllViews()

        attendeeCountTv.text = "Učesnici (${event.attendeeCount})"

        if (event.attendees.isNullOrEmpty()) {
            val tvEmpty = TextView(this)
            tvEmpty.text = "Još uvek nema prijavljenih."
            tvEmpty.setTextColor(android.graphics.Color.GRAY)
            attendeesListLl.addView(tvEmpty)
            return
        }

        event.attendees.forEach { attendee ->
            val tvUser = TextView(this)
            tvUser.text = "• ${attendee.firstName} ${attendee.lastName}"
            tvUser.textSize = 16f

            tvUser.setPadding(0, 8, 0, 8)
            tvUser.setTextColor("#4B5563".toColorInt())

            attendeesListLl.addView(tvUser)
        }
    }

    private fun setupOrganizerUI(event: EventDto) {
        val organizerNameTv = findViewById<TextView>(R.id.tvOrganizerName)
        val organizerEmailTv = findViewById<TextView>(R.id.tvOrganizerEmail)
        val card = findViewById<View>(R.id.organizerCard)

        val organizer = event.organizer
        if (organizer != null) {
            card.visibility = View.VISIBLE
            organizerNameTv.text = "${organizer.firstName} ${organizer.lastName}"
            organizerEmailTv.text = organizer.email
        } else {
            card.visibility = View.GONE
        }
    }
}