package com.example.start.auth.register

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.example.start.R
import com.example.start.shared.services.RegistrationGuardService
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager

class Register : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        startService(Intent(this, RegistrationGuardService::class.java))

        LocaleManager.applySavedLocale(this)
        setContentView(R.layout.activity_register)

        intent?.data?.let { uri ->
            val userId = uri.getQueryParameter("userId")
            val email = uri.getQueryParameter("email")

            if (!userId.isNullOrEmpty()) {
                val session = SessionManager(this)
                session.saveUserId(userId)
                email?.let { session.saveEmail(it) }

                Log.d("REG_DEBUG", "Activity primio Deep Link i sačuvao: userId=$userId")

                // 2. Tek sad pokrećemo servis, jer imamo koga da brišemo
                startService(Intent(this, RegistrationGuardService::class.java))
            }
        }

        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val ime = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.ime())
            view.setPadding(0, 0, 0, ime.bottom)
            insets
        }
        val logo = findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(this, R.anim.puls)
        logo.startAnimation(pulseLogo)

        val navController = findNavController(R.id.nav_host_fragment)
        intent?.data?.let {
            navController.handleDeepLink(intent)
        }
    }
}