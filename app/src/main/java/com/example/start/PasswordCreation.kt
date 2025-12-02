package com.example.start

import android.os.Bundle
import androidx.fragment.app.Fragment // Crucial import for requireContext()


import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText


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

        emailInput = view.findViewById(R.id.emailInput)
        btn = view.findViewById(R.id.continueRegister)
        passwordInput = view.findViewById(R.id.passwordInput)
        passwordConfirmationInput = view.findViewById(R.id.passwordConfirmationInput)
        passwordErrorText = view.findViewById(R.id.passwordError)

        if (!receivedEmail.isNullOrEmpty()) {
            emailInput.setText(receivedEmail)
            emailInput.isEnabled = false
        }

        btn.setOnClickListener {
            val emailText = emailInput.text.toString()

            // todo password
            val passwordText = passwordInput.text.toString()
            val passwordConfirmationText = passwordConfirmationInput.text.toString()

            if (passwordText.isEmpty() || passwordConfirmationText.isEmpty() || passwordText != passwordConfirmationText) {
                passwordErrorText.visibility = View.VISIBLE
            } else {
                passwordErrorText.visibility = View.GONE

                val bundle = Bundle().apply {
                    putString("ARG_EMAIL", emailText)
                    putString("ARG_PASSWORD", passwordText)
                }

                val fragmentManager = requireActivity().supportFragmentManager
                val nextFragment = PersonalInfo()

                nextFragment.arguments = bundle

                fragmentManager.beginTransaction().apply {
                    replace(R.id.flFragment, nextFragment)
                    addToBackStack(null)
                    commit()
                }
            }


        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            receivedEmail = it.getString("ARG_EMAIL")
        }
    }
}