package com.example.start

import android.app.Application
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.utils.LocaleManager

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        LocaleManager.applySavedLocale(this)
        RetrofitInstance.init(this)
    }
}