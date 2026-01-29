package com.example.start.home.settings

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.shared.utils.LocaleManager
import androidx.core.graphics.toColorInt

class JezikActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Primeni pre setContentView
        LocaleManager.applySavedLocale(this)
        setContentView(R.layout.activity_jezik)

        val header = findViewById<View>(R.id.headerBlock)
        val back = header.findViewById<View>(R.id.btnBack)
        val title = header.findViewById<TextView>(R.id.titleText)

        title.text = getString(R.string.jezik)
        back.setOnClickListener { finish() }

        updateUI()

        findViewById<View>(R.id.cardSrpski).setOnClickListener {
            promeniJezik("sr")
        }

        findViewById<View>(R.id.cardEngleski).setOnClickListener {
            promeniJezik("en")
        }
    }

    private fun promeniJezik(izaberi: String) {
        if (izaberi == LocaleManager.getSavedLanguage(this)) return

        LocaleManager.setLocale(this, izaberi)
        val poruka = if (izaberi == "sr") "Jezik je promenjen na srpski!" else "Language changed to English!"
        Toast.makeText(applicationContext, poruka, Toast.LENGTH_SHORT).show()
        // RESTART: Ovo ubija staru instancu aplikacije i pokreće novu sa novim jezikom
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun updateUI() {
        val currentLang = LocaleManager.getSavedLanguage(this)

        val checkSr = findViewById<View>(R.id.checkSrpski)
        val checkEn = findViewById<View>(R.id.checkEngleski)
        val cardSr = findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardSrpski)
        val cardEn = findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardEngleski)

        val tvSr = findViewById<TextView>(R.id.tvSrpski)
        val tvEn = findViewById<TextView>(R.id.tvEngleski)

        val purpleColor = resources.getColor(R.color.purple_figma, theme)
        val defaultColor = "#333333".toColorInt()

        val outfitBold = androidx.core.content.res.ResourcesCompat.getFont(this, R.font.outfitbold)
        val outfitRegular = androidx.core.content.res.ResourcesCompat.getFont(this, R.font.outfitregular)

        if (currentLang == "sr") {
            checkSr.visibility = View.VISIBLE
            checkEn.visibility = View.GONE

            cardSr.strokeWidth = dpToPx(2)
            cardSr.strokeColor = purpleColor
            tvSr.setTextColor(purpleColor)
            tvSr.typeface = outfitBold

            cardEn.strokeWidth = 0
            tvEn.setTextColor(defaultColor)
            tvEn.typeface = outfitRegular
        } else {
            // ENGLESKI AKTIVAN
            checkSr.visibility = View.GONE
            checkEn.visibility = View.VISIBLE

            cardEn.strokeWidth = dpToPx(2)
            cardEn.strokeColor = purpleColor
            tvEn.setTextColor(purpleColor)
            tvEn.typeface = outfitBold

            cardSr.strokeWidth = 0
            tvSr.setTextColor(defaultColor)
            tvSr.typeface = outfitRegular
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}