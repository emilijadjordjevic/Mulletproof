package com.example.start.home.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.cardview.widget.CardView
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
import com.example.start.shared.storage.SessionManager
import de.hdodenhof.circleimageview.CircleImageView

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

        val cvFilterToggle = view.findViewById<CardView>(R.id.cvFilterToggle)
        val filterPanel = view.findViewById<NestedScrollView>(R.id.filterPanel) // Novi panel iz XML-a
        val viewDimmer = view.findViewById<View>(R.id.viewDimmer) // Zatamnjenje
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnApplyFull = view.findViewById<Button>(R.id.btnApplyFull)


        val spinnerCity = view.findViewById<Spinner>(R.id.spinnerCityFull)
        val spinnerActivity = view.findViewById<Spinner>(R.id.spinnerActivityFull)
        val spinnerUni = view.findViewById<Spinner>(R.id.spinnerUni)


        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]


        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user?.let { updateHeader(it) }
        }

        viewModel.otherUsers.observe(viewLifecycleOwner) { users ->
            userAdapter.updateUsers(users)
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        }

        if (viewModel.currentUser.value == null) {
            viewModel.fetchCurrentUser()
        }

        val onBackPressedCallback = object : androidx.activity.OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {

                filterPanel?.visibility = View.GONE
                viewDimmer?.visibility = View.GONE
                this.isEnabled = false
            }
        }

//        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, onBackPressedCallback)

        val btnCloseFilter = view.findViewById<ImageView>(R.id.btnCloseFilter)

        btnCloseFilter?.setOnClickListener {
            filterPanel?.visibility = View.GONE
            viewDimmer?.visibility = View.GONE

            onBackPressedCallback.isEnabled = false
        }

        // --- Setup Spinnera ---
        val gradovi = listOf("Izaberi grad", "Beograd", "Kragujevac", "Niš", "Novi Sad")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, gradovi)
        spinnerCity?.adapter = spinnerAdapter



        cvFilterToggle?.setOnClickListener {

            viewDimmer?.visibility = View.VISIBLE
            filterPanel?.visibility = View.VISIBLE

            onBackPressedCallback.isEnabled = true
        }


        viewDimmer?.setOnClickListener {
            viewDimmer.visibility = View.GONE
            filterPanel?.visibility = View.GONE

            onBackPressedCallback.isEnabled = false
        }

        // Real-time pretraga (Kucanje u polje)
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

        // Primena filtera
        btnApplyFull?.setOnClickListener {
            try {
                val sessionManager = SessionManager(requireContext())
                val currentUserId = sessionManager.getUserId() ?: ""


                val selectedCity = if (spinnerCity.selectedItemPosition > 0) {
                    spinnerCity.selectedItem.toString()
                } else null

                val filters = UserSearchRequestDto(
                    city = selectedCity
                    // ostali parametri (activity, university, gender...)
                )

                viewModel.performSearch(currentUserId, filters)


                filterPanel?.visibility = View.GONE
                viewDimmer?.visibility = View.GONE

                onBackPressedCallback.isEnabled = false

            } catch (e: Exception) {
                Log.e("SearchError", "Greška: ${e.message}")
                Toast.makeText(requireContext(), "Došlo je do greške", Toast.LENGTH_SHORT).show()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

                // Da li su filteri trenutno vidljivi
                if (filterPanel?.visibility == View.VISIBLE) {

                    filterPanel.visibility = View.GONE
                    viewDimmer?.visibility = View.GONE
                } else {
                    // Ako nisu
                    android.app.AlertDialog.Builder(requireContext())
                        .setTitle("Napuštanje aplikacije")
                        .setMessage("Da li ste sigurni da želite da izađete?")
                        .setPositiveButton("Da") { _, _ ->
                            requireActivity().finish()
                        }
                        .setNegativeButton("Ne", null)
                        .show()
                }
            }
        })
    }

    private fun updateHeader(user: UserProfileDto1) {
        val headerLayout = requireView().findViewById<LinearLayout>(R.id.headerLayout)
        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)
        val usernameText = headerLayout.findViewById<TextView>(R.id.usernameText)
        usernameText.text = user.firstName

        val imageUrl = user.profileImageUrl?.let {
            "http://192.168.1.50:5050$it"
        }

        Glide.with(requireContext())
            .load(imageUrl)
            .error(R.drawable.account_pic)
            .circleCrop()
            .into(profileImage)
    }
}