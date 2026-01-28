package com.example.start.home.homepage

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.start.R
import com.example.start.shared.utils.LocaleManager

class HomeUsersFragment : Fragment(R.layout.fragment_home_users) {

    private lateinit var userAdapter: UserAdapter
    private lateinit var viewModel: HomeViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(requireContext())
        super.onViewCreated(view, savedInstanceState)


        viewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]

        val swipeRefresh = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)
        swipeRefresh.setColorSchemeResources(R.color.purple_figma)
        swipeRefresh.setOnRefreshListener { viewModel.fetchCurrentUser() }

        val recyclerView = view.findViewById<RecyclerView>(R.id.usersRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        userAdapter = UserAdapter(mutableListOf()) { user ->
            (activity as? HomeActivity)?.openUserProfile(user)
        }
        recyclerView.adapter = userAdapter


        viewModel.filteredUsers.observe(viewLifecycleOwner) { users ->
            userAdapter.updateUsers(users)
            swipeRefresh.isRefreshing = false
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) swipeRefresh.isRefreshing = false
        }
    }
}