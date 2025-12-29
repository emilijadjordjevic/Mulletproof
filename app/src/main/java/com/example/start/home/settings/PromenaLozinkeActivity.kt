package com.example.start.home.settings

import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.ViewModel
import com.example.start.shared.utils.LocaleManager

class PromenaLozinkeActivity : AppCompatActivity() {

    private val viewModel: ChangePasswordViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promena_lozinke)
        LocaleManager.applySavedLocale(this)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val oldBlock = findViewById<View>(R.id.includeOldPassword)
        val newBlock = findViewById<View>(R.id.includeNewPassword)
        val confirmBlock = findViewById<View>(R.id.includeConfirmPassword)

        val etOld = oldBlock.findViewById<EditText>(R.id.etPassword)
        val etNew = newBlock.findViewById<EditText>(R.id.etPassword)
        val etConfirm = confirmBlock.findViewById<EditText>(R.id.etPassword)

        val toggleNew = newBlock.findViewById<ImageView>(R.id.btnToggle)
        setupPasswordToggle(etNew, toggleNew)

        findViewById<View>(R.id.btnSave).setOnClickListener {
            val oldPass = etOld.text.toString()
            val newPass = etNew.text.toString()
            val confirm = etConfirm.text.toString()

            Log.d("apilogin", oldPass)

            if (newPass != confirm) {
                Toast.makeText(this, "Lozinke se ne poklapaju", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.changePassword(oldPass, newPass)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launchWhenStarted {
            viewModel.success.collect {
                if (it == true) {
                    Toast.makeText(this@PromenaLozinkeActivity, "Lozinka promenjena", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.error.collect {
                it?.let {
                    Toast.makeText(this@PromenaLozinkeActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupPasswordToggle(editText: EditText, toggle: ImageView) {
        var visible = false
        toggle.setOnClickListener {
            visible = !visible
            editText.inputType =
                if (visible)
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                else
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

            toggle.setImageResource(
                if (visible) R.drawable.ic_eye else R.drawable.ic_eye_off
            )

            editText.setSelection(editText.text.length)
        }
    }
}


