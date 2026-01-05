package com.example.start

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NotifikacijeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifikacije)

        val rv = findViewById<RecyclerView>(R.id.rvNotifikacije)
        rv.layoutManager = LinearLayoutManager(this)

        // hardkodovano!!
        val testPodaci = listOf(
            Notifikacija(1, "Zahtev za sastanak", "Marko Jovanović želi da zakaže sastanak", "Pre 10 min", "2025-11-29 • 15:00", "Kabinet 204, PMF", NotifType.SASTANAK),
            Notifikacija(2, "Novi javni event", "Ana Nikolić je kreirala novi event: Workshop", "Pre 1h", "2025-12-01 • 17:00", "Amfiteatar B2", NotifType.EVENT),
            Notifikacija(3, "Nova poruka", "Novi komentar u chat-u: Projektni sastanak", "Pre 2h", tip = NotifType.PORUKA)
        )

        val adapter = NotifikacijeAdapter(testPodaci)
        rv.adapter = adapter
    }
}