package com.example.start.shared.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RegistrationGuardService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("REG_GUARD", "Servis pokrenut i stražari...")
        return START_NOT_STICKY // Ne treba nam restart ako ga sistem ubije
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val session = SessionManager(applicationContext)
        val userId = session.getUserId()

        Log.d("REG_GUARD", "onTaskRemoved aktiviran. Provera za ID: $userId")

        if (!userId.isNullOrEmpty()) {
            val thread = Thread {
                try {
                    Log.d("REG_GUARD", "Nit pokrenuta, šaljem sinhroni DELETE...")

                    // execute() je ovde obavezan jer je sinhron!
                    val response = RetrofitInstance.api.deleteUserById(userId).execute()

                    if (response.isSuccessful) {
                        Log.d("REG_GUARD", "Brisanje na swipe uspešno (200 OK)")
                    } else {
                        Log.e("REG_GUARD", "Server vratio grešku: ${response.code()}")
                    }
                    session.logout()
                } catch (e: Exception) {
                    Log.e("REG_GUARD", "Greška u niti servisa: ${e.message}")
                }
            }

            thread.start()

            try {
                // "Zadržavamo" glavni proces 500ms da bi nit iznad stigla da pošalje paket
                thread.join(500)
                Log.d("REG_GUARD", "Thread join završen, gasim proces.")
            } catch (e: InterruptedException) {
                Log.e("REG_DEBUG", "Interrupted: ${e.message}")
            }
        } else {
            Log.d("REG_GUARD", "Nema ID-a, nema šta da se briše.")
        }

        super.onTaskRemoved(rootIntent)
    }
}