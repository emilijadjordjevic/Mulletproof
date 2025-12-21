package com.example.start.home.settings

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.home.settings.BlokiraniKorisnikActivity
import com.example.start.R
import com.example.start.profile.EditPreferencesActivity


class PodesavanjaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_podesavanja)

        val rv = findViewById<RecyclerView>(R.id.rvSettings)

        val items = listOf(
            SettingItem("Informacije o korisniku", R.drawable.user_icon),
            SettingItem("Korisničke preference", R.drawable.preference_icon),
            SettingItem("Promena lozinke", R.drawable.lock_icon),
            SettingItem("Jezik", R.drawable.language_icon),
            SettingItem("Blokirani korisnici", R.drawable.block_icon),
            SettingItem("Promena statusa", R.drawable.status_icon)
        )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = PodesavanjaAdapter(items) { item ->
            when (item.title) {

                "Korisničke preference" -> {
                    startActivity(
                        Intent(this, EditPreferencesActivity::class.java)
                    )
                }
                "Blokirani korisnici" -> {
                    startActivity(
                        Intent(this, BlokiraniKorisnikActivity::class.java)
                    )
                }
                "Jezik" -> {
                    startActivity(
                        Intent(this, JezikActivity::class.java)
                    )
                }

                "Promena lozinke" -> {
                    startActivity(
                        Intent(this, PromenaLozinkeActivity::class.java)
                    )
                }
                else -> {
                    Toast.makeText(
                        this,
                        "Klik: ${item.title}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        val rvSecondary = findViewById<RecyclerView>(R.id.rvSettingsSecondary)

        val secondaryItems = listOf(
            SettingItem("Tamna tema", R.drawable.dark_theme),
            SettingItem("Notifikacije", R.drawable.notifications),
            SettingItem("O nama", R.drawable.about_us)
        )

        rvSecondary.adapter = PodesavanjaAdapter(secondaryItems) { item ->
            when (item.title) {
                "O nama" -> {
                    startActivity(
                        Intent(this, ONamaActivity::class.java)
                    )
                }
                else -> {
                    Toast.makeText(
                        this,
                        "Klik: ${item.title}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        rvSecondary.layoutManager = LinearLayoutManager(this)
    }
}
