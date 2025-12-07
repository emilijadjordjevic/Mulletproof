package com.example.start

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.JustifyContent
import android.util.Log
import androidx.recyclerview.widget.GridLayoutManager
class TipoviActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tipovi_aktivnosti)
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

        rv.adapter = AktivnostiAdapter(data)
    }
}
