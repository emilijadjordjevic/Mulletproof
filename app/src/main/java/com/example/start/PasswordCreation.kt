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
    private lateinit var sendEmailBtn: MaterialButton
    private lateinit var emailErrorText: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Initialize the views using the 'view' parameter
        // The 'view' here is the root view of your inflated fragment layout.
        emailInput = view.findViewById(R.id.emailInput)
        sendEmailBtn = view.findViewById(R.id.btnStart)
        emailErrorText = view.findViewById(R.id.emailError)

        // 2. Set up the click listener
        sendEmailBtn.setOnClickListener {
            val emailText = emailInput.text.toString()

            if (emailText.isEmpty()) {
                // To set visibility, use View.VISIBLE, View.INVISIBLE, or View.GONE
                emailErrorText.visibility = View.VISIBLE
            } else {
                emailErrorText.visibility = View.GONE
                // Use requireContext() or context for the Toast
                Toast.makeText(requireContext(), "Krećemo!", Toast.LENGTH_SHORT).show()
                // TODO: Start the actual email verification process here (e.g., API call)
            }
        }
        
    }
}