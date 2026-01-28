package com.example.start.home.search

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.start.R
import com.example.start.home.homepage.UserAdapter
import com.example.start.home.homepage.UserProfileDto1
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.UserSearchRequestDto
import com.example.start.shared.data_classes.dtos.search.SearchOption
import com.example.start.shared.data_classes.enums.Gender
import com.example.start.shared.storage.SessionManager
import de.hdodenhof.circleimageview.CircleImageView
import androidx.core.view.isVisible
import com.example.start.MapeActivity
import com.example.start.NotifikacijeActivity
import com.example.start.home.homepage.HomeActivity
import com.example.start.home.homepage.HomeEventsFragment
import com.example.start.home.homepage.HomeProfileActivity
import com.example.start.home.homepage.HomeUsersFragment
import com.example.start.profile.UserProfileActivity
import com.example.start.shared.data_classes.dtos.search.ProgramYearResponse
import com.example.start.shared.utils.LocaleManager
import com.google.android.material.button.MaterialButton

class SearchFragment : Fragment(R.layout.fragment_search) {

    private lateinit var viewModel: SearchViewModel
    private lateinit var btnUsers: MaterialButton
    private lateinit var btnEvents: MaterialButton

    private var userSearchFragment: UserSearchFragment? = null
    private var eventSearchFragment: EventSearchFragment? = null


    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(requireContext())
        super.onViewCreated(view, savedInstanceState)


        // ------------------------------- nov kod ------------------------
        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]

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
        // ----------------------------------------------------------------

    }

    // ----------------------------------------------- NOV KOD ------------------------
    private fun setTabSelected(isUsers: Boolean) {
        val purple = ContextCompat.getColor(requireContext(), R.color.purple_figma)
        val white = ContextCompat.getColor(requireContext(), R.color.white)

        if (isUsers) {
            updateButtonStyle(btnUsers, isSelected = true, purple, white)
            updateButtonStyle(btnEvents, isSelected = false, purple, white)

            if (userSearchFragment == null) {
                userSearchFragment = UserSearchFragment()
            }
            showChildFragment(userSearchFragment!!)
        } else {
            updateButtonStyle(btnUsers, isSelected = false, purple, white)
            updateButtonStyle(btnEvents, isSelected = true, purple, white)

            if (eventSearchFragment == null) {
                eventSearchFragment = EventSearchFragment()
            }
            showChildFragment(eventSearchFragment!!)
        }
    }

    private fun showChildFragment(fragment: Fragment) {
        val transaction = childFragmentManager.beginTransaction()

        // 1. Sakrij sve fragmente koji su trenutno u childFragmentManager-u
        childFragmentManager.fragments.forEach {
            transaction.hide(it)
        }

        // 2. Ako fragment nikada nije dodat, dodaj ga. Ako jeste, samo ga prikaži.
        if (!fragment.isAdded) {
            transaction.add(R.id.childFragmentContainer, fragment)
        } else {
            transaction.show(fragment)
        }

        transaction.commit()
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
        headerLayout.findViewById<TextView>(R.id.usernameText).text = user.firstName

        val openProfileClick = View.OnClickListener {
            val intent = Intent(requireContext(), UserProfileActivity::class.java)
            // Koristimo launcher iz HomeActivity da bismo imali refresh pri povratku
            (activity as? HomeActivity)?.profileLauncher?.launch(intent)
        }

        profileImage.setOnClickListener(openProfileClick)
        headerLayout.findViewById<TextView>(R.id.usernameText).setOnClickListener(openProfileClick)


//        val imageUrl = user.profileImageUrl?.let { "http://192.168.1.50:5050$it" }
        val imageUrl = user.profileImageUrl?.let {
//            "http://softeng.pmf.kg.ac.rs:10000$it"
            "http://192.168.1.50:5050$it" // zare
//            "http://192.168.1.7:5050$it" // ana
        }
        Glide.with(requireContext())
            .load(imageUrl)
            .placeholder(R.drawable.account_pic)
            .error(R.drawable.account_pic)
            .circleCrop()
            .into(profileImage)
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
            .setTitle("Napuštanje aplikacije")
            .setMessage("Da li ste sigurni da želite da izađete? ")
            .setPositiveButton("Da") { _, _ -> requireActivity().finish() }
            .setNegativeButton("Ne", null)
            .show()
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

}