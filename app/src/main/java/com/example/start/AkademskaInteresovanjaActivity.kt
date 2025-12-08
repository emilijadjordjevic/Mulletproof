package com.example.start

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.JustifyContent
import android.util.Log
import androidx.recyclerview.widget.GridLayoutManager
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton

class AkademskaInteresovanjaActivity : AppCompatActivity(){
    private lateinit var adapter: AktivnostiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_akademska_interesovanja)

        val nazad = findViewById<ImageView>(R.id.btnBack)

        nazad.setOnClickListener {
            finish()
        }
        val preskoci = findViewById<TextView>(R.id.tvSkip)

        val sledece = findViewById<MaterialButton>(R.id.btnNext)
        preskoci.setOnClickListener {
            val intent = Intent(this, StilUcenjaActivity::class.java)
            startActivity(intent)
        }
        sledece.setOnClickListener {
            if (!adapter.hasSelection()) {
                Toast.makeText(this, "Izaberite barem jedno interesovanje", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            startActivity(Intent(this, StilUcenjaActivity::class.java))
        }

        val rv = findViewById<RecyclerView>(R.id.rvActivities)

        rv.layoutManager = GridLayoutManager(this, 3)

        val data = listOf(
            AktivnostiClan("Matematika", R.drawable.ucenje),
            AktivnostiClan("Informatika", R.drawable.projekti),
            AktivnostiClan("Programiranje", R.drawable.kaf),
            AktivnostiClan("Ekonomija", R.drawable.bioskop),
            AktivnostiClan("Medicina", R.drawable.sport),
            AktivnostiClan("Hemija", R.drawable.muzika),
            AktivnostiClan("Prava", R.drawable.shopping),
            AktivnostiClan("Umetnost", R.drawable.restoran),
            AktivnostiClan("Geografija", R.drawable.restoran),
            AktivnostiClan("Fizika", R.drawable.restoran),
            AktivnostiClan("Jezici", R.drawable.restoran),
            AktivnostiClan("Drugo", android.R.drawable.ic_menu_more)
        )
        adapter = AktivnostiAdapter(items = data)
        rv.adapter = adapter
    }
}