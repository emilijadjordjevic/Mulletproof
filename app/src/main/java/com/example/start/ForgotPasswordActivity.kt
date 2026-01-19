package com.example.start

import android.os.Bundle
import android.widget.ImageView
import android.view.animation.AnimationUtils
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.start.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ForgotPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_forgot_password)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.emailVerificationFragment)) { v, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(0, 0, 0, imeInsets.bottom)
            insets
        }

        // Animacija logotipa kao što imaš i na login-u
        val logo = findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(this, R.anim.puls)
        logo.startAnimation(pulseLogo)

        val btnSend = findViewById<MaterialButton>(R.id.btnStart)
        val emailInput = findViewById<TextInputEditText>(R.id.emailInput)

        btnSend.setOnClickListener {
            val email = emailInput.text.toString().trim()
            if (email.isEmpty()) {
                // Ovde možeš dodati proveru greške
            } else {
                // Ovde dodaješ logiku za slanje linka (API poziv)
            }
        }
    }
}