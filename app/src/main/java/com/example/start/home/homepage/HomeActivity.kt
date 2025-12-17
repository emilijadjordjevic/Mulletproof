package com.example.start.home.homepage

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R
import com.example.start.home.search.SearchFragment
import com.example.start.home.settings.PodesavanjaFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        bottomNav.setOnItemSelectedListener {
            val fragment = when (it.itemId) {
                R.id.navigation_home -> HomeFragment()
                R.id.navigation_search -> SearchFragment()
//                R.id.navigation_meetings -> MeetingsFragment()
                R.id.navigation_settings -> PodesavanjaFragment()
                else -> null
            }

            fragment?.let {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, it)
                    .commit()
                true
            } ?: false
        }

        bottomNav.selectedItemId = R.id.navigation_home
    }
}
