package com.example.start

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.ContextThemeWrapper // DODATO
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
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import com.example.start.R
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotifPermissionIfNeeded()

        val sessionManager = SessionManager(this)
        val token = sessionManager.getToken()
        if (!token.isNullOrEmpty()) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }
        LocaleManager.applySavedLocale(this)
        setContentView(R.layout.activity_main)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
        }

        updateLanguageUI()

        val languageSelector = findViewById<LinearLayout>(R.id.languageSelector)
        languageSelector.setOnClickListener { view ->
            val wrapper = ContextThemeWrapper(this, androidx.appcompat.R.style.Theme_AppCompat_Light)
            val popup = PopupMenu(wrapper, view)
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
    }

    private fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
    }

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
}