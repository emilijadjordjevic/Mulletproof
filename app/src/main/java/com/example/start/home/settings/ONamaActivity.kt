package com.example.start.home.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import android.net.Uri
import com.example.start.shared.utils.LocaleManager

class ONamaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_o_nama)

        val header = findViewById<View>(R.id.headerBlock)
        header.findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }
        val btnSendMail = findViewById<View>(R.id.btnSendMail)

        val btnCopy = findViewById<View>(R.id.btnCopy)

        btnSendMail.setOnClickListener {
            openEmail()
        }
        btnCopy.setOnClickListener {
            copyToClipboard("mulletproof68@gmail.com")
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard =
            getSystemService(CLIPBOARD_SERVICE) as ClipboardManager

        val clip = ClipData.newPlainText("email", text)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(this, "Email kopiran u clipboard", Toast.LENGTH_SHORT).show()
    }

    private fun openEmail(){
        val email = "mulletproof68@gmail.com"
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
            putExtra(Intent.EXTRA_SUBJECT, "Kontakt – Mulletproof")
        }

        startActivity(Intent.createChooser(intent, "Pošalji email"))
    }

}

