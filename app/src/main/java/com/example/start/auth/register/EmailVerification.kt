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
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EmailVerification : Fragment(R.layout.fragment_email_verification) {

    private lateinit var emailInput: TextInputEditText
    private lateinit var sendEmailBtn: MaterialButton
    private lateinit var emailLayout: TextInputLayout
    private lateinit var session: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LocaleManager.applySavedLocale(requireContext())

        session = SessionManager(requireContext())

        // Inicijalizacija UI komponenti
        emailInput = view.findViewById(R.id.emailInput)
        sendEmailBtn = view.findViewById(R.id.btnStart)
        emailLayout = view.findViewById(R.id.emailLayout)

        // ISPRAVKA: Listener za kucanje treba da bude OVDE, ne u kliku
        emailInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                emailLayout.error = null
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        sendEmailBtn.setOnClickListener {
            handleEmailSubmission()
        }
    }

    private fun handleEmailSubmission() {
        val emailText = emailInput.text.toString().trim()
        emailLayout.error = null

        if (emailText.isEmpty()) {
            emailLayout.error = getString(R.string.error_field_required)
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
            emailLayout.error = getString(R.string.error_invalid_email)
            return
        }

        val existingUserId = session.getUserId()
        if (!existingUserId.isNullOrEmpty()) {
            checkIfLocked { isLocked ->
                if (isLocked) {
                    Toast.makeText(requireContext(),
                        "Registracija je u toku. Sačekajte da proces čišćenja završi (1 min).",
                        Toast.LENGTH_LONG).show()
                } else {
                    startRegistration(emailText)
                }
            }
        } else {
            startRegistration(emailText)
        }
    }

    // ISPRAVKA: Provera preko Unique Work imena je sigurnija
    private fun checkIfLocked(onResult: (Boolean) -> Unit) {
        val workManager = androidx.work.WorkManager.getInstance(requireContext())

        // Koristimo unikatno ime koje si definisao u Register Activity-ju
        val future = workManager.getWorkInfosForUniqueWork("registration_cleanup")

        future.addListener({
            try {
                val infos = future.get()
                // Proveravamo da li postoji posao koji NIJE završen
                // (ENQUEUED znači da čeka onaj tvoj 1 minut delay)
                val isLocked = infos.any { info ->
                    info.state == androidx.work.WorkInfo.State.ENQUEUED ||
                            info.state == androidx.work.WorkInfo.State.RUNNING ||
                            info.state == androidx.work.WorkInfo.State.BLOCKED
                }

                Log.d("REG_DEBUG", "Status Workera: isLocked = $isLocked, broj poslova = ${infos.size}")

                // Vraćamo rezultat na glavnu nit
                activity?.runOnUiThread { onResult(isLocked) }

            } catch (e: Exception) {
                Log.e("REG_DEBUG", "Greška pri proveri Workera: ${e.message}")
                activity?.runOnUiThread { onResult(false) }
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(requireContext()))
    }

    private fun startRegistration(email: String) {
        sendEmailBtn.isEnabled = false
        sendEmailBtn.text = getString(R.string.sending_email)

        val request = EmailRequest(email)
        val session = SessionManager(requireContext())

        RetrofitInstance.api.startRegistration(request)
            .enqueue(object : Callback<VerifyResponse> {
                override fun onResponse(call: Call<VerifyResponse>, response: Response<VerifyResponse>) {
                    sendEmailBtn.isEnabled = true
                    sendEmailBtn.text = getString(R.string.posalji_link_ponovo)

                    Log.d("REG_LOG", "Uneti mejl: $email")
                    Log.d("REG_LOG", "Mejl u sesiji: ${session.getEmail()}")
                    Log.d("REG_LOG", "Da li je završeno: ${session.isRegistrationFinished()}")

                    if (response.isSuccessful) {
                        // Sve je u redu, mejl je poslat
                        val msg = response.body()?.message ?: "Link za verifikaciju je poslat!"
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    } else if (response.code() == 500) {
                        val savedEmail = session.getEmail()
                        val isFinished = session.isRegistrationFinished()

                        // PRVI SCENARIO: Isti mejl, registracija NIJE završena
                        if (email == savedEmail && !isFinished) {
                            Toast.makeText(requireContext(),
                                "Registracija je započeta. Proverite mejl ili sačekajte par minuta.",
                                Toast.LENGTH_LONG).show()
                        }
                        // DRUGI SCENARIO: Isti mejl, registracija JE završena
                        else if (email == savedEmail && isFinished) {
                            Toast.makeText(requireContext(),
                                "Već imate nalog sa ovim mejlom. Molimo prijavite se.",
                                Toast.LENGTH_LONG).show()
                        }
                        // TREĆI SCENARIO: Drugi mejl (ili prazna sesija), a server kaže 500
                        else {
                            Toast.makeText(requireContext(),
                                "Ovaj mejl je već zauzet od strane drugog korisnika.",
                                Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(requireContext(), "Greška: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                    sendEmailBtn.isEnabled = true
                    sendEmailBtn.text = getString(R.string.posalji_link_ponovo)
                    Toast.makeText(requireContext(), "Mrežna greška: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}