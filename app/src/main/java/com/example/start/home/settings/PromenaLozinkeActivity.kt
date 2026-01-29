package com.example.start.home.settings

import android.os.Bundle
import android.text.InputType
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.start.shared.utils.LocaleManager

class PromenaLozinkeActivity : AppCompatActivity() {

    private val viewModel: ChangePasswordViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promena_lozinke)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitConfirmationDialog()
            }
        })
        LocaleManager.applySavedLocale(this)

        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            showExitConfirmationDialog()
        }

        val oldBlock = findViewById<View>(R.id.includeOldPassword)
        val newBlock = findViewById<View>(R.id.includeNewPassword)
        val confirmBlock = findViewById<View>(R.id.includeConfirmPassword)

        val etOld = oldBlock.findViewById<EditText>(R.id.etPassword).apply {
            hint = getString(R.string.unesite_trenutnu_lozinku)
        }
        val etNew = newBlock.findViewById<EditText>(R.id.etPassword).apply {
            hint = getString(R.string.unesite_novu_lozinku)
        }
        val etConfirm = confirmBlock.findViewById<EditText>(R.id.etPassword).apply {
            hint = getString(R.string.potvrdite_novu_lozinku)
        }

        setupPasswordToggle(etOld, oldBlock.findViewById(R.id.btnToggle))
        setupPasswordToggle(etNew, newBlock.findViewById(R.id.btnToggle))
        setupPasswordToggle(etConfirm, confirmBlock.findViewById(R.id.btnToggle))

        findViewById<View>(R.id.btnSave).setOnClickListener {
            val oldPass = etOld.text.toString().trim()
            val newPass = etNew.text.toString().trim()
            val confirm = etConfirm.text.toString().trim()

            if (oldPass.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, getString(R.string.popunite_sva_polja), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass != confirm) {
                Toast.makeText(this, getString(R.string.lozinke_se_ne_poklapaju), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.changePassword(oldPass, newPass)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launchWhenStarted {
            viewModel.success.collect { success ->
                if (success == true) {
                    Toast.makeText(this@PromenaLozinkeActivity, getString(R.string.lozinka_promenjena), Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.error.collect { errorMessage ->
                errorMessage?.let {
                    Toast.makeText(this@PromenaLozinkeActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupPasswordToggle(editText: EditText, toggle: ImageView) {
        var isVisible = false
        toggle.setOnClickListener {
            isVisible = !isVisible

            if (isVisible) {
                editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
                toggle.setImageResource(R.drawable.ic_eye)
            } else {
                editText.transformationMethod = PasswordTransformationMethod.getInstance()
                toggle.setImageResource(R.drawable.ic_eye_off)
            }

            editText.setSelection(editText.text.length)
        }
    }
    private fun showExitConfirmationDialog() {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.napusti_stranicu)
            .setMessage(R.string.siguran)
            .setPositiveButton(R.string.izadji) { _, _ ->
                finish()
            }
            .setNegativeButton(R.string.otkazi, null)
            .show()
    }
}