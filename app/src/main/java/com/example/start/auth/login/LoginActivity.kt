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
import androidx.activity.OnBackPressedCallback
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.shared.data_classes.responses.JwtResponse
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
    private fun startLogin(email: String, password: String, btnLogin: MaterialButton) {

        btnLogin.isEnabled = false
        btnLogin.text = getString(R.string.prijava_u_toku)
        val request = LoginDto(email, password)


        RetrofitInstance.api.login(request)
            .enqueue(object : Callback<JwtResponse> {

                override fun onResponse(
                    call: Call<JwtResponse>,
                    response: Response<JwtResponse>
                ) {
                    btnLogin.isEnabled = true
                    btnLogin.text = getString(R.string.prijava)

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
                        btnLogin.isEnabled = true
                        btnLogin.text = getString(R.string.prijava)
                    }
                }

                override fun onFailure(call: Call<JwtResponse>, t: Throwable) {
                    Log.e("API", "FAILED REQUEST")
                    Log.e("API", "Message: ${t.message}")
                    Log.e("API", "Cause: ${t.cause}")
                    Log.e("API", "Stacktrace:", t)
                    Toast.makeText(this@LoginActivity, getString(R.string.error_network), Toast.LENGTH_SHORT).show()

                    btnLogin.isEnabled = true
                    btnLogin.text = getString(R.string.prijava)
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

        val emailLayout = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.emailLayout)
        val passwordLayout = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.passwordLayout)
        val etEmail = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etPassword)


        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            emailLayout.error = null
            passwordLayout.error = null

            var isValid = true

            if (email.isEmpty()) {
                emailLayout.error = getString(R.string.error_field_required) // Napravi ovaj string u strings.xml
                isValid = false
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailLayout.error = getString(R.string.error_invalid_email)
                isValid = false
            }

            // 2. Provera Lozinke
            if (password.isEmpty()) {
                passwordLayout.error = getString(R.string.error_field_required)
                isValid = false
            }

            if (isValid) {
                startLogin(email, password, btnLogin)
            }


           //startLogin("54-2022@pmf.kg.ac.rs", "z")
        }

        val toRegister: TextView = findViewById(R.id.tvRegister)

        toRegister.setOnClickListener {
            val registerIntent = Intent(this, Register::class.java)
            startActivity(registerIntent)
        }

        etEmail.addTextChangedListener(object : android.text.TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                emailLayout.error = null
                emailLayout.isErrorEnabled = false // Ovo uklanja onaj prazan prostor (padding) o kom smo pričali
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // Resetovanje greske za Password dok korisnik kuca
        etPassword.addTextChangedListener(object : android.text.TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                passwordLayout.error = null
                passwordLayout.isErrorEnabled = false
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // ako je pritisnuto back dugme
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

                android.app.AlertDialog.Builder(this@LoginActivity)
                    .setTitle("Povratak nazad")
                    .setMessage("Da li ste sigurni da želite da se vratite?")
                    .setPositiveButton("Da") { _, _ ->

                        isEnabled = false

                        onBackPressedDispatcher.onBackPressed()
                    }
                    .setNegativeButton("Ne", null)
                    .show()
            }
        })

    }

}

