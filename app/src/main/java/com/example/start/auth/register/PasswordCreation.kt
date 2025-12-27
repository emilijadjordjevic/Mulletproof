package com.example.start.auth.register

import android.os.Bundle
import androidx.fragment.app.Fragment // Crucial import for requireContext()


import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.start.shared.data_classes.responses.JwtResponse
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.auth.login.LoginDto
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class PasswordCreation : Fragment(R.layout.fragment_password_creation) {


    // TODO effects
    private lateinit var emailInput: TextInputEditText
    private lateinit var btn: MaterialButton
    private lateinit var passwordInput: TextInputEditText
    private lateinit var passwordConfirmationInput: TextInputEditText
    private lateinit var passwordErrorText: TextView
    private var receivedEmail: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LocaleManager.applySavedLocale(requireContext())
        val token = arguments?.getString("token")
        val email = arguments?.getString("email")
        val logo = view.findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(requireContext(), R.anim.puls)
        logo.startAnimation(pulseLogo)

        emailInput = view.findViewById(R.id.emailInput)
        btn = view.findViewById(R.id.continueRegister)
        passwordInput = view.findViewById(R.id.passwordInput)
        passwordConfirmationInput = view.findViewById(R.id.passwordConfirmationInput)
        passwordErrorText = view.findViewById(R.id.passwordError)


        // Now you can call backend or prefill email field
        if (!token.isNullOrEmpty() && !email.isNullOrEmpty()) {
            emailInput.setText(email)
            emailInput.isEnabled = false
        }

//        if (!receivedEmail.isNullOrEmpty()) {
//            emailInput.setText(receivedEmail)
//            emailInput.isEnabled = false
//        }

        btn.setOnClickListener {
            val emailText = emailInput.text.toString()

            // todo password
            val passwordText = passwordInput.text.toString()
            val passwordConfirmationText = passwordConfirmationInput.text.toString()

            if (passwordText.isEmpty() || passwordConfirmationText.isEmpty() || passwordText != passwordConfirmationText) {
                passwordErrorText.visibility = View.VISIBLE
            } else {
                passwordErrorText.visibility = View.GONE

                sendPasswordToBackend(emailText, passwordText)

            }
        }
    }

    private fun sendPasswordToBackend(email: String, password: String) {

        val request = LoginDto(email, password)

        RetrofitInstance.api.setPassword(request)
            .enqueue(object : Callback<JwtResponse> {

                override fun onResponse(
                    call: Call<JwtResponse>,
                    response: Response<JwtResponse>
                ) {
                    if (response.isSuccessful) {

//                        Toast.makeText(requireContext(),
//                            "Password set successfully!",
//                            Toast.LENGTH_SHORT).show()

                        // fetch jwt from response
                        val jwt = response.body()?.jwt

                        // put it in sharedPreferences
                        SessionManager(requireContext()).saveToken(jwt!!)

                        // Navigate to PersonalInfoFragment
                        findNavController().navigate(
                            R.id.action_passwordCreation_to_personalInfo,
                            Bundle().apply {
                                putString("email", email)
                            }
                        )

                    } else {
                        Toast.makeText(requireContext(),
                            "Error: ${response.code()}",
                            Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<JwtResponse>, t: Throwable) {
                    Toast.makeText(requireContext(),
                        "Network error: ${t.message}",
                        Toast.LENGTH_SHORT).show()
                }
            })
    }

}