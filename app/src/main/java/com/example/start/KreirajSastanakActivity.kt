package com.example.start

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.start.shared.utils.LocaleManager

class KreirajSastanakActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kreiraj_sastanak)
        LocaleManager.applySavedLocale(this)
        val etNaslov = findViewById<EditText>(R.id.etNaslov)
        val etDatum = findViewById<EditText>(R.id.etDatum)
        val etVreme = findViewById<EditText>(R.id.etVreme)
        val etLokacija = findViewById<EditText>(R.id.etLokacija)
        val etOpis = findViewById<EditText>(R.id.etOpis)
        val cbJavni = findViewById<CheckBox>(R.id.cbJavni)
        val btnKreiraj = findViewById<Button>(R.id.btnKreiraj)

        val btnDogadjaj = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnDogadjaj)

        btnDogadjaj.setOnClickListener {
            val intent = Intent(this, KreirajDogadjajActivity::class.java)
            startActivity(intent)

            finish()
        }

        btnKreiraj.setOnClickListener {
            val naslov = etNaslov.text.toString()
            if (naslov.isEmpty()) {
                Toast.makeText(this, "Molimo unesite naslov", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Sastanak kreiran!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}