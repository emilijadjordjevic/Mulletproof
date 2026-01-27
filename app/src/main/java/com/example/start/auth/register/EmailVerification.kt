package com.example.start.auth.register

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.example.start.shared.data_classes.dtos.EmailRequest
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.responses.VerifyResponse
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EmailVerification : Fragment(R.layout.fragment_email_verification) {

    // TODO effects
    private lateinit var emailInput: TextInputEditText
    private lateinit var sendEmailBtn: MaterialButton
    private lateinit var emailErrorText: TextView
    private lateinit var emailLayout: TextInputLayout


    private fun startRegistration(email: String) {

        sendEmailBtn.isEnabled = false
        sendEmailBtn.text = getString(R.string.sending_email)
        val request = EmailRequest(email)


        RetrofitInstance.api.startRegistration(request)
            .enqueue(object : Callback<VerifyResponse> {

                override fun onResponse(
                    call: Call<VerifyResponse>,
                    response: Response<VerifyResponse>
                ) {
                    // ako je pritisnuto back dugme (todo nakon slanja verifikacije da link sa mejla vise ne vazi)
                    requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
                        override fun handleOnBackPressed() {

                            android.app.AlertDialog.Builder(requireContext())
                                .setTitle("Napuštanje registracije")
                                .setMessage("Da li ste sigurni da želite da izađete? Vaš napredak neće biti sačuvan.")
                                .setPositiveButton("Da") { _, _ ->
                                    requireActivity().finish() // Iskljucuje aplikaciju ili todo vrati na login page
                                }
                                .setNegativeButton("Ne", null)
                                .show()
                        }
                    })

                    Log.d("API", "Success: ${response.code()}")
                    Log.d("API", "Body: ${response.body()}")
                    sendEmailBtn.isEnabled = true
                    sendEmailBtn.text = getString(R.string.posalji_link_ponovo)

                    if (response.isSuccessful) {
                        val msg = response.body()?.message ?: "Success"
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                    sendEmailBtn.isEnabled = true
                    sendEmailBtn.text = getString(R.string.posalji_link_ponovo)
                    Log.e("API", "FAILED REQUEST")
                    Log.e("API", "Message: ${t.message}")
                    Log.e("API", "Cause: ${t.cause}")
                    Log.e("API", "Stacktrace:", t)
                    Toast.makeText(requireContext(), "Failed: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LocaleManager.applySavedLocale(requireContext())

        val logo = view.findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(requireContext(), R.anim.puls)
        logo.startAnimation(pulseLogo)

        emailInput = view.findViewById(R.id.emailInput)
        sendEmailBtn = view.findViewById(R.id.btnStart)
        emailErrorText = view.findViewById(R.id.emailError)
        emailLayout = view.findViewById(R.id.emailLayout)

        sendEmailBtn.setOnClickListener {

            val emailText = emailInput.text.toString()

            emailLayout.error = null

            if (emailText.isEmpty()) {
                emailLayout.error = getString(R.string.error_field_required)
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
                emailLayout.error = getString(R.string.error_invalid_email)
            } else {
                // Ako je sve u redu, pošalji zahtev
                startRegistration(emailText)
            }
        }

        emailInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                emailLayout.error = null // Briše grešku dok korisnik ispravlja unos
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {}
        })


    }
}