package com.example.start.auth.register

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.start.shared.data_classes.dtos.EmailRequest
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.responses.VerifyResponse
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EmailVerification : Fragment(R.layout.fragment_email_verification) {

    // TODO effects
    private lateinit var emailInput: TextInputEditText
    private lateinit var sendEmailBtn: MaterialButton
    private lateinit var emailErrorText: TextView



    private fun startRegistration(email: String) {

        val request = EmailRequest(email)


        RetrofitInstance.api.startRegistration(request)
            .enqueue(object : Callback<VerifyResponse> {

                override fun onResponse(
                    call: Call<VerifyResponse>,
                    response: Response<VerifyResponse>
                ) {
                    Log.d("API", "Success: ${response.code()}")
                    Log.d("API", "Body: ${response.body()}")

                    if (response.isSuccessful) {
                        val msg = response.body()?.message ?: "Success"
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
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
        emailInput = view.findViewById(R.id.emailInput)
        sendEmailBtn = view.findViewById(R.id.btnStart)
        emailErrorText = view.findViewById(R.id.emailError)

        sendEmailBtn.setOnClickListener {

            val emailText = emailInput.text.toString()

            if (emailText.isEmpty()) {
                emailErrorText.visibility = View.VISIBLE
            } else {
                emailErrorText.visibility = View.GONE

                startRegistration(emailText)

            }
        }
    }
}