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
import kotlinx.coroutines.launch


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
                        Toast.makeText(this@LoginActivity, "Login error: ${response.code()}", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<JwtResponse>, t: Throwable) {
                    Log.e("API", "FAILED REQUEST")
                    Log.e("API", "Message: ${t.message}")
                    Log.e("API", "Cause: ${t.cause}")
                    Log.e("API", "Stacktrace:", t)
                    //Toast.maketext(this@LoginActivity, "Failed: ${t.message}", Toast.LENGTH_SHORT).show()

                }
            })
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

        //ovde promeniti da ne vodi na klik do Tipova
        btnLogin.setOnClickListener {
            //val intent = Intent(this, TipoviActivity::class.java)
            //startActivity(intent)
            startLogin("31-2022@pmf.kg.ac.rs", "ana123")



        }

        val toRegister: TextView = findViewById(R.id.tvRegister)

        toRegister.setOnClickListener {
            val registerIntent = Intent(this, Register::class.java)
            startActivity(registerIntent)
        }

    }
}