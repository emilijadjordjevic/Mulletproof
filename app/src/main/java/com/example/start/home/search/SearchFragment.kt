package com.example.start.home.search

import android.content.Intent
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
import com.example.start.home.homepage.HomeActivity
import com.example.start.home.homepage.HomeProfileActivity
import com.example.start.profile.UserProfileActivity
import com.example.start.shared.data_classes.dtos.search.ProgramYearResponse

class SearchFragment : Fragment(R.layout.fragment_search) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var viewModel: SearchViewModel

    private lateinit var filterPanel: NestedScrollView
    private lateinit var viewDimmer: View


    private lateinit var spinnerCity: Spinner
    private lateinit var spinnerActivity: Spinner
    private lateinit var spinnerUni: Spinner
    private lateinit var spinnerFaculty: Spinner
    private lateinit var spinnerProgram: Spinner
    private lateinit var spinnerYear: Spinner
    private var selectedGender: Gender? = null
    private lateinit var btnResetFilters: TextView
    private lateinit var swipeRefresh: androidx.swiperefreshlayout.widget.SwipeRefreshLayout




    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val cvFilterToggle = view.findViewById<CardView>(R.id.cvFilterToggle)
        filterPanel = view.findViewById(R.id.filterPanel)
        viewDimmer = view.findViewById(R.id.viewDimmer)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnApplyFull = view.findViewById<Button>(R.id.btnApplyFull)
        val btnCloseFilter = view.findViewById<ImageView>(R.id.btnCloseFilter)

        val btnMale = view.findViewById<Button>(R.id.btnMaleFull)
        val btnFemale = view.findViewById<Button>(R.id.btnFemaleFull)
        val btnOther = view.findViewById<Button>(R.id.btnOtherFull)

        btnResetFilters = view.findViewById(R.id.btnResetFilters)
        setupResetButton()


        spinnerCity = view.findViewById(R.id.spinnerCityFull)
        spinnerActivity = view.findViewById(R.id.spinnerActivityFull)
        spinnerUni = view.findViewById(R.id.spinnerUni)
        spinnerFaculty = view.findViewById(R.id.spinnerFaculty)
        spinnerProgram = view.findViewById(R.id.spinnerLevel)
        spinnerYear = view.findViewById(R.id.spinnerYear)

        recyclerView = view.findViewById(R.id.usersRecyclerView)


        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        userAdapter = UserAdapter(mutableListOf()) { user ->
            // Pozivamo metodu iz HomeActivity
            (activity as? HomeActivity)?.openUserProfile(user)
        }
        recyclerView.adapter = userAdapter


        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]


        setupObservers()


        if (viewModel.currentUser.value == null) viewModel.fetchCurrentUser()
        viewModel.loadInitialData()


        val gradovi = listOf("Izaberi grad", "Beograd", "Kragujevac", "Niš", "Novi Sad", "Novi Pazar")

        val cityAdapter = object : ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, gradovi) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(resources.getColor(R.color.purple_figma, null))
                return v
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = LayoutInflater.from(context).inflate(R.layout.spinner_dropdown_item, parent, false) as TextView
                view.text = gradovi[position]
                return view
            }
        }
        spinnerCity.adapter = cityAdapter

//        spinnerCity.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, gradovi)


        setupChainListeners()


        setupFilterPanelUI(cvFilterToggle, btnCloseFilter)


        setupSearchTextWatcher(etSearch)


        btnApplyFull.setOnClickListener {
            applyFilters(closePanel = true)
        }

        btnMale.setOnClickListener {
            if (selectedGender == Gender.Male) {

                selectedGender = null
                btnMale.setBackgroundResource(R.drawable.gender_button_default)
                btnMale.setTextColor(resources.getColor(R.color.black))
            } else {
                selectedGender = Gender.Male

                btnMale.setBackgroundResource(R.drawable.gender_button_selected)
                btnMale.setTextColor(resources.getColor(R.color.white))

                btnFemale.setBackgroundResource(R.drawable.gender_button_default)
                btnFemale.setTextColor(resources.getColor(R.color.black))

                btnOther.setBackgroundResource(R.drawable.gender_button_default)
                btnOther.setTextColor(resources.getColor(R.color.black, null))
            }
        }

        btnFemale.setOnClickListener {
            if (selectedGender == Gender.Female) {
                selectedGender = null
                btnFemale.setBackgroundResource(R.drawable.gender_button_default)
                btnFemale.setTextColor(resources.getColor(R.color.black))
            } else {
                selectedGender = Gender.Female

                btnFemale.setBackgroundResource(R.drawable.gender_button_selected)
                btnFemale.setTextColor(resources.getColor(R.color.white))

                btnMale.setBackgroundResource(R.drawable.gender_button_default)
                btnMale.setTextColor(resources.getColor(R.color.black))

                btnOther.setBackgroundResource(R.drawable.gender_button_default)
                btnOther.setTextColor(resources.getColor(R.color.black, null))
            }
        }

        btnOther.setOnClickListener {
            if (selectedGender == Gender.Other) {
                selectedGender = null
                btnOther.setBackgroundResource(R.drawable.gender_button_default)
                btnOther.setTextColor(resources.getColor(R.color.black, null))
            } else {
                selectedGender = Gender.Other

                btnOther.setBackgroundResource(R.drawable.gender_button_selected)
                btnOther.setTextColor(resources.getColor(R.color.white, null))

                btnMale.setBackgroundResource(R.drawable.gender_button_default)
                btnMale.setTextColor(resources.getColor(R.color.black, null))
                btnFemale.setBackgroundResource(R.drawable.gender_button_default)
                btnFemale.setTextColor(resources.getColor(R.color.black, null))
            }
        }

        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        swipeRefresh.setColorSchemeResources(R.color.purple_figma)

        swipeRefresh.setOnRefreshListener {

            viewModel.fetchCurrentUser(false)
            applyFilters(closePanel = false)
//            viewModel.loadInitialData()

//            applyFilters()
        }


        // Back Handling
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (filterPanel.isVisible) {
                    closeFilter()
                } else {
                    isEnabled = false
//                    requireActivity().onBackPressedDispatcher.onBackPressed()
                    android.app.AlertDialog.Builder(requireContext())
                        .setTitle("Napuštanje aplikacije")
                        .setMessage("Da li ste sigurni da želite da izađete?")
                        .setPositiveButton("Da") { _, _ ->
                            requireActivity().finish() // Zatvara celu aktivnost (izlazi iz aplikacije)
                        }
                        .setNegativeButton("Ne", null)
                        .show()
                }
            }
        })
    }

    private fun applyLocalFilter(searchText: String) {
        val allUsers = viewModel.otherUsers.value ?: emptyList()

        val filteredList = if (searchText.isEmpty()) {
            allUsers
        } else {
            allUsers.filter { user ->
                user.firstName?.contains(searchText, ignoreCase = true) == true ||
                        user.lastName?.contains(searchText, ignoreCase = true) == true
            }
        }
        userAdapter.updateUsers(filteredList)
    }

    private fun setupResetButton() {
        btnResetFilters.setOnClickListener {


            spinnerCity.setSelection(0)
            spinnerActivity.setSelection(0)
            spinnerUni.setSelection(0)

            viewModel.loadAllFaculties()
            clearSpinner(spinnerProgram, "Izaberi program")
            clearSpinner(spinnerYear, "Izaberi godinu")

            selectedGender = null
            val btnMale = requireView().findViewById<Button>(R.id.btnMaleFull)
            val btnFemale = requireView().findViewById<Button>(R.id.btnFemaleFull)
            val btnOther = requireView().findViewById<Button>(R.id.btnOtherFull)

            btnMale.setBackgroundResource(R.drawable.gender_button_default)
            btnMale.setTextColor(resources.getColor(R.color.black, null))
            btnFemale.setBackgroundResource(R.drawable.gender_button_default)
            btnFemale.setTextColor(resources.getColor(R.color.black, null))
            btnOther.setBackgroundResource(R.drawable.gender_button_default)
            btnOther.setTextColor(resources.getColor(R.color.black, null))
            // polje za tekst pretrage
//            requireView().findViewById<EditText>(R.id.etSearch).text?.clear()

            Log.d("SEARCH_DEBUG", "Filteri resetovani")
//            applyFilters()

            val sessionManager = SessionManager(requireContext())
            val currentUserId = sessionManager.getUserId() ?: ""

            val emptyFilters = UserSearchRequestDto(
                universityId = null,
                facultyId = null,
                programId = null,
                studyYearId = null,
                city = null,
                gender = null,
                optionId = null
            )

            viewModel.performSearch(currentUserId, emptyFilters)

            // closeFilter()
            recyclerView.scrollToPosition(0)

        }
    }

    private fun setupObservers() {
        viewModel.currentUser.observe(viewLifecycleOwner) { it?.let { updateHeader(it) } }

        viewModel.otherUsers.observe(viewLifecycleOwner) {
            applyLocalFilter(viewModel.currentSearchText)

            swipeRefresh.isRefreshing = false
        }

        viewModel.error.observe(viewLifecycleOwner) {
            it?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()

                swipeRefresh.isRefreshing = false
            }
        }

        viewModel.universities.observe(viewLifecycleOwner) {
            setupSearchOptionSpinner(spinnerUni, it, "Izaberi univerzitet")
        }
        viewModel.faculties.observe(viewLifecycleOwner) {
            setupSearchOptionSpinner(spinnerFaculty, it, "Izaberi fakultet")
        }
        viewModel.programs.observe(viewLifecycleOwner) {
            setupSearchOptionSpinner(spinnerProgram, it, "Izaberi program")
        }
        viewModel.years.observe(viewLifecycleOwner) {
            setupSearchOptionSpinner(spinnerYear, it, "Izaberi godinu")
        }
        viewModel.activities.observe(viewLifecycleOwner) {
            setupSearchOptionSpinner(spinnerActivity, it, "Izaberi aktivnost")
        }
    }



    private fun setupChainListeners() {

        spinnerUni.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerUni.selectedItem as? SearchOption

                if (selected != null && selected.id.isNotEmpty()) {

                    viewModel.loadFaculties(selected.id)
                } else {

                    viewModel.loadAllFaculties()

                    clearSpinner(spinnerProgram, "Izaberi program")
                    clearSpinner(spinnerYear, "Izaberi godinu")
                }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }


        spinnerFaculty.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerFaculty.selectedItem as? SearchOption
                if (selected != null && selected.id.isNotEmpty()) {
                    viewModel.loadPrograms(selected.id)
                } else {
                    clearSpinner(spinnerProgram, "Izaberi program")
                    clearSpinner(spinnerYear, "Izaberi godinu")
                }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }


        spinnerProgram.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerProgram.selectedItem as? SearchOption
                if (selected != null && selected.id.isNotEmpty()) {
                    viewModel.loadYears(selected.id)
                } else {
                    clearSpinner(spinnerYear, "Izaberi godinu")
                }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun clearSpinner(spinner: Spinner, placeholder: String) {
        setupSearchOptionSpinner(spinner, emptyList(), placeholder)
    }

    private fun applyFilters(closePanel: Boolean = true) {
        val sessionManager = SessionManager(requireContext())
        val currentUserId = sessionManager.getUserId() ?: ""


        val selectedUni = spinnerUni.selectedItem as? SearchOption
        val selectedFac = spinnerFaculty.selectedItem as? SearchOption
        val selectedProg = spinnerProgram.selectedItem as? SearchOption
        val selectedYear = spinnerYear.selectedItem as? SearchOption
        val selectedActivity = spinnerActivity.selectedItem as? SearchOption

        Log.d("jovan", selectedGender.toString())

        val filters = UserSearchRequestDto(
            universityId = if (selectedUni?.id?.isNullOrEmpty() == false) selectedUni.id else null,
            facultyId = if (selectedFac?.id?.isNullOrEmpty() == false) selectedFac.id else null,
            programId = if (selectedProg?.id?.isNullOrEmpty() == false) selectedProg.id else null,
            studyYearId = if (selectedYear?.id?.isNullOrEmpty() == false) selectedYear.id else null,
            city = if (spinnerCity.selectedItemPosition > 0) spinnerCity.selectedItem.toString() else null,
            gender = selectedGender,
            optionId = if (selectedActivity?.id?.isNullOrEmpty() == false) selectedActivity.id.toIntOrNull() else null
        )


        viewModel.performSearch(currentUserId, filters)


        if (closePanel) {
            closeFilter()
        }

        recyclerView.scrollToPosition(0)
    }

    private fun setupSearchOptionSpinner(spinner: Spinner, items: List<SearchOption>, placeholder: String) {
        // LOG ZA DEBUG: Vidi da li funkcija uopšte dobija stavke za Godinu
        Log.d("SPINNER_DEBUG", "Punim spinner: ${placeholder}, broj stavki: ${items.size}")

        val listWithPlaceholder = mutableListOf(SearchOption(id = "", name = placeholder))
        listWithPlaceholder.addAll(items)

        val adapter = object : ArrayAdapter<SearchOption>(requireContext(), android.R.layout.simple_spinner_item, listWithPlaceholder) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.text = listWithPlaceholder[position].name
                v.setTextColor(resources.getColor(R.color.purple_figma, null)) // Tvoja ljubičasta
                return v
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = LayoutInflater.from(context).inflate(R.layout.spinner_dropdown_item, parent, false) as TextView
                view.text = listWithPlaceholder[position].name
                view.setTextColor(resources.getColor(R.color.black, null))
                return view
            }
        }
        spinner.adapter = adapter
    }

    private fun setupYearSpinner(spinner: Spinner, items: List<ProgramYearResponse>, placeholder: String) {
        // LOG ZA DEBUG: Vidi da li funkcija uopšte dobija stavke za Godinu
        Log.d("SPINNER_DEBUG", "Punim spinner: ${placeholder}, broj stavki: ${items.size}")

        val listWithPlaceholder = mutableListOf(
            ProgramYearResponse(
                id = "",
                code = placeholder,
                yearNumber = 0, // Placeholder nema godinu
                level = ""
            )
        )
        listWithPlaceholder.addAll(items)

        val adapter = object : ArrayAdapter<ProgramYearResponse>(requireContext(), android.R.layout.simple_spinner_item, listWithPlaceholder) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.text = listWithPlaceholder[position].code
                v.setTextColor(resources.getColor(R.color.purple_figma, null)) // Tvoja ljubičasta
                return v
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = LayoutInflater.from(context).inflate(R.layout.spinner_dropdown_item, parent, false) as TextView
                view.text = listWithPlaceholder[position].code
                view.setTextColor(resources.getColor(R.color.black, null))
                return view
            }
        }
        spinner.adapter = adapter
    }

    private fun setupFilterPanelUI(toggle: CardView, close: ImageView) {
        toggle.setOnClickListener {
            viewDimmer.visibility = View.VISIBLE
            filterPanel.visibility = View.VISIBLE
        }
        val closeAction = View.OnClickListener { closeFilter() }
        close.setOnClickListener(closeAction)
        viewDimmer.setOnClickListener(closeAction)
    }

    private fun closeFilter() {
        filterPanel.visibility = View.GONE
        viewDimmer.visibility = View.GONE
    }

    private fun setupSearchTextWatcher(etSearch: EditText) {
        etSearch.setText(viewModel.currentSearchText)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                viewModel.currentSearchText = query // Snimi u ViewModel
                applyLocalFilter(query) // Filtriraj odmah
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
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


}