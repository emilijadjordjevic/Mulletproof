package com.example.start.home.homepage

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.start.MapeActivity
import com.example.start.R
import com.example.start.home.search.SearchFragment
import com.example.start.home.settings.PodesavanjaFragment
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.RetrofitInstance
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var viewModel: HomeViewModel

    // Keep fragments as properties
    private val homeFragment = HomeFragment()
    private val searchFragment = SearchFragment()
    private val settingsFragment = PodesavanjaFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Initialize ViewModel (activity-scoped)
        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(
            this,
            HomeViewModelFactory(repo)
        )[HomeViewModel::class.java]

        // Fetch user (and filtered users) if not already loaded
        if (viewModel.currentUser.value == null) {
            viewModel.fetchCurrentUser()
        }

        // Observe errors
        viewModel.error.observe(this) { error ->
            error?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        supportFragmentManager.beginTransaction()
            .add(R.id.fragmentContainer, homeFragment, "HOME")
            .add(R.id.fragmentContainer, searchFragment, "SEARCH")
            .add(R.id.fragmentContainer, settingsFragment, "SETTINGS")
            .hide(searchFragment)
            .hide(settingsFragment)
            .commit()

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.navigation_home -> {
                    showFragment(homeFragment)
                    true
                }
                R.id.navigation_search -> {
                    showFragment(searchFragment)
                    true
                }
                R.id.navigation_settings -> {
                    showFragment(settingsFragment)
                    true
                }
                R.id.navigation_meetings -> {
                    val intent = Intent(
                        this,
                        MapeActivity::class.java
                    )
                    startActivity(intent)
                    false
                }
                else -> false
            }
        }
    }

    private fun showFragment(fragment: androidx.fragment.app.Fragment) {
        val transaction = supportFragmentManager.beginTransaction()
        supportFragmentManager.fragments.forEach { transaction.hide(it) }
        transaction.show(fragment)
        transaction.commit()
    }
}
