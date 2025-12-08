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
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.button.MaterialButton

class StilUcenjaActivity : AppCompatActivity() {
    private lateinit var adapter: AktivnostiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stil_ucenja)

        val nazad = findViewById<ImageView>(R.id.btnBack)

        nazad.setOnClickListener {
            finish()
        }
        val preskoci = findViewById<TextView>(R.id.tvSkip)

        val sledece = findViewById<MaterialButton>(R.id.btnNext)
        preskoci.setOnClickListener {
            val intent = Intent(this, PodesavanjaActivity::class.java)
            startActivity(intent)
        }
        sledece.setOnClickListener {
            if (!adapter.hasSelection()) {
                Toast.makeText(this, "Izaberite barem jedan stil učenja/druženja", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            startActivity(Intent(this, PodesavanjaActivity::class.java))
        }

        val rv = findViewById<RecyclerView>(R.id.rvActivities)

        rv.layoutManager = GridLayoutManager(this, 3)

        val data = listOf(
            AktivnostiClan("Mala grupa", R.drawable.ucenje),
            AktivnostiClan("Veća grupa", R.drawable.projekti),
            AktivnostiClan("Online", R.drawable.kaf),
            AktivnostiClan("Uživo", R.drawable.bioskop),
            AktivnostiClan("1 na 1", R.drawable.sport),
            AktivnostiClan("Tim", R.drawable.muzika),
            AktivnostiClan("Hibridno", R.drawable.shopping),
            AktivnostiClan("Radionica", R.drawable.restoran),
            AktivnostiClan("Drugo", android.R.drawable.ic_menu_more)
        )
        adapter = AktivnostiAdapter(items = data)
        rv.adapter = adapter
    }
}