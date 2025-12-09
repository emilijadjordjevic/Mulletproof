package com.example.start

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController


class Register : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val navController = findNavController(R.id.nav_host_fragment)
        intent?.data?.let {
            navController.handleDeepLink(intent)
        }


//        val navController = supportFragmentManager
//            .findFragmentById(R.id.nav_host_fragment)!!
//            .findNavController()
//
//        // Handle deep link if activity opened via intent
//        if (intent != null && intent.data != null) {
//            navController.handleDeepLink(intent)
//        }


        val emailVerificationFragment = EmailVerification()

//        val emailVerificationFragment = PersonalInfo()

//        intent?.data?.let { uri ->
//            findNavController(R.id.nav_host_fragment).handleDeepLink(intent)
//        }

//        supportFragmentManager.beginTransaction().apply {
//            replace(R.id.flFragment, emailVerificationFragment)
//            commit()
//        }

    }
}