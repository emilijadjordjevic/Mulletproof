package com.example.start.shared.services

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import java.io.IOException

class CleanupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        // Izvlačimo USER_ID koji smo prosledili pri zakazivanju
        val userId = inputData.getString("USER_ID") ?: return Result.failure()
        val session = SessionManager(applicationContext)

        Log.d("CLEANUP_WORKER", "Pokretanje automatskog brisanja za korisnika: $userId")

        return try {
            // Koristimo .execute() jer smo u pozadinskoj niti Workera
            val response = RetrofitInstance.api.deleteUserById(userId).execute()

            if (response.isSuccessful) {
                Log.d("CLEANUP_WORKER", "Korisnik uspešno obrisan nakon isteka vremena ili gašenja aplikacije.")
                session.logout()
                Result.success()
            } else {
                Log.e("CLEANUP_WORKER", "Server vratio grešku: ${response.code()}. Pokušaćemo ponovo.")
                // Ako je greška na serveru (npr. 500), WorkManager će pokušati ponovo kasnije
                Result.retry()
            }
        } catch (e: IOException) {
            Log.e("CLEANUP_WORKER", "Mrežna greška pri brisanju: ${e.message}")
            // Ako nema interneta, WorkManager će sačekati da se internet pojavi i onda izvršiti
            Result.retry()
        } catch (e: Exception) {
            Log.e("CLEANUP_WORKER", "Fatalna greška: ${e.message}")
            Result.failure()
        }
    }
}