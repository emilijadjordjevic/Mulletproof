package com.example.start.home.homepage

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto
import de.hdodenhof.circleimageview.CircleImageView
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.start.MapeActivity
import com.example.start.NotifikacijeActivity
import com.example.start.profile.UserProfileActivity
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var viewModel: HomeViewModel
    private lateinit var btnUsers: MaterialButton
    private lateinit var btnEvents: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(requireContext())
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]


        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user?.let { updateHeader(it) }
        }
        setupHeaderClickListeners()


        btnUsers = view.findViewById(R.id.btnUsersTab)
        btnEvents = view.findViewById(R.id.btnEventsTab)


        setTabSelected(isUsers = true)

        btnUsers.setOnClickListener {
            setTabSelected(isUsers = true)
        }

        btnEvents.setOnClickListener {
            setTabSelected(isUsers = false)
        }


        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitDialog()
            }
        })
    }

    private fun setTabSelected(isUsers: Boolean) {
        val purple = ContextCompat.getColor(requireContext(), R.color.purple_figma)
        val white = ContextCompat.getColor(requireContext(), R.color.white)

        if (isUsers) {

            updateButtonStyle(btnUsers, isSelected = true, purple, white)
            updateButtonStyle(btnEvents, isSelected = false, purple, white)

            loadChildFragment(HomeUsersFragment())
        } else {

            updateButtonStyle(btnUsers, isSelected = false, purple, white)
            updateButtonStyle(btnEvents, isSelected = true, purple, white)

            loadChildFragment(HomeEventsFragment())
        }
    }

    private fun loadChildFragment(fragment: Fragment) {

        childFragmentManager.beginTransaction()
            .replace(R.id.childFragmentContainer, fragment)
            .commit()
    }

    private fun updateButtonStyle(btn: MaterialButton, isSelected: Boolean, primaryColor: Int, whiteColor: Int) {
        if (isSelected) {
            btn.backgroundTintList = ColorStateList.valueOf(primaryColor)
            btn.setTextColor(whiteColor)
            btn.iconTint = ColorStateList.valueOf(whiteColor)
            btn.strokeWidth = 0
        } else {
            btn.backgroundTintList = ColorStateList.valueOf(whiteColor)
            btn.setTextColor(primaryColor)
            btn.iconTint = ColorStateList.valueOf(primaryColor)
            btn.strokeColor = ColorStateList.valueOf(primaryColor)
            btn.strokeWidth = dpToPx(1)
        }
    }

    private fun updateHeader(user: UserProfileDto1) {
        val headerLayout = requireView().findViewById<LinearLayout>(R.id.headerLayout)
        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)
        val usernameText = headerLayout.findViewById<TextView>(R.id.usernameText)
        usernameText.text = user.firstName

        val imageUrl = user.profileImageUrl?.let {
            "http://softeng.pmf.kg.ac.rs:10000$it"
//            "http://192.168.1.50:5050$it"
        }
        Glide.with(requireContext()).load(imageUrl).error(R.drawable.account_pic).circleCrop().into(profileImage)
    }

    private fun setupHeaderClickListeners() {
        val headerLayout = requireView().findViewById<LinearLayout>(R.id.headerLayout)
        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)
        val usernameText = headerLayout.findViewById<TextView>(R.id.usernameText)

        val openProfileClick = View.OnClickListener {
            val intent = Intent(requireContext(), UserProfileActivity::class.java)
            (activity as? HomeActivity)?.profileLauncher?.launch(intent)
        }
        profileImage.setOnClickListener(openProfileClick)
        usernameText.setOnClickListener(openProfileClick)

        headerLayout.findViewById<FrameLayout>(R.id.notificationBtn).setOnClickListener {
            startActivity(Intent(requireContext(), NotifikacijeActivity::class.java))
        }
        headerLayout.findViewById<FrameLayout>(R.id.mapaBtn).setOnClickListener {
            startActivity(Intent(requireContext(), MapeActivity::class.java))
        }
    }

    private fun showExitDialog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.napustanje_aplikacije))
            .setMessage(getString(R.string.dalizelisdaizadjes))
            .setPositiveButton(getString(R.string.da)) { _, _ -> requireActivity().finish() }
            .setNegativeButton(getString(R.string.ne), null)
            .show()
    }
    override fun onResume() {
        super.onResume()
        // 1. Ponovo primeni lokalizaciju za svaki slučaj
        LocaleManager.applySavedLocale(requireContext())

        // 2. Ručno osveži tekstove na komponentama koje su u ovom fragmentu
        refreshTranslations()
    }

    private fun refreshTranslations() {
        // Ako imaš naslove ili statične tekstove, ovde ih ponovo postavi
        btnUsers.text = getString(R.string.korisnici) // Primer tvojih stringova
        btnEvents.text = getString(R.string.dogadjaji)

        // Ako imaš neki placeholder u headeru
        // view?.findViewById<TextView>(R.id.neki_naslov)?.text = getString(R.string.dobrodosli)
    }
    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}
