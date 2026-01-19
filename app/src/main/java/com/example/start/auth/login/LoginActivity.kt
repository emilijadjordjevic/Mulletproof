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
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.shared.data_classes.responses.JwtResponse
import com.example.start.auth.register.Register
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.lifecycle.lifecycleScope
import com.example.start.ForgotPasswordActivity
import kotlinx.coroutines.launch
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await


class LoginActivity : AppCompatActivity() {

    private lateinit var emailLayout: com.google.android.material.textfield.TextInputLayout
    private lateinit var passwordLayout: com.google.android.material.textfield.TextInputLayout

    private fun startLogin(email: String, password: String, btnLogin: MaterialButton) {

        btnLogin.isEnabled = false
        btnLogin.text = "Prijava u toku..."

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
                            Toast.makeText(this@LoginActivity, "JWT missing in response", Toast.LENGTH_LONG).show()
                            return
                        }
                        val session = SessionManager(this@LoginActivity)
                        session.saveToken(jwt)


                        session.saveEmail(email)
                        Log.d("APILogin", "JWT saved, len=${jwt.length}")

                        lifecycleScope.launch {
                            try {
                                val meResp = RetrofitInstance.api.getMe()
                                if (meResp.isSuccessful) {
                                    val me = meResp.body()

                                    val myId = me?.id?.toString().orEmpty()

                                    if (myId.isBlank()) {
                                        Log.e("LOGIN", "getMe() ok but id is null/blank. body=$me")
                                        Toast.makeText(this@LoginActivity, "Profile id missing", Toast.LENGTH_LONG).show()
                                        return@launch
                                    }

                                    session.saveUserId(myId)
                                    Log.d("LOGIN", "Saved userId=$myId")

                                    try {
                                        val fcmToken = FirebaseMessaging.getInstance().token.await()
                                        Log.d("LOGIN", "FCM Token: $fcmToken")

                                        val fcmResp = RetrofitInstance.api.registerFcmToken(mapOf("token" to fcmToken))
                                        if (fcmResp.isSuccessful) {
                                            session.saveFcmToken(fcmToken)
                                            Log.d("LOGIN", "FCM token registered")
                                        } else {
                                            Log.w("LOGIN", "Failed to register FCM token: ${fcmResp.code()}")
                                        }
                                    } catch (e: Exception) {
                                        Log.e("LOGIN", "FCM token error", e)
                                        // Continue anyway - not critical
                                    }
                                    AppRealtime.start(applicationContext)
                                    startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                                    finish()

                                } else {
                                    Log.e("LOGIN", "getMe failed: ${meResp.code()}")
                                    Toast.makeText(this@LoginActivity, "getMe failed: ${meResp.code()}", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Log.e("LOGIN", "getMe exception", e)
                                Toast.makeText(this@LoginActivity, "getMe network error", Toast.LENGTH_LONG).show()
                            }
                        }

                    } else {


                        Log.e("API", "Login error: ${response.code()}")
                        when (response.code()) {
                            404 -> {
                                emailLayout.error = getString(R.string.error_invalid_credentials)
                            }
                            401 -> {
                                passwordLayout.error = getString(R.string.pogresna_lozinka)
                            }
                            else -> {
                                passwordLayout.error = "Greška pri prijavi:"
                            }
                        }
//                        Toast.makeText(this@LoginActivity, "Login error: ${response.code()}", Toast.LENGTH_LONG).show()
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
                    passwordLayout.error = getString(R.string.error_network)

                }
            })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(systemBars.left, systemBars.top, systemBars.right, imeInsets.bottom + systemBars.bottom)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(0, 0, 0, imeInsets.bottom)
            insets
        }
        val logo = findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(this, R.anim.puls)
        logo.startAnimation(pulseLogo)


        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)

        emailLayout = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.emailLayout)
        passwordLayout = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.passwordLayout)
        val etEmail = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etPassword)

        etPassword.transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
        etPassword.typeface = android.graphics.Typeface.DEFAULT_BOLD
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            emailLayout.error = null
            passwordLayout.error = null

            var isValid = true

            if (email.isEmpty()) {
                emailLayout.error =
                    getString(R.string.error_field_required)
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

        }

        val toRegister: TextView = findViewById(R.id.tvRegister)

        toRegister.setOnClickListener {
            val registerIntent = Intent(this, Register::class.java)
            startActivity(registerIntent)
        }

        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        tvForgotPassword.setOnClickListener {
            val forgotPasswordIntent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(forgotPasswordIntent)
        }

    }
}