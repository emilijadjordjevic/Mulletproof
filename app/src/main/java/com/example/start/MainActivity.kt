package com.example.start

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import androidx.cardview.widget.CardView
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import com.example.start.auth.login.LoginActivity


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

        val languageSelector = findViewById<LinearLayout>(R.id.languageSelector)
        val tvLanguage = findViewById<TextView>(R.id.tvLanguage)
        val ivFlag = findViewById<ImageView>(R.id.ivFlag)

        languageSelector.setOnClickListener {
            val popup = PopupMenu(this, languageSelector)
            popup.menuInflater.inflate(R.menu.jezik_selekcija, popup.menu)

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.lang_sr -> {
                        tvLanguage.text = "Srpski"
                        ivFlag.setImageResource(R.drawable.flag_srb)
                        // TODO: setLocale("sr")
                        true
                    }
                    R.id.lang_en -> {
                        tvLanguage.text = "English"
                        ivFlag.setImageResource(R.drawable.flag_uk)
                        // TODO: setLocale("en")
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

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