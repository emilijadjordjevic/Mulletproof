package com.example.start

import android.app.Application
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.utils.LocaleManager
import com.google.firebase.FirebaseApp
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        LocaleManager.applySavedLocale(this)
        RetrofitInstance.init(this)
        FirebaseApp.initializeApp(this)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "meeting_notifications",
                "Obaveštenja",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikacije za sastanke i poruke"
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
}