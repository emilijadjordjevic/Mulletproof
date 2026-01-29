package com.example.start

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import com.example.start.auth.login.LoginActivity
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.ResetPasswordRequest
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetPasswordActivity : AppCompatActivity() {

    private var token: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        val data: Uri? = intent.data
        if (data != null) {
            token = data.getQueryParameter("token")
            Log.d("RESET_DATA", "Token primljen: $token")
        }

        val etNewPassword = findViewById<TextInputEditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<TextInputEditText>(R.id.etConfirmPassword)
        val btnResetPassword = findViewById<MaterialButton>(R.id.btnResetPassword)

        btnResetPassword.setOnClickListener {
            val newPassword = etNewPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (token == null) {
                Toast.makeText(this, "Nevalidan link za resetovanje", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Popunite oba polja", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                Toast.makeText(this, "Lozinke se ne poklapaju", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            sendResetRequest(token!!, newPassword)
        }
    }

    private fun sendResetRequest(token: String, newPw: String) {
        val request = ResetPasswordRequest(token, newPw)

        RetrofitInstance.api.confirmPasswordReset(request).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ResetPasswordActivity, "Lozinka uspešno promenjena!", Toast.LENGTH_LONG).show()
                    val intent = Intent(this@ResetPasswordActivity, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@ResetPasswordActivity, "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@ResetPasswordActivity, "Greška na mreži", Toast.LENGTH_SHORT).show()
            }
        })
    }
}