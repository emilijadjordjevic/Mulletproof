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

    private lateinit var filterPanel: NestedScrollView
    private lateinit var viewDimmer: View

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cvFilterToggle = view.findViewById<CardView>(R.id.cvFilterToggle)
        filterPanel = view.findViewById(R.id.filterPanel)
        viewDimmer = view.findViewById(R.id.viewDimmer)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnApplyFull = view.findViewById<Button>(R.id.btnApplyFull)
        val btnCloseFilter = view.findViewById<ImageView>(R.id.btnCloseFilter)
        val spinnerCity = view.findViewById<Spinner>(R.id.spinnerCityFull)
        recyclerView = view.findViewById(R.id.usersRecyclerView)

        // RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        userAdapter = UserAdapter(mutableListOf())
        recyclerView.adapter = userAdapter

        // ViewModel
        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]

        viewModel.currentUser.observe(viewLifecycleOwner) { it?.let { updateHeader(it) } }
        viewModel.otherUsers.observe(viewLifecycleOwner) { userAdapter.updateUsers(it) }
        viewModel.error.observe(viewLifecycleOwner) { it?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() } }

        if (viewModel.currentUser.value == null) viewModel.fetchCurrentUser()

        // Spinner
        val gradovi = listOf("Izaberi grad", "Beograd", "Kragujevac", "Niš", "Novi Sad")
        spinnerCity.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, gradovi)

        // 🔥 BACK HANDLING — GARANTOVANO RADI
        val backCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // PROVERA: Da li je ovaj fragment uopšte prikazan korisniku?
                // Pošto koristiš .show() i .hide(), isVisible proverava da li je fragment skriven
                if (!isVisible) {
                    isEnabled = false // Deaktiviraj ovaj callback
                    requireActivity().onBackPressedDispatcher.onBackPressed() // Prosledi sistemu dalje
                    isEnabled = true // Vrati ga za sledeći put
                    return
                }

                // Logika za filtere (sada radi samo ako se Search vidi)
                if (filterPanel.visibility == View.VISIBLE) {
                    filterPanel.visibility = View.GONE
                    viewDimmer.visibility = View.GONE
                } else {
                    android.app.AlertDialog.Builder(requireContext())
                        .setTitle("Izlaz")
                        .setMessage("Da li želite da napustite aplikaciju?")
                        .setPositiveButton("Da") { _, _ -> requireActivity().finish() }
                        .setNegativeButton("Ne", null)
                        .show()
                }
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backCallback)

        // Otvaranje filtera
        cvFilterToggle.setOnClickListener {
            viewDimmer.visibility = View.VISIBLE
            filterPanel.visibility = View.VISIBLE
        }

        // Zatvaranje filtera
        val closeAction = View.OnClickListener {
            filterPanel.visibility = View.GONE
            viewDimmer.visibility = View.GONE
        }
        btnCloseFilter.setOnClickListener(closeAction)
        viewDimmer.setOnClickListener(closeAction)

        // Search text
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val searchText = s.toString()
                val users = viewModel.otherUsers.value ?: emptyList()
                userAdapter.updateUsers(users.filter {
                    it.firstName.contains(searchText, ignoreCase = true)
                })
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Apply filter
        btnApplyFull.setOnClickListener {
            val sessionManager = SessionManager(requireContext())
            val selectedCity = if (spinnerCity.selectedItemPosition > 0) spinnerCity.selectedItem.toString() else null

            viewModel.performSearch(
                sessionManager.getUserId() ?: "",
                UserSearchRequestDto(city = selectedCity)
            )

            filterPanel.visibility = View.GONE
            viewDimmer.visibility = View.GONE
        }
    }

    private fun updateHeader(user: UserProfileDto1) {
        val headerLayout = requireView().findViewById<LinearLayout>(R.id.headerLayout)
        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)

        headerLayout.findViewById<TextView>(R.id.usernameText).text = user.firstName

        val imageUrl = user.profileImageUrl?.let { "http://192.168.1.50:5050$it" }
        Glide.with(requireContext())
            .load(imageUrl)
            .error(R.drawable.account_pic)
            .circleCrop()
            .into(profileImage)
    }
}
