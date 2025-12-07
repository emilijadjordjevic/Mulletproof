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
class StilUcenjaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tipovi_aktivnosti)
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

        rv.adapter = AktivnostiAdapter(data)
    }
}