package com.example.start.home.meetings

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.start.R
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton

class KreirajActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LocaleManager.applySavedLocale(this)
        setContentView(R.layout.activity_kreiraj)
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        val btnSastanak = findViewById<MaterialButton>(R.id.btnSastanakTab)
        val btnDogadjaj = findViewById<MaterialButton>(R.id.btnDogadjajTab)
        val titleText = findViewById<TextView>(R.id.titleText)
        val btnBack = findViewById<ImageView>(R.id.btnBack)


        btnBack.setOnClickListener {
            finish()
        }


        titleText.text = getString(R.string.novi_sastanak)
        updateTabStyles(btnSastanak, btnDogadjaj)
        showFragment(CreateSastanakFragment())

        btnSastanak.setOnClickListener {
            titleText.text = getString(R.string.novi_sastanak)
            updateTabStyles(btnSastanak, btnDogadjaj)
            showFragment(CreateSastanakFragment())
        }

        btnDogadjaj.setOnClickListener {
            titleText.text = getString(R.string.novi_dogadjaj)
            updateTabStyles(btnDogadjaj, btnSastanak)
            showFragment(CreateDogadjajFragment())
        }
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun updateTabStyles(selected: MaterialButton, unselected: MaterialButton) {
        val purple = ContextCompat.getColor(this, R.color.purple_figma)
        val white = ContextCompat.getColor(this, R.color.white)

        // SELEKTOVANO DUGME (Ljubičasta pozadina, beli tekst)
        selected.apply {
            backgroundTintList = ColorStateList.valueOf(purple)
            setTextColor(white)
            iconTint = ColorStateList.valueOf(white)
            strokeWidth = 0
        }

        // NESELEKTOVANO DUGME (Bela pozadina, ljubičasti tekst i okvir)
        unselected.apply {
            backgroundTintList = ColorStateList.valueOf(white)
            setTextColor(purple)
            iconTint = ColorStateList.valueOf(purple)
            strokeColor = ColorStateList.valueOf(purple)
            strokeWidth = dpToPx(1)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}