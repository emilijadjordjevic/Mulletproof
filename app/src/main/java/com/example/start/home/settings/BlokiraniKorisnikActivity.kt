package com.example.start.home.settings

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.settings.adapters.BlokiraniKorisnikAdapter
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.BlokiraniKorisnikResponse
import com.example.start.shared.storage.SessionManager
import kotlinx.coroutines.launch

class BlokiraniKorisnikActivity : AppCompatActivity() {

    private lateinit var adapter: BlokiraniKorisnikAdapter
    private val blockedUsersList = mutableListOf<BlokiraniKorisnikResponse>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_block_korisnici)

        // 1. Inicijalizacija Headera
        val header = findViewById<View>(R.id.headerInclude)
        val btnBack = header.findViewById<ImageView>(R.id.btnBack)

        btnBack?.setOnClickListener {
            finish()
        }

        // 2. Inicijalizacija RecyclerView-a
        val rv = findViewById<RecyclerView>(R.id.usersRecyclerView)
        rv.layoutManager = LinearLayoutManager(this)

        // 3. Postavljanje adaptera sa callback-om za odblokiranje
        adapter = BlokiraniKorisnikAdapter(blockedUsersList) { korisnik ->
            odblokirajKorisnika(korisnik)
        }
        rv.adapter = adapter

        // 4. Prvo učitavanje podataka
        ucitajBlokiraneKorisnike()
    }

    private fun ucitajBlokiraneKorisnike() {
        val currentUserID = SessionManager(this).getUserId() ?: ""

        lifecycleScope.launch {
            try {
                // Pozivamo API koji vraća List<BlokiraniKorisnikFinal>
                val response = RetrofitInstance.api.getBlockedUsers(currentUserID)

                if (response.isSuccessful && response.body() != null) {
                    val stigliKorisnici = response.body()!!

                    Log.d("DEBUG_API", "Stigli blokirani korisnici: $stigliKorisnici")

                    blockedUsersList.clear()
                    blockedUsersList.addAll(stigliKorisnici)
                    adapter.notifyDataSetChanged()

                    if (stigliKorisnici.isEmpty()) {
                        Log.d("DEBUG_API", "Lista je prazna.")
                    }
                } else {
                    Log.e("DEBUG_API", "Greška: ${response.code()} - ${response.errorBody()?.string()}")
                    Toast.makeText(this@BlokiraniKorisnikActivity, "Greška pri učitavanju", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("DEBUG_API", "Mrežna greška: ${e.message}")
                Toast.makeText(this@BlokiraniKorisnikActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun odblokirajKorisnika(korisnik: BlokiraniKorisnikResponse) {
        val currentUserId = SessionManager(this).getUserId() ?: ""

        // Uzimamo ID iz našeg DTO-a (koji smo mapirali preko @SerializedName)
        val targetUserId = korisnik.id

        if (targetUserId == null) {
            Toast.makeText(this, "Greška: Korisnik nema ID", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                // Pozivamo DELETE rutu iz tvog ApiInterface-a
                val response = RetrofitInstance.api.unblockUser(currentUserId, targetUserId)

                if (response.isSuccessful) {
                    val ime = korisnik.firstName ?: "Korisnik"
                    Toast.makeText(this@BlokiraniKorisnikActivity, "Odblokiran: $ime", Toast.LENGTH_SHORT).show()

                    // Osvežavamo listu nakon uspešnog odblokiranja
                    ucitajBlokiraneKorisnike()
                } else {
                    Toast.makeText(this@BlokiraniKorisnikActivity, "Neuspešno odblokiranje", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("DEBUG_API", "Greška pri odblokiranju: ${e.message}")
                Toast.makeText(this@BlokiraniKorisnikActivity, "Greška na mreži", Toast.LENGTH_SHORT).show()
            }
        }
    }
}