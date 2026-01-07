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

    private fun updateUI(){
        val currentLang = LocaleManager.getSavedLanguage(this)

        val checkSr = findViewById<View>(R.id.checkSrpski)
        val checkEn = findViewById<View>(R.id.checkEngleski)
        val cardSr = findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardSrpski)
        val cardEn = findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardEngleski)

        if (currentLang == "sr") {
            checkSr.visibility = View.VISIBLE
            checkEn.visibility = View.GONE
            //ovo boji okvir selektovanog jezika
            cardSr.strokeWidth = dpToPx(2)
            cardEn.strokeWidth = 0
        } else {
            checkSr.visibility = View.GONE
            checkEn.visibility = View.VISIBLE
            cardEn.strokeWidth = dpToPx(2)
            cardSr.strokeWidth = 0
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

}