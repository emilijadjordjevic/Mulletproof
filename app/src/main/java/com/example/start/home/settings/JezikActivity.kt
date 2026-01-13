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

    private fun promeniJezik(izaberi:String){
        LocaleManager.saveLocale(this, izaberi)
        LocaleManager.applySavedLocale(this)

        updateUI()

        recreate()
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
        val defaultColor = android.graphics.Color.parseColor("#333333")

        if (currentLang == "sr") {
            // SRPSKI SELEKTOVAN
            checkSr.visibility = View.VISIBLE
            checkEn.visibility = View.GONE

            // Postavljamo okvir i boju teksta, font ne diramo
            cardSr.strokeWidth = dpToPx(2)
            cardSr.strokeColor = purpleColor
            tvSr.setTextColor(purpleColor)

            // Resetujemo engleski na sivo
            cardEn.strokeWidth = 0
            tvEn.setTextColor(defaultColor)
        } else {
            // ENGLESKI SELEKTOVAN
            checkSr.visibility = View.GONE
            checkEn.visibility = View.VISIBLE

            // Postavljamo okvir i boju teksta, font ne diramo
            cardEn.strokeWidth = dpToPx(2)
            cardEn.strokeColor = purpleColor
            tvEn.setTextColor(purpleColor)

            // Resetujemo srpski na sivo
            cardSr.strokeWidth = 0
            tvSr.setTextColor(defaultColor)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

}