package com.example.start

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity


class Register : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val emailVerificationFragment = EmailVerification()

//        val emailVerificationFragment = PersonalInfo()

        supportFragmentManager.beginTransaction().apply {
            replace(R.id.flFragment, emailVerificationFragment)
            commit()
        }

    }
}