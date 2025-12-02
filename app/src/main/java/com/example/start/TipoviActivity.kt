package com.example.start

import android.os.Bundle
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.start.ui.theme.StartTheme
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import androidx.cardview.widget.CardView
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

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