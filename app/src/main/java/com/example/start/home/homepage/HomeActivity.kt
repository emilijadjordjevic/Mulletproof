package com.example.start.home.homepage

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.start.MapeActivity
import com.example.start.R
import com.example.start.home.search.SearchFragment
import com.example.start.home.settings.PodesavanjaFragment
import com.example.start.home.meetings.MeetingsFragment
import com.example.start.home.search.SearchViewModel
import com.example.start.home.settings.UserProfileViewModel
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson

class HomeActivity : AppCompatActivity() {

    private lateinit var viewModel: HomeViewModel


    // Keep fragments as properties
    private val homeFragment = HomeFragment()
    private val searchFragment = SearchFragment()
    private val settingsFragment = PodesavanjaFragment()
    private val meetingsFragment = MeetingsFragment()

    private var fragmentsAdded = false

    val profileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            viewModel.fetchCurrentUser()

            val searchViewModel = ViewModelProvider(this)[SearchViewModel::class.java]
            searchViewModel.fetchCurrentUser()
            Log.d("HomeActivity", "Profile updated -> refreshed models")

            val userViewModel = ViewModelProvider(this)[UserProfileViewModel::class.java]
            userViewModel.loadProfile(forceRefresh = true)

            Log.d("refreshh", "fetchovano opet")
        }
    }

//    fun openUserProfile(user: UserProfileDto1) {
//        val intent = Intent(this, HomeProfileActivity::class.java)
//        intent.putExtra(HomeProfileActivity.EXTRA_USER, user)
//        profileLauncher.launch(intent)
//    }
//    fun openUserProfile(user: UserProfileDto1) {
//        val intent = Intent(this, HomeProfileActivity::class.java)
//        val bundle = Bundle()
//
//        // 1. Postavi ClassLoader na Bundle
//        bundle.classLoader = UserProfileDto1::class.java.classLoader
//        bundle.putParcelable(HomeProfileActivity.EXTRA_USER, user)
//
//        // 2. Ubaci bundle u intent
//        intent.putExtras(bundle)
//
//        // 3. Koristi profileLauncher (da bi ti radio refresh kad se vratiš)
//        profileLauncher.launch(intent)
//    }

    fun openUserProfile(user: UserProfileDto1) {
        val intent = Intent(this, HomeProfileActivity::class.java)

        // Pretvaramo objekat u običan String (JSON)
        val userJson = Gson().toJson(user)
        intent.putExtra("USER_JSON", userJson)

        profileLauncher.launch(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(this, HomeViewModelFactory(repo))[HomeViewModel::class.java]

        if (viewModel.currentUser.value == null) {
            viewModel.fetchCurrentUser()
        }

        viewModel.error.observe(this) { error ->
            error?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }

        setupBottomNavigation()
    }

    override fun onStart() {
        super.onStart()

        val session = SessionManager(applicationContext)
        if (!session.getToken().isNullOrBlank()) {
            AppRealtime.start(applicationContext, forceReconnect = false)
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        if (!fragmentsAdded) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, homeFragment, "HOME")
                .add(R.id.fragmentContainer, searchFragment, "SEARCH")
                .add(R.id.fragmentContainer, settingsFragment, "SETTINGS")
                .add(R.id.fragmentContainer, meetingsFragment, "MEETINGS")
                .hide(searchFragment)
                .hide(settingsFragment)
                .hide(meetingsFragment)
                .commit()
            fragmentsAdded = true
        }

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.navigation_home -> showFragment(homeFragment)
                R.id.navigation_search -> showFragment(searchFragment)
                R.id.navigation_settings -> showFragment(settingsFragment)
                R.id.navigation_meetings -> showFragment(meetingsFragment)
            }
            true
        }

        bottomNav.selectedItemId = R.id.navigation_home
    }

//    private fun showFragment(fragment: androidx.fragment.app.Fragment) {
//        val transaction = supportFragmentManager.beginTransaction()
//        supportFragmentManager.fragments.forEach { transaction.hide(it) }
//        transaction.show(fragment)
//        transaction.commit()
//    }

//    private fun showFragment(fragment: androidx.fragment.app.Fragment) {
//        supportFragmentManager.beginTransaction()
//            .replace(R.id.fragmentContainer, fragment)
//            .commit()
//    }
    private fun showFragment(fragment: androidx.fragment.app.Fragment) {
        val transaction = supportFragmentManager.beginTransaction()

        // Sakrij sve fragmente koji su trenutno dodati
        supportFragmentManager.fragments.forEach { transaction.hide(it) }

        // Prikaži onaj koji nam treba
        transaction.show(fragment)
        transaction.commit()
    }
}
