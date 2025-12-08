package com.example.start

import android.os.Bundle
import android.content.Intent
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.JustifyContent
import android.util.Log
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.button.MaterialButton
class TipoviActivity : AppCompatActivity() {
    private lateinit var adapter: AktivnostiAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tipovi_aktivnosti)

        val preskoci = findViewById<TextView>(R.id.tvSkip)

        val sledece = findViewById<MaterialButton>(R.id.btnNext)
        preskoci.setOnClickListener {
            val intent = Intent(this, AkademskaInteresovanjaActivity::class.java)
            startActivity(intent)
        }
        sledece.setOnClickListener {
            if (!adapter.hasSelection()) {
                Toast.makeText(this, "Izaberite barem jednu aktivnost", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            startActivity(Intent(this, AkademskaInteresovanjaActivity::class.java))
        }

        val rv = findViewById<RecyclerView>(R.id.rvActivities)

        rv.layoutManager = GridLayoutManager(this, 3)

        val data = listOf(
            AktivnostiClan("Učenje", R.drawable.ucenje),
            AktivnostiClan("Projekti", R.drawable.projekti),
            AktivnostiClan("Kafa", R.drawable.kaf),
            AktivnostiClan("Bioskop", R.drawable.bioskop),
            AktivnostiClan("Sport", R.drawable.sport),
            AktivnostiClan("Muzika", R.drawable.muzika),
            AktivnostiClan("Shopping", R.drawable.shopping),
            AktivnostiClan("Restoran", R.drawable.restoran),
            AktivnostiClan("Igrice", R.drawable.igrice),
            AktivnostiClan("Drugo", android.R.drawable.ic_menu_more)
        )

        adapter = AktivnostiAdapter(data)
        rv.adapter = adapter
    }
}
