package com.example.start.home.settings

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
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
        val currentLang = LocaleManager.getSavedLanguage(this)

        // Ako je kliknuto na već aktivan jezik, ne radi ništa
        if (izaberi == currentLang) return

        // 1. Promeni jezik u celoj aplikaciji
        LocaleManager.setLocale(this, izaberi)

        // 2. Javi sistemu da je došlo do promene (opciono, ali dobro za UX)
        setResult(RESULT_OK)

        // 3. Recreate osvežava samo ovaj ekran trenutno
        recreate()

        // SAVET: Ako želiš da se i HomeActivity odmah osveži u pozadini,
        // ovde bi mogao ići onaj "agresivni" restart, ali probali smo bez njega.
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