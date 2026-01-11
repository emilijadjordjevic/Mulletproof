package com.example.start.home.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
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
import androidx.core.view.isGone
import com.example.start.shared.data_classes.dtos.UserSearchRequestDto
import com.example.start.shared.storage.SessionManager

class SearchFragment : Fragment(R.layout.fragment_search) {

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



        val cvFilterToggle = view.findViewById<CardView>(R.id.cvFilterToggle)
        val cvFilterDetails = view.findViewById<CardView>(R.id.cvFilterDetails)
        val ivFilterArrow = view.findViewById<ImageView>(R.id.ivFilterArrow)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
//        val btnApplyFilters = view.findViewById<Button>(R.id.btnApplyFilters)
//        val spinnerCity = view.findViewById<Spinner>(R.id.spinnerCity)

        // Setup Spinnera
        val gradovi = listOf("Izaberi grad", "Beograd", "Kragujevac", "Niš", "Novi Sad")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, gradovi)
//        spinnerCity?.adapter = spinnerAdapter

        // 1. Logika za širenje filtera (Bezbednija provera)
        cvFilterToggle?.setOnClickListener {
            if (cvFilterDetails?.visibility == View.GONE) {
                cvFilterDetails.visibility = View.VISIBLE
                ivFilterArrow?.rotation = 180f
            } else {
                cvFilterDetails?.visibility = View.GONE
                ivFilterArrow?.rotation = 0f
            }
        }

        // 2. Real-time pretraga
        etSearch?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val searchText = s.toString()
                val currentUsers = viewModel.otherUsers.value ?: emptyList()
                val filteredList = currentUsers.filter {
                    it.firstName.contains(searchText, ignoreCase = true)
                }
                userAdapter.updateUsers(filteredList)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // 3. Primena filtera (Backend)
//        btnApplyFilters?.setOnClickListener {
//            try {
//                val sessionManager = SessionManager(requireContext())
//                val currentUserId = sessionManager.getUserId() ?: ""
//
//                // Uzimamo grad samo ako nije "Izaberi grad" (pozicija 0)
//                val selectedCity = if (spinnerCity.selectedItemPosition > 0) {
//                    spinnerCity.selectedItem.toString()
//                } else null
//
//                val filters = UserSearchRequestDto(
//                    city = selectedCity
//                    // Dodaj ostale filtere ovde
//                )
//
//                viewModel.performSearch(currentUserId, filters)
//
//                // Zatvaranje filtera nakon klika
//                cvFilterDetails?.visibility = View.GONE
//                ivFilterArrow?.rotation = 0f
//
//            } catch (e: Exception) {
//                Log.e("SearchError", "Greška: ${e.message}")
//                Toast.makeText(requireContext(), "Došlo je do greške", Toast.LENGTH_SHORT).show()
//            }
//        }

    }

    private fun updateHeader(user: UserProfileDto1) {
        val headerLayout = requireView().findViewById<LinearLayout>(R.id.headerLayout)
        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)
        val usernameText = headerLayout.findViewById<TextView>(R.id.usernameText)
        usernameText.text = user.firstName

        val imageUrl = user.profileImageUrl?.let {
//            "http://softeng.pmf.kg.ac.rs:10000$it"
            "http://192.168.1.50:5050$it"
        }

        Glide.with(requireContext()).load(imageUrl).error(R.drawable.account_pic).circleCrop().into(profileImage)
    }
}
