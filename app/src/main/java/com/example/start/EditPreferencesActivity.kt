package com.example.start

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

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