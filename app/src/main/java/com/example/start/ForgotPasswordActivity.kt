package com.example.start

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.view.animation.AnimationUtils
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.start.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import android.widget.Toast
import com.example.start.shared.api.ApiInterface
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.utils.LocaleManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val scrollView = findViewById<ScrollView>(R.id.skrol)
        val emailLayout = findViewById<View>(R.id.emailLayout)

        // 1. Jedini listener koji ti treba za tastaturu i status bar
        ViewCompat.setOnApplyWindowInsetsListener(scrollView) { v, insets ->
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val system = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Podešavamo padding tako da tastatura ne prekrije sadržaj
            v.setPadding(system.left, system.top, system.right, ime.bottom)

            // Ako tastatura izađe, automatski skroluj do polja za mejl
            if (insets.isVisible(WindowInsetsCompat.Type.ime())) {
                scrollView.post {
                    scrollView.smoothScrollTo(0, emailLayout.top)
                }
            }
            insets
        }

        val logo = findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(this, R.anim.puls)
        logo.startAnimation(pulseLogo)

        val btnSend = findViewById<MaterialButton>(R.id.btnStart)
        val emailInput = findViewById<TextInputEditText>(R.id.emailInput)

        btnSend.setOnClickListener {
            val email = emailInput.text.toString().trim()

            if (email.isEmpty()) {
                emailInput.error = "Unesite akademski mejl"
                return@setOnClickListener
            }

            val request = PasswordResetRequest(email)

            RetrofitInstance.api.requestPasswordReset(request).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@ForgotPasswordActivity, "Proverite vaš mejl!", Toast.LENGTH_LONG).show()

                        // val intent = Intent(this@ForgotPasswordActivity, ConfirmResetActivity::class.java)
                        // startActivity(intent)
                    } else {
                        val errorMsg = "Greška: ${response.code()}"
                        findViewById<TextView>(R.id.emailError).apply {
                            text = "Korisnik sa ovim mejlom nije pronađen."
                            visibility = android.view.View.VISIBLE
                        }
                        android.util.Log.e("API_ERROR", errorMsg)
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    android.util.Log.e("NETWORK_ERROR", t.message ?: "Unknown error")
                    Toast.makeText(this@ForgotPasswordActivity, "Server nije dostupan", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun sendResetEmail(email: String) {
        val request = PasswordResetRequest(email)

        RetrofitInstance.api.requestPasswordReset(request).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ForgotPasswordActivity, "Link za reset je poslat na vaš mejl!", Toast.LENGTH_LONG).show()

                } else {
                    Toast.makeText(this@ForgotPasswordActivity, "Greška: Korisnik nije pronađen", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@ForgotPasswordActivity, "Greška u mreži: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}