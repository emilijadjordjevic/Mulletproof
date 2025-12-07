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


class AkademskaInteresovanjaActivity : AppCompatActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tipovi_aktivnosti)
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

        rv.adapter = AktivnostiAdapter(data)
    }
}