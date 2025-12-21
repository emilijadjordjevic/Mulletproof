package com.example.start.home.settings

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R

class PromenaLozinkeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promena_lozinke)

        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        val etPassword = findViewById<EditText>(R.id.etPassword)
        val toggle = findViewById<ImageView>(R.id.btnToggle)

        setupPasswordToggle(etPassword, toggle)
    }

    private fun setupPasswordToggle(
        editText: EditText,
        toggle: ImageView
    ) {
        var visible = false

        toggle.setOnClickListener {
            visible = !visible

            if (visible) {
                editText.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                toggle.setImageResource(R.drawable.ic_eye)
            } else {
                editText.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                toggle.setImageResource(R.drawable.ic_eye_off)
            }

            editText.setSelection(editText.text.length)
        }
    }
}

