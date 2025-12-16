package com.example.start

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ONamaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_o_nama)

        val header = findViewById<View>(R.id.headerBlock)
        header.findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val btnCopy = findViewById<View>(R.id.btnCopy)

        btnCopy.setOnClickListener {
            copyToClipboard("mulletproof68@gmail.com")
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard =
            getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        val clip = ClipData.newPlainText("email", text)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(this, "Email kopiran u clipboard", Toast.LENGTH_SHORT).show()
    }
}

