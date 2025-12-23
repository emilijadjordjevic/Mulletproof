package com.example.start.home.search

import android.os.Bundle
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
import com.example.start.home.homepage.UserAdapter
import com.example.start.home.homepage.UserProfileDto1
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.UserProfileDto
import de.hdodenhof.circleimageview.CircleImageView

class SearchFragment : Fragment(R.layout.fragment_home) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var viewModel: SearchViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.usersRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        userAdapter = UserAdapter(mutableListOf())
        recyclerView.adapter = userAdapter

        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]

        // Observe current user for header
        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user?.let { updateHeader(it) }
        }

        // Observe other users for RecyclerView
        viewModel.otherUsers.observe(viewLifecycleOwner) { users ->
            userAdapter.updateUsers(users)
        }

        // Observe errors
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        }

        if (viewModel.currentUser.value == null) {
            viewModel.fetchCurrentUser()
        }
    }

    private fun updateHeader(user: UserProfileDto1) {
        val headerLayout = requireView().findViewById<LinearLayout>(R.id.headerLayout)
        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)
        val usernameText = headerLayout.findViewById<TextView>(R.id.usernameText)
        usernameText.text = user.firstName

        val imageUrl = user.profileImageUrl?.let {
            "http://192.168.1.50:5050$it"
        }

        Glide.with(requireContext()).load(imageUrl).error(R.drawable.account_pic).circleCrop().into(profileImage)
    }
}
