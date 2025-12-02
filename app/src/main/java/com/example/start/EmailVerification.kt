package com.example.start

import android.os.Bundle
import androidx.fragment.app.Fragment // Crucial import for requireContext()

import android.view.View
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText


class EmailVerification : Fragment(R.layout.fragment_email_verification) {

    // TODO effects
    private lateinit var emailInput: TextInputEditText
    private lateinit var sendEmailBtn: MaterialButton
    private lateinit var emailErrorText: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        emailInput = view.findViewById(R.id.emailInput)
        sendEmailBtn = view.findViewById(R.id.btnStart)
        emailErrorText = view.findViewById(R.id.emailError)

        sendEmailBtn.setOnClickListener {
            val emailText = emailInput.text.toString()

            if (emailText.isEmpty()) {
                emailErrorText.visibility = View.VISIBLE
            } else {
                emailErrorText.visibility = View.GONE
                // Toast.makeText(requireContext(), "Krećemo!", Toast.LENGTH_SHORT).show()

                val bundle = Bundle().apply {
                    putString("ARG_EMAIL", emailText)
                }

                val fragmentManager = requireActivity().supportFragmentManager
                val nextFragment = PasswordCreation()

                nextFragment.arguments = bundle

                fragmentManager.beginTransaction().apply {
                    replace(R.id.flFragment, nextFragment)
                    addToBackStack(null)
                    commit()
                }

            }
        }

    }
}