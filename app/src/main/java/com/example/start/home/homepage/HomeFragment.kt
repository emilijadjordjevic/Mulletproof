package com.example.start.home.homepage

import android.content.Intent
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
import com.example.start.MapeActivity
import com.example.start.NotifikacijeActivity
import com.example.start.profile.UserProfileActivity

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var viewModel: HomeViewModel


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val swipeRefresh = view.findViewById<androidx.swiperefreshlayout.widget.SwipeRefreshLayout>(R.id.swipeRefresh)

        swipeRefresh.setColorSchemeResources(R.color.purple_figma)

        swipeRefresh.setOnRefreshListener {
            viewModel.fetchCurrentUser()
        }

        recyclerView = view.findViewById(R.id.usersRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        userAdapter = UserAdapter(mutableListOf()) { user ->
            // Pozivamo metodu iz HomeActivity
            (activity as? HomeActivity)?.openUserProfile(user)
        }
        recyclerView.adapter = userAdapter

        viewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]

        // Observe current user for header
        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user?.let { updateHeader(it) }
        }

        // Observe filtered users for RecyclerView
        viewModel.filteredUsers.observe(viewLifecycleOwner) { users ->
            userAdapter.updateUsers(users)

            swipeRefresh.isRefreshing = false
        }

        // Observe errors
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Log.d("Greska", it)
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                swipeRefresh.isRefreshing = false
            }
        }


        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Napuštanje aplikacije")
                    .setMessage("Da li ste sigurni da želite da izađete? ")
                    .setPositiveButton("Da") { _, _ ->
                        requireActivity().finish()
                    }
                    .setNegativeButton("Ne", null)
                    .show()
            }
        })
    }

    private fun updateHeader(user: UserProfileDto1) {
        val headerLayout = requireView().findViewById<LinearLayout>(R.id.headerLayout)
        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)
        val usernameText = headerLayout.findViewById<TextView>(R.id.usernameText)
        usernameText.text = user.firstName

        val openProfileClick = View.OnClickListener {
            val intent = Intent(requireContext(), UserProfileActivity::class.java)
            // Koristimo launcher iz HomeActivity da bismo imali refresh pri povratku
            (activity as? HomeActivity)?.profileLauncher?.launch(intent)
        }

        profileImage.setOnClickListener(openProfileClick)
        usernameText.setOnClickListener(openProfileClick)

        val notificationBtn = headerLayout.findViewById<FrameLayout>(R.id.notificationBtn)
        notificationBtn.setOnClickListener {
            val intent = Intent(requireContext(), NotifikacijeActivity::class.java)
            startActivity(intent)
        }
        val mapaBtn = headerLayout.findViewById<FrameLayout>(R.id.mapaBtn)
        mapaBtn.setOnClickListener {
            val intent = Intent(requireContext(), MapeActivity::class.java)
            startActivity(intent)
        }

        val imageUrl = user.profileImageUrl?.let {
//            "http://softeng.pmf.kg.ac.rs:10000$it"
            "http://192.168.1.50:5050$it" // zare
//            "http://192.168.1.7:5050$it" // ana

        }

        Glide.with(requireContext()).load(imageUrl).error(R.drawable.account_pic).circleCrop().into(profileImage)

    }
}
