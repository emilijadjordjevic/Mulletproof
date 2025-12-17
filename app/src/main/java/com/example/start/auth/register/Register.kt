package com.example.start.auth.register

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.example.start.R

class Register : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val navController = findNavController(R.id.nav_host_fragment)
        intent?.data?.let {
            navController.handleDeepLink(intent)
        }
    }
}