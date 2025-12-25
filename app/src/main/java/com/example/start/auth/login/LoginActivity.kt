package com.example.start.auth.login

import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.ImageView
import android.content.Intent
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import com.example.start.home.homepage.HomeActivity
import com.example.start.shared.data_classes.responses.JwtResponse
import com.example.start.R
import com.example.start.auth.register.Register
import com.example.start.home.homepage.HomeFragment
import com.example.start.home.homepage.HomeProfileActivity
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class LoginActivity : AppCompatActivity() {
    private fun startLogin(email: String, password: String) {

        val request = LoginDto(email, password)


        RetrofitInstance.api.login(request)
            .enqueue(object : Callback<JwtResponse> {

                override fun onResponse(
                    call: Call<JwtResponse>,
                    response: Response<JwtResponse>
                ) {
                    Log.d("API", "Success: ${response.code()}")
                    Log.d("API", "Body: ${response.body()}")

                    if (response.isSuccessful) {
                        val jwt = response.body()?.jwt
                        if (jwt.isNullOrBlank()) {
                            Log.e("API", "JWT is missing in response body: ${response.body()}")
                            Toast.makeText(
                                this@LoginActivity,
                                "JWT missing in response",
                                Toast.LENGTH_LONG
                            ).show()
                            return
                        }
                        SessionManager(this@LoginActivity).saveToken(jwt)
                        val homeIntent = Intent(this@LoginActivity, HomeActivity::class.java)
                        startActivity(homeIntent)
                        this@LoginActivity.finish()

                    } else {
                        when (response.code()) {
                            401 -> Toast.makeText(
                                this@LoginActivity,
                                getString(R.string.error_wrong_credentials),
                                Toast.LENGTH_LONG
                            ).show()

                            400 -> Toast.makeText(
                                this@LoginActivity,
                                getString(R.string.error_invalid_credentials),
                                Toast.LENGTH_LONG
                            ).show()

                            else -> Toast.makeText(
                                this@LoginActivity,
                                getString(R.string.error_generic, response.code()),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                override fun onFailure(call: Call<JwtResponse>, t: Throwable) {
                    Log.e("API", "FAILED REQUEST")
                    Log.e("API", "Message: ${t.message}")
                    Log.e("API", "Cause: ${t.cause}")
                    Log.e("API", "Stacktrace:", t)
                    Toast.makeText(this@LoginActivity, getString(R.string.error_network), Toast.LENGTH_SHORT).show()

                }
            })
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocaleManager.applySavedLocale(this)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val logo = findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(this, R.anim.puls)
        logo.startAnimation(pulseLogo)

        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)

        btnLogin.setOnClickListener {
           startLogin("31-2022@pmf.kg.ac.rs", "ana123")
        }

        val toRegister: TextView = findViewById(R.id.tvRegister)

        toRegister.setOnClickListener {
            val registerIntent = Intent(this, Register::class.java)
            startActivity(registerIntent)
        }

    }
}