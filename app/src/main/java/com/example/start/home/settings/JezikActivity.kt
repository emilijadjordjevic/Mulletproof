package com.example.start.home.settings

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import com.example.start.shared.utils.LocaleManager

class JezikActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jezik)
        LocaleManager.applySavedLocale(this)

        val header = findViewById<View>(R.id.headerBlock)
        val back = header.findViewById<View>(R.id.btnBack)
        val title = header.findViewById<TextView>(R.id.titleText)

        title.text = "Jezik"
        back.setOnClickListener { finish() }

        findViewById<View>(R.id.cardSrpski).setOnClickListener {
            // TODO: setuj srpski jezik
        }

        findViewById<View>(R.id.cardEngleski).setOnClickListener {
            // TODO: setuj engleski jezik
        }
    }
}