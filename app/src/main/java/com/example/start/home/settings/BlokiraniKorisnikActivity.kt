package com.example.start.home.settings

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.homepage.UserProfileDto1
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

        val header = findViewById<View>(R.id.headerInclude)
        val btnBack = header.findViewById<View>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        val rv = findViewById<RecyclerView>(R.id.usersRecyclerView)

        rv.layoutManager = LinearLayoutManager(this)

        adapter = BlokiraniKorisnikAdapter(blockedUsersList) { korisnik ->
            odblokirajKorisnika(korisnik)
        }
        rv.adapter = adapter

        ucitajBlokiraneKorisnike()
    }

    private fun ucitajBlokiraneKorisnike() {
        val currentUserID = SessionManager(this).getUserId() ?: ""


        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getBlockedUsers(currentUserID)
                if(response.isSuccessful && response.body() != null){

                    Log.d("DEBUG_API", "Stigao korisnik: ${response.body()}")

                    blockedUsersList.clear()
                    blockedUsersList.addAll(response.body()!!)
                    adapter.notifyDataSetChanged()
                }
                else{
                    Toast.makeText(this@BlokiraniKorisnikActivity, "Greška pri učitavanju", Toast.LENGTH_SHORT).show()
                }
            }
            catch (e : Exception){
                Toast.makeText(this@BlokiraniKorisnikActivity, "Mrežna greška", Toast.LENGTH_SHORT).show()
            }

        }
    }
    private fun odblokirajKorisnika(korisnik: BlokiraniKorisnikResponse){
        val currentUserId = SessionManager(this).getUserId() ?: ""

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.unblockUser(currentUserId, korisnik.userId)
                if (response.isSuccessful) {
                    Toast.makeText(this@BlokiraniKorisnikActivity, "Odblokiran: ${korisnik.username}", Toast.LENGTH_SHORT).show()
                    ucitajBlokiraneKorisnike()
                }
            } catch (e: Exception) {
                Toast.makeText(this@BlokiraniKorisnikActivity, "Greška pri odblokiranju", Toast.LENGTH_SHORT).show()
            }
        }
    }
}