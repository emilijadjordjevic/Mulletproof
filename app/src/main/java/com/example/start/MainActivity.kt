package com.example.start

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import androidx.cardview.widget.CardView
import android.view.animation.AnimationUtils

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnStart: MaterialButton = findViewById(R.id.btnStart)

//      ovde je stavljeno ovo da izbaci Krecemo cisto da bi nesto radilo na klik
        btnStart.setOnClickListener {

//            Toast.makeText(this, "Krećemo!", Toast.LENGTH_SHORT).show()



//          ovde ce biti login kad mergujemo
            Intent(this, Register::class.java).also {
                startActivity(it)
            }
        }

        val logoCard: CardView = findViewById(R.id.logoCard)

        val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.puls)
        logoCard.startAnimation(pulseAnim)
    }
}