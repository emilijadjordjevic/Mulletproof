package com.example.start.auth.register

import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import com.example.start.shared.services.RegistrationGuardService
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
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var passwordConfirmationLayout: TextInputLayout


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LocaleManager.applySavedLocale(requireContext())

        val logo = view.findViewById<ImageView>(R.id.logoImage)
        val pulseLogo = AnimationUtils.loadAnimation(requireContext(), R.anim.puls)
        logo.startAnimation(pulseLogo)


        emailInput = view.findViewById(R.id.emailInput)
        btn = view.findViewById(R.id.continueRegister)
        passwordInput = view.findViewById(R.id.passwordInput)
        passwordConfirmationInput = view.findViewById(R.id.passwordConfirmationInput)
        passwordLayout = view.findViewById(R.id.passwordLayout)
        passwordConfirmationLayout = view.findViewById(R.id.passwordConfirmationLayout)

        val session = SessionManager(requireContext())


        val emailFromArgs = arguments?.getString("email")
        val userIdFromArgs = arguments?.getString("userId")

        // Ako su stigli, upisujemo ih u sesiju (za svaki slučaj ako Activity nije stigao)
        if (!userIdFromArgs.isNullOrEmpty() && !emailFromArgs.isNullOrEmpty()) {
            session.saveUserId(userIdFromArgs)
            session.saveEmail(emailFromArgs)
//            scheduleCleanup(userIdFromArgs)
            session.setRegistrationFinished(false)

            (activity as? Register)?.scheduleRegistrationCleanup(userIdFromArgs)
            Log.d("REG_DEBUG1", "Worker zakazan preko Activity-ja za ID: $userIdFromArgs")
        }



        val finalEmail = emailFromArgs ?: session.getEmail()
        if (!finalEmail.isNullOrEmpty()) {
            emailInput.setText(finalEmail)
            emailInput.isEnabled = false
        }

        btn.setOnClickListener { validateAndSubmit() }


        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                android.app.AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.napustanje_reg))
                    .setMessage(getString(R.string.da_li_ste_sigurni))
                    .setPositiveButton(getString(R.string.da)) { _, _ ->
                        val currentUserId = session.getUserId()

                        Log.d("REG_DEBUG", "Back pritisnut. ID u sesiji: $currentUserId")

                        if (!currentUserId.isNullOrEmpty()) {
                            RetrofitInstance.api.deleteUserById(currentUserId).enqueue(object : Callback<Void> {
                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                                    Log.d("REG_DEBUG", "Delete success: ${response.isSuccessful}")
                                    finishCleanup()
                                }
                                override fun onFailure(call: Call<Void>, t: Throwable) {
                                    Log.e("REG_DEBUG", "Delete failed: ${t.message}")
                                    finishCleanup()
                                }
                            })
                        } else {
                            requireActivity().finish()
                        }
                    }
                    .setNegativeButton(getString(R.string.ne), null)
                    .show()
            }

            private fun finishCleanup() {

//                requireActivity().stopService(Intent(requireActivity(), RegistrationGuardService::class.java))
                val userId = session.getUserId()
                if (userId != null) {
                    androidx.work.WorkManager.getInstance(requireContext()).cancelUniqueWork("registration_cleanup")
                }
//                session.logout()
                requireActivity().finish()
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
            passwordConfirmationLayout.error = getString(R.string.lozinke_se_ne_poklapaju)
            isValid = false
        }

        if (isValid) {
            sendPasswordToBackend(emailText, passwordText)
        }
    }

    private fun sendPasswordToBackend(email: String, password: String) {
        btn.isEnabled = false
        btn.text = getString(R.string.slanje)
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

    private fun scheduleCleanup(userId: String) {
        val data = androidx.work.workDataOf("USER_ID" to userId)

        val cleanupRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.start.shared.services.CleanupWorker>()
            .setInitialDelay(15, java.util.concurrent.TimeUnit.MINUTES)
            .addTag("reg_cleanup_$userId")
            .setInputData(data)
            .build()

        androidx.work.WorkManager.getInstance(requireContext()).enqueueUniqueWork(
            "registration_cleanup",
            androidx.work.ExistingWorkPolicy.KEEP, // Zadrži postojeći ako već teče tajmer
            cleanupRequest
        )
        Log.d("REG_DEBUG", "WorkManager zakazan za korisnika: $userId")
    }


    private class SimpleTextWatcher(val onTextChange: () -> Unit) : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { onTextChange() }
        override fun afterTextChanged(s: android.text.Editable?) {}
    }
}