package com.example.start.home.settings

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.home.settings.BlokiraniKorisnikActivity
import com.example.start.R
import com.example.start.profile.EditPreferencesActivity
import com.example.start.profile.PreferencesViewActivity
import com.example.start.profile.UserProfileActivity

class PodesavanjaFragment : Fragment(R.layout.activity_podesavanja) {

    private lateinit var rvSettings: RecyclerView
    private lateinit var rvSettingsSecondary: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvSettings = view.findViewById(R.id.rvSettings)
        rvSettingsSecondary = view.findViewById(R.id.rvSettingsSecondary)

        val items = listOf(
            SettingItem("Informacije o korisniku", R.drawable.user_icon),
            SettingItem("Korisničke preference", R.drawable.preference_icon),
            SettingItem("Promena lozinke", R.drawable.lock_icon),
            SettingItem("Jezik", R.drawable.language_icon),
            SettingItem("Blokirani korisnici", R.drawable.block_icon),
            SettingItem("Promena statusa", R.drawable.status_icon)
        )

        rvSettings.layoutManager = LinearLayoutManager(requireContext())
        rvSettings.adapter = PodesavanjaAdapter(items) { item ->
            when (item.title) {
                "Informacije o korisniku" -> startActivity(Intent(requireContext(), UserProfileActivity::class.java))
                "Korisničke preference" -> startActivity(Intent(requireContext(), PreferencesViewActivity::class.java))
                "Blokirani korisnici" -> startActivity(Intent(requireContext(), BlokiraniKorisnikActivity::class.java))
                "Jezik" -> startActivity(Intent(requireContext(), JezikActivity::class.java))
                "Promena lozinke" -> startActivity(Intent(requireContext(), PromenaLozinkeActivity::class.java))
                else -> Toast.makeText(requireContext(), "Klik: ${item.title}", Toast.LENGTH_SHORT).show()
            }
        }

        val secondaryItems = listOf(
            SettingItem("Tamna tema", R.drawable.dark_theme),
            SettingItem("Notifikacije", R.drawable.notifications),
            SettingItem("O nama", R.drawable.about_us)
        )

        rvSettingsSecondary.layoutManager = LinearLayoutManager(requireContext())
        rvSettingsSecondary.adapter = PodesavanjaAdapter(secondaryItems) { item ->
            when (item.title) {
                "O nama" -> startActivity(Intent(requireContext(), ONamaActivity::class.java))
                else -> Toast.makeText(requireContext(), "Klik: ${item.title}", Toast.LENGTH_SHORT).show()
            }
        }


    }
}
