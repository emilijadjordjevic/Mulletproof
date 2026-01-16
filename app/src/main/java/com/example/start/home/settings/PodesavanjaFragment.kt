package com.example.start.home.settings

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.start.PromenaStatusaActivity
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.profile.EditPreferencesActivity
import com.example.start.profile.PreferencesViewActivity
import com.example.start.profile.UserProfileActivity
import com.example.start.shared.api.ApiInterface
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PodesavanjaFragment : Fragment(R.layout.activity_podesavanja) {

    private val userViewModel: UserProfileViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val profileImage = view.findViewById<ImageView>(R.id.profileIcon)
        val nameText = view.findViewById<TextView>(R.id.tvName)
        val emailText = view.findViewById<TextView>(R.id.tvEmail)


        val sessionManager = SessionManager(requireContext())
        val userEmail = sessionManager.getEmail()

        val userInfoCard = view.findViewById<LinearLayout>(R.id.userInfoCard)

        userInfoCard.setOnClickListener {
            val intent = Intent(requireContext(), UserProfileActivity::class.java)
            (activity as? HomeActivity)?.profileLauncher?.launch(intent)
        }


        val btnDeleteAccount = view.findViewById<MaterialButton>(R.id.btnDeleteAccount)

        btnDeleteAccount.setOnClickListener {
            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Brisanje naloga")
                .setMessage("Da li ste sigurni da želite trajno da obrišete svoj nalog? Ova akcija se ne može poništiti.")
                .setPositiveButton("Obriši") { _, _ ->
                    performDeleteAccount()
                }
                .setNegativeButton("Otkaži", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show()
        }
        userViewModel.profile.observe(viewLifecycleOwner) { user ->
            nameText.text = "${user.firstName} ${user.lastName}"
            emailText.text = userEmail ?: "Email nije dostupan"

            Log.d("SettingsApi",userEmail!!)

            user.profileImageUrl?.let { imagePath ->
                val fullUrl =
                    if (imagePath.startsWith("http"))
                        imagePath
                    else
//                        "http://softeng.pmf.kg.ac.rs:10000/$imagePath"
                        "http://192.168.1.50:5050/$imagePath" // zare
//                        "http://192.168.1.7:5050/$imagePath" // ana


                Glide.with(requireContext())
                    .load(fullUrl)
                    .circleCrop()
                    .placeholder(R.drawable.user_image)
                    .error(R.drawable.user_image)
                    .into(profileImage)
            }
        }

        userViewModel.loadProfile()

        // === SETTINGS LIST ===
        val rvSettings = view.findViewById<RecyclerView>(R.id.rvSettings)
        rvSettings.layoutManager = LinearLayoutManager(requireContext())

        val items = listOf(
            SettingItem("Informacije o korisniku", R.drawable.user_icon),
            SettingItem("Korisničke preference", R.drawable.preference_icon),
            SettingItem("Promena lozinke", R.drawable.lock_icon),
            SettingItem("Jezik", R.drawable.language_icon),
            SettingItem("Blokirani korisnici", R.drawable.block_icon),
            SettingItem("Promena statusa", R.drawable.status_icon)
        )

        rvSettings.adapter = PodesavanjaAdapter(items) { item ->
            when (item.title) {
//                "Informacije o korisniku" -> startActivity(Intent(requireContext(), UserProfileActivity::class.java))
                "Informacije o korisniku" -> {
                    val intent = Intent(requireContext(), UserProfileActivity::class.java)
                    // Koristimo isti launcher koji već osvežava sve podatke
                    (activity as? HomeActivity)?.profileLauncher?.launch(intent)
                }
//                "Korisničke preference" -> startActivity(Intent(requireContext(), PreferencesViewActivity::class.java))
                "Korisničke preference" -> {
                    val intent = Intent(requireContext(), PreferencesViewActivity::class.java)
                    (activity as? HomeActivity)?.profileLauncher?.launch(intent)
                }

//                "Blokirani korisnici" -> startActivity(Intent(requireContext(), BlokiraniKorisnikActivity::class.java))
                "Blokirani korisnici" -> {
                    val intent = Intent(requireContext(), BlokiraniKorisnikActivity::class.java)
                    // Pozivamo launcher iz HomeActivity-ja umesto običnog startActivity
                    (activity as? HomeActivity)?.profileLauncher?.launch(intent)
                }
                "Jezik" -> startActivity(Intent(requireContext(), JezikActivity::class.java))
                "Promena lozinke" -> startActivity(Intent(requireContext(), PromenaLozinkeActivity::class.java))
                "Promena statusa" -> startActivity(Intent(requireContext(), PromenaStatusaActivity::class.java))
                else -> Toast.makeText(requireContext(), "Klik: ${item.title}", Toast.LENGTH_SHORT).show()
            }
        }

        val rvSecondary = view.findViewById<RecyclerView>(R.id.rvSettingsSecondary)
        rvSecondary.layoutManager = LinearLayoutManager(requireContext())

        val secondaryItems = listOf(
            SettingItem("Tamna tema", R.drawable.dark_theme, isSwitch = true),
            SettingItem("Notifikacije", R.drawable.notifications, isSwitch = true),
            SettingItem("O nama", R.drawable.about_us, isSwitch = false)
        )

        rvSecondary.adapter = PodesavanjaAdapter(secondaryItems) { item ->
            when (item.title) {

                "Tamna tema" -> {
                    if (item.isChecked) {
                        // TODO: aktiviraj tamnu temu
                    } else {
                        // TODO: deaktiviraj
                    }
                }

                "O nama" ->
                    startActivity(Intent(requireContext(), ONamaActivity::class.java))

                else ->
                    Toast.makeText(requireContext(), "Klik: ${item.title}", Toast.LENGTH_SHORT).show()
            }
        }

        // logout
        val btnLogout = view.findViewById<MaterialButton>(R.id.btnLogout)

        btnLogout.setOnClickListener {
            // Prikaz dijaloga za potvrdu (opciono, ali preporučljivo za bolji UX)
            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Odjava")
                .setMessage("Da li ste sigurni da želite da se odjavite?")
                .setPositiveButton("Da") { _, _ ->
                    performLogout()
                }
                .setNegativeButton("Ne", null)
                .show()
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Napuštanje aplikacije")
                    .setMessage("Da li ste sigurni da želite da izađete? ")
                    .setPositiveButton("Da") { _, _ ->
                        requireActivity().finish() // Isključuje aplikaciju
                    }
                    .setNegativeButton("Ne", null)
                    .show()
            }
        })

    }

    private fun performLogout() {

        val sessionManager = SessionManager(requireContext())
        sessionManager.logout()

        val intent = Intent(requireContext(), com.example.start.MainActivity::class.java)

        // cisti istoriju aktivnosti tako da Back dugme ne vraca na podesavanja
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        requireActivity().finish()
    }
    private fun performDeleteAccount() {
        val apiInterface = RetrofitInstance.api

        apiInterface.deleteAccount().enqueue(object : retrofit2.Callback<Void> {
            override fun onResponse(call: retrofit2.Call<Void>, response: retrofit2.Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Nalog je uspešno obrisan", Toast.LENGTH_SHORT).show()
                    performLogout()
                } else {
                    Toast.makeText(requireContext(),
                        "Greška pri brisanju: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<Void>, t: Throwable) {
                Toast.makeText(requireContext(), "Greška na mreži: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}


