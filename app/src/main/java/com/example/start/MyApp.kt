package com.example.start

import android.app.Application
import com.example.start.shared.api.RetrofitInstance

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Retrofit with interceptor that reads JWT from SharedPreferences
        RetrofitInstance.init(this)
    }
}