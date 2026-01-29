package com.example.start.home.settings

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.start.PromenaStatusaActivity
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.profile.PreferencesViewActivity
import com.example.start.profile.UserProfileActivity
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.SetPresenceRequest
import com.example.start.shared.storage.SessionManager
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PodesavanjaFragment : Fragment(R.layout.activity_podesavanja) {

    private val userViewModel: UserProfileViewModel by activityViewModels()
    private val requestNotificationPermissionLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Toast.makeText(requireContext(), "Dozvola odobrena!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Dozvola odbijena", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners(view)

        val profileImage = view.findViewById<ImageView>(R.id.profileIcon)
        val nameText = view.findViewById<TextView>(R.id.tvName)
        val emailText = view.findViewById<TextView>(R.id.tvEmail)
        val sessionManager = SessionManager(requireContext())

        userViewModel.profile.observe(viewLifecycleOwner) { user ->
            nameText.text = "${user.firstName} ${user.lastName}"
            emailText.text = sessionManager.getEmail() ?: "Email nije dostupan"

            user.profileImageUrl?.let { imagePath ->
                val fullUrl = if (imagePath.startsWith("http")) imagePath
//                else "http://192.168.1.50:5050/$imagePath"
                   else "http://softeng.pmf.kg.ac.rs:10000/$imagePath"

                Glide.with(requireContext())
                    .load(fullUrl)
                    .circleCrop()
                    .placeholder(R.drawable.user_image)
                    .error(R.drawable.user_image)
                    .into(profileImage)
            }
        }
        userViewModel.loadProfile()

        refreshUI(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let { refreshUI(it) }
    }

    private fun refreshUI(view: View) {
        view.findViewById<TextView>(R.id.tvTitle).text = getString(R.string.podesavanja)

        view.findViewById<TextView>(R.id.podprof).text = getString(R.string.podesavanja_profila)

        view.findViewById<TextView>(R.id.opcije).text = getString(R.string.opcije)

        view.findViewById<MaterialButton>(R.id.btnLogout).text = getString(R.string.odjava)
        view.findViewById<MaterialButton>(R.id.btnDeleteAccount).text = getString(R.string.brisanje_naloga)

        setupLists(view)
    }

    private fun setupLists(view: View) {
        val rvSettings = view.findViewById<RecyclerView>(R.id.rvSettings)
        val sessionManager = SessionManager(requireContext())
        rvSettings.layoutManager = LinearLayoutManager(requireContext())

        val items = listOf(
            SettingItem(getString(R.string.informacije_o_korisniku), R.drawable.user_icon, id = 1),
            SettingItem(getString(R.string.preference), R.drawable.preference_icon, id = 2),
            SettingItem(getString(R.string.promena_lozinke), R.drawable.lock_icon, id = 3),
            SettingItem(getString(R.string.jezik), R.drawable.language_icon, id = 4),
            SettingItem(getString(R.string.block), R.drawable.block_icon, id = 5),
            SettingItem(getString(R.string.promena_statusa), R.drawable.status_icon, id = 6)
        )

        rvSettings.adapter = PodesavanjaAdapter(items) { item ->
            when (item.id) {
                1 -> (activity as? HomeActivity)?.profileLauncher?.launch(Intent(requireContext(), UserProfileActivity::class.java))
                2 -> (activity as? HomeActivity)?.profileLauncher?.launch(Intent(requireContext(), PreferencesViewActivity::class.java))
                3 -> startActivity(Intent(requireContext(), PromenaLozinkeActivity::class.java))
                4 -> startActivity(Intent(requireContext(), JezikActivity::class.java))
                5 -> (activity as? HomeActivity)?.profileLauncher?.launch(Intent(requireContext(), BlokiraniKorisnikActivity::class.java))
                6 -> startActivity(Intent(requireContext(), PromenaStatusaActivity::class.java))
            }
        }

        val rvSecondary = view.findViewById<RecyclerView>(R.id.rvSettingsSecondary)
        rvSecondary.layoutManager = LinearLayoutManager(requireContext())

        val secondaryItems = listOf(
//            SettingItem(
//                getString(R.string.notifikacije),
//                R.drawable.notifications,
//                isSwitch = true,
//                isChecked = sessionManager.isNotificationsEnabled(), // Uzima iz memorije true ili false
//                id = 11
//            ),
            SettingItem(getString(R.string.o_nama), R.drawable.about_us, isSwitch = false, id = 12)
        )

        rvSecondary.adapter = PodesavanjaAdapter(secondaryItems) { item ->
            when (item.id) {
//                11 -> { // NOTIFIKACIJE
//                    sessionManager.setNotificationsEnabled(item.isChecked)
//
//                    if (item.isChecked) {
//                        // Pozovi metodu za dozvolu
//                        proveriIDozvoliNotifikacije()
//                        Toast.makeText(requireContext(), "Notifikacije uključene", Toast.LENGTH_SHORT).show()
//                    } else {
//                        isključiNotifikacijeNaServeru()
//                    }
//                }

                12 -> { startActivity(Intent(requireContext(), ONamaActivity::class.java)) }
            }
        }
    }

    private fun setupClickListeners(view: View) {
        view.findViewById<LinearLayout>(R.id.userInfoCard).setOnClickListener {
            val intent = Intent(requireContext(), UserProfileActivity::class.java)
            (activity as? HomeActivity)?.profileLauncher?.launch(intent)
        }

        view.findViewById<MaterialButton>(R.id.btnLogout).setOnClickListener { prikaziLogoutDijalog() }
        view.findViewById<MaterialButton>(R.id.btnDeleteAccount).setOnClickListener { prikaziDeleteDijalog() }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { requireActivity().finish() }
        })
    }

    private fun proveriIDozvoliNotifikacije() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun prikaziLogoutDijalog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.odjava))
            .setMessage(getString(R.string.potvrda_odjave))
            .setPositiveButton(getString(R.string.da)) { _, _ -> performLogout() }
            .setNegativeButton(getString(R.string.ne), null)
            .show()
    }

    private fun prikaziDeleteDijalog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.brisanje_naloga))
            .setMessage(getString(R.string.potvrda_brisanja))
            .setPositiveButton(getString(R.string.obrisi)) { _, _ -> performDeleteAccount() }
            .setNegativeButton(getString(R.string.otkazi), null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }
    private fun isključiNotifikacijeNaServeru() {
        // Za sada ostavi samo Toast da proveriš da li switch radi.
        // Kasnije ćeš ovde dodati Retrofit poziv ako tvoj server podržava gašenje notifikacija.
        Toast.makeText(requireContext(), "Notifikacije isključene", Toast.LENGTH_SHORT).show()
    }

    private fun performLogout() {
        val sessionManager = SessionManager(requireContext())
//        viewLifecycleOwner.lifecycleScope.launch {
//            runCatching {
//                RetrofitInstance.api.setMyPresence(SetPresenceRequest(false))
//            }
//        }
        try { AppRealtime.getHub()?.setPresence(false) } catch (_: Exception) { }
        AppRealtime.stop()
        sessionManager.logout()
        val intent = Intent(requireContext(), com.example.start.auth.login.LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun performDeleteAccount() {
        RetrofitInstance.api.deleteAccount().enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), getString(R.string.nalog_obrisan), Toast.LENGTH_SHORT).show()
                    performLogout()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(requireContext(), getString(R.string.greska_mreza), Toast.LENGTH_SHORT).show()
            }
        })
    }
}