package com.example.start.home.settings

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.settings.adapters.BlokiraniKorisnikAdapter
import com.example.start.shared.data_classes.dtos.BlokiraniKorisnik

class BlokiraniKorisnikActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_block_korisnici)

        val header = findViewById<View>(R.id.headerInclude)
        val btnBack = header.findViewById<View>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        val rv = findViewById<RecyclerView>(R.id.usersRecyclerView)

        rv.layoutManager = LinearLayoutManager(this)

        val data = listOf(
            BlokiraniKorisnik(
                "Marko Jovanović",
                "2. godina",
                "Elektrotehnički fakultet",
                "Beograd"
            ),
            BlokiraniKorisnik(
                "Jelena Nikolić",
                "4. godina",
                "Filozofski fakultet",
                "Niš"
            ),
            BlokiraniKorisnik(
                "Stefan Petrov",
                "1. godina",
                "Medicinski fakultet",
                "Novi Sad"
            )
        )

        rv.adapter = BlokiraniKorisnikAdapter(data) { korisnik ->
            Toast.makeText(
                this,
                "Odblokiran: ${korisnik.imePrezime}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}