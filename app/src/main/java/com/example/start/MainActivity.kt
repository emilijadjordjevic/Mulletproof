package com.example.start

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.start.ui.theme.StartTheme
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import androidx.cardview.widget.CardView
import android.view.animation.AnimationUtils


//  todo - add image upload
//  todo - acitvity_register.xml - style todo's
//  todo - pocetna logo gradient
//  todo - pocetna i login background gradient
//  todo - login: polja i oko za password
//  todo - hint za polja da bude bold
//  todo - outfit font
//  todo - activity kontra gradient
//  todo - activity clan animacija
//  todo - radius na button da bude 12dp
//  todo - change buttons color

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnStart: MaterialButton = findViewById(R.id.btnStart)

        btnStart.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        val logoCard: CardView = findViewById(R.id.logoCard)

        val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.puls)
        logoCard.startAnimation(pulseAnim)
    }
}