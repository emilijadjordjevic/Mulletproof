package com.example.start.auth.register

import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.example.start.R
import com.example.start.shared.utils.LocaleManager

class Register : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleManager.applySavedLocale(this)
        setContentView(R.layout.activity_register)

        val logo = findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(this, R.anim.puls)
        logo.startAnimation(pulseLogo)

        val navController = findNavController(R.id.nav_host_fragment)
        intent?.data?.let {
            navController.handleDeepLink(intent)
        }
    }
}