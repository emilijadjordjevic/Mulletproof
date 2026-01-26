// MyApp.kt  (PASTE THIS WHOLE FILE)
// Make sure your manifest has: android:name=".MyApp"

package com.example.start

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MyApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "MyApp"
        private const val CHANNEL_ID = "meeting_notifications"
        private const val CHANNEL_NAME = "Obaveštenja"
    }

    override fun onCreate() {
        super.onCreate()

        LocaleManager.applySavedLocale(this)
        RetrofitInstance.init(this)

        FirebaseApp.initializeApp(this)

        createNotificationChannel()

        fetchAndRegisterFcmToken()

        ProcessLifecycleOwner.get().lifecycle.addObserver(AppLifecycleObserver(this))
    }

    private fun fetchAndRegisterFcmToken() {
        val appCtx = applicationContext
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                Log.d(TAG, "FCM token fetched: $token")

                val session = SessionManager(appCtx)
                val jwt = session.getToken()

                if (jwt.isNullOrBlank()) {
                    Log.d(TAG, "JWT missing -> caching token locally for later upload")
                    session.saveFcmToken(token)
                    return@addOnSuccessListener
                }

                uploadFcmTokenToServer(token)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "FCM token fetch failed", e)
            }
    }

    fun uploadFcmTokenToServer(token: String) {
        val session = SessionManager(applicationContext)
        val jwt = session.getToken()

        if (jwt.isNullOrBlank()) {
            Log.d(TAG, "uploadFcmTokenToServer skipped: JWT missing")
            session.saveFcmToken(token)
            return
        }

        appScope.launch {
            try {
                // Your API call. Must be AUTHORIZED and store token under current user.
                val resp = RetrofitInstance.api.registerFcmToken(mapOf("token" to token))

                if (resp.isSuccessful) {
                    Log.d(TAG, "FCM token uploaded OK")
                    session.saveFcmToken(token)
                } else {
                    val err = try { resp.errorBody()?.string() } catch (_: Exception) { null }
                    Log.e(TAG, "FCM token upload failed: ${resp.code()} $err")
                }
            } catch (e: Exception) {
                Log.e(TAG, "FCM token upload exception", e)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikacije za sastanke i poruke"
                enableLights(true)
                enableVibration(true)
            }

            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }
    private class AppLifecycleObserver(
        private val app: MyApp
    ) : DefaultLifecycleObserver {

        override fun onStart(owner: LifecycleOwner) {
            val session = SessionManager(app.applicationContext)

            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    val jwt = session.getToken()
                    if (!jwt.isNullOrBlank()) {
                        app.uploadFcmTokenToServer(token)
                    } else {
                        session.saveFcmToken(token)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "FCM token fetch failed in onStart()", e)
                }

            if (!session.getToken().isNullOrBlank()) {
                AppRealtime.start(app.applicationContext, forceReconnect = false)
            }
        }

        override fun onStop(owner: LifecycleOwner) {
            AppRealtime.stop()
        }
    }
}