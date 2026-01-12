package com.example.start

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import androidx.cardview.widget.CardView
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import com.example.start.auth.login.LoginActivity
import com.example.start.home.homepage.HomeActivity
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager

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
    private fun updateLanguageUI() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val lang = prefs.getString("app_language", "sr")

        val tvLanguage = findViewById<TextView>(R.id.tvLanguage)
        val ivFlag = findViewById<ImageView>(R.id.ivFlag)

        if (lang == "en") {
            tvLanguage.setText(R.string.lang_en)
            ivFlag.setImageResource(R.drawable.flag_uk)
        } else {
            tvLanguage.setText(R.string.lang_sr)
            ivFlag.setImageResource(R.drawable.flag_srb)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LocaleManager.applySavedLocale(this)

        setContentView(R.layout.activity_main)
        updateLanguageUI()

        val languageSelector = findViewById<LinearLayout>(R.id.languageSelector)


        languageSelector.setOnClickListener {
            val popup = PopupMenu(this, languageSelector)
            popup.menuInflater.inflate(R.menu.jezik_selekcija, popup.menu)

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.lang_sr -> {
                        LocaleManager.setLocale(this, "sr")
                        recreate()
                        true
                    }
                    R.id.lang_en -> {
                        LocaleManager.setLocale(this, "en")
                        recreate()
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
            finish()
        }

        val logoCard: CardView = findViewById(R.id.logoCard)

        val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.puls)
        logoCard.startAnimation(pulseAnim)


        // ako je ulogovan, posalji ga na home
        val sessionManager = SessionManager(this)
        val token = sessionManager.getToken()

        Log.d("APILogina", "JWT=${token?.length}")

        if (!token.isNullOrEmpty()) {
            // Only auto-redirect if they are already logged in
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
//        finish()
    }
}