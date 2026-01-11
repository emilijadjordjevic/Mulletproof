package com.example.start.auth.register

import android.os.Bundle
import androidx.fragment.app.Fragment // Crucial import for requireContext()


import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.example.start.shared.data_classes.responses.JwtResponse
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.auth.login.LoginDto
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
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


    private lateinit var passwordLayout: TextInputLayout

    private lateinit var passwordConfirmationLayout: TextInputLayout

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
        passwordLayout = view.findViewById(R.id.passwordLayout)
        passwordConfirmationLayout = view.findViewById(R.id.passwordConfirmationLayout)



        if (!token.isNullOrEmpty() && !email.isNullOrEmpty()) {
            emailInput.setText(email)
            emailInput.isEnabled = false
        }

//        if (!receivedEmail.isNullOrEmpty()) {
//            emailInput.setText(receivedEmail)
//            emailInput.isEnabled = false
//        }

        passwordInput.addTextChangedListener(SimpleTextWatcher {
            passwordLayout.error = null
            passwordLayout.isErrorEnabled = false
        })

        passwordConfirmationInput.addTextChangedListener(SimpleTextWatcher {
            passwordConfirmationLayout.error = null
            passwordConfirmationLayout.isErrorEnabled = false
        })

        btn.setOnClickListener {
            validateAndSubmit()
        }

        // ako je pritisnuto back dugme
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Napuštanje registracije")
                    .setMessage("Da li ste sigurni da želite da izađete? Vaš napredak neće biti sačuvan.")
                    .setPositiveButton("Da") { _, _ ->
                        requireActivity().finish() // Isključuje aplikaciju
                    }
                    .setNegativeButton("Ne", null)
                    .show()
            }
        })
    }

    private fun validateAndSubmit() {
        val emailText = emailInput.text.toString()
        val passwordText = passwordInput.text.toString()
        val passwordConfirmationText = passwordConfirmationInput.text.toString()

        passwordLayout.error = null
        passwordConfirmationLayout.error = null

        var isValid = true

        if (passwordText.isEmpty()) {
            passwordLayout.error = getString(R.string.error_field_required)
            isValid = false
        }

        if (passwordConfirmationText.isEmpty()) {
            passwordConfirmationLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else if (passwordText != passwordConfirmationText) {
            passwordConfirmationLayout.error = "Lozinke se ne podudaraju"
            isValid = false
        }

        if (isValid) {
            sendPasswordToBackend(emailText, passwordText)
        }
    }

    private fun sendPasswordToBackend(email: String, password: String) {
        btn.isEnabled = false
        btn.text = "Slanje..."
        val request = LoginDto(email, password)

        RetrofitInstance.api.setPassword(request)
            .enqueue(object : Callback<JwtResponse> {

                override fun onResponse(
                    call: Call<JwtResponse>,
                    response: Response<JwtResponse>
                ) {
                    btn.isEnabled = true
                    btn.text = getString(R.string.nastavak)
                    if (response.isSuccessful) {

//                        Toast.makeText(requireContext(),
//                            "Password set successfully!",
//                            Toast.LENGTH_SHORT).show()

                        // fetch jwt from response
                        val jwt = response.body()?.jwt

                        // put it in sharedPreferences
                        SessionManager(requireContext()).saveToken(jwt!!)
                        SessionManager(requireContext()).saveEmail(email)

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
                    btn.isEnabled = true
                    btn.text = getString(R.string.nastavak)
                    Toast.makeText(requireContext(),
                        "Network error: ${t.message}",
                        Toast.LENGTH_SHORT).show()
                }
            })
    }

    private class SimpleTextWatcher(val onTextChange: () -> Unit) : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { onTextChange() }
        override fun afterTextChanged(s: android.text.Editable?) {}
    }
}