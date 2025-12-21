package com.example.start.profile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.start.R

class EditPreferencesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fragment_container)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EditPreferencesFragment())
                .commit()
        }
    }
}