package com.example.start.home.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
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
import com.example.start.shared.data_classes.dtos.search.SearchOption
import com.example.start.shared.storage.SessionManager
import de.hdodenhof.circleimageview.CircleImageView

class SearchFragment : Fragment(R.layout.fragment_search) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var viewModel: SearchViewModel

    private lateinit var filterPanel: NestedScrollView
    private lateinit var viewDimmer: View

    // Spinner reference
    private lateinit var spinnerCity: Spinner
    private lateinit var spinnerActivity: Spinner
    private lateinit var spinnerUni: Spinner
    private lateinit var spinnerFaculty: Spinner
    private lateinit var spinnerProgram: Spinner
    private lateinit var spinnerYear: Spinner

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicijalizacija UI komponenti
        val cvFilterToggle = view.findViewById<CardView>(R.id.cvFilterToggle)
        filterPanel = view.findViewById(R.id.filterPanel)
        viewDimmer = view.findViewById(R.id.viewDimmer)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnApplyFull = view.findViewById<Button>(R.id.btnApplyFull)
        val btnCloseFilter = view.findViewById<ImageView>(R.id.btnCloseFilter)

        // Povezivanje Spinnera iz tvog XML-a
        spinnerCity = view.findViewById(R.id.spinnerCityFull)
        spinnerActivity = view.findViewById(R.id.spinnerActivityFull)
        spinnerUni = view.findViewById(R.id.spinnerUni)
        spinnerFaculty = view.findViewById(R.id.spinnerFaculty)
        spinnerProgram = view.findViewById(R.id.spinnerLevel) // U XML-u ti je ID spinnerLevel za programe
        spinnerYear = view.findViewById(R.id.spinnerYear)

        recyclerView = view.findViewById(R.id.usersRecyclerView)

        // RecyclerView Setup
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        userAdapter = UserAdapter(mutableListOf())
        recyclerView.adapter = userAdapter

        // ViewModel Setup
        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]

        // --- OBSERVERS ---
        setupObservers()

        // Inicijalno učitavanje podataka
        if (viewModel.currentUser.value == null) viewModel.fetchCurrentUser()
        viewModel.loadInitialData() // Učitava univerzitete i aktivnosti

        // Gradovi (Staticni spinner)
        val gradovi = listOf("Izaberi grad", "Beograd", "Kragujevac", "Niš", "Novi Sad", "Novi Pazar")
        spinnerCity.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, gradovi)

        // --- LANČANA LOGIKA (Selection Listeners) ---
        setupChainListeners()

        // --- UI LOGIKA (Otvaranje/Zatvaranje filtera) ---
        setupFilterPanelUI(cvFilterToggle, btnCloseFilter)

        // --- PRETRAGA (TextWatcher) ---
        setupSearchTextWatcher(etSearch)

        // --- APPLY FILTER DUGME ---
        btnApplyFull.setOnClickListener {
            applyFilters()
        }

        // Back Handling
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (filterPanel.visibility == View.VISIBLE) {
                    closeFilter()
                } else {
                    isEnabled = false
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun setupObservers() {
        viewModel.currentUser.observe(viewLifecycleOwner) { it?.let { updateHeader(it) } }
        viewModel.otherUsers.observe(viewLifecycleOwner) { userAdapter.updateUsers(it) }
        viewModel.error.observe(viewLifecycleOwner) { it?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() } }

        // Posmatranje podataka za spinnere
        viewModel.universities.observe(viewLifecycleOwner) { setupSearchOptionSpinner(spinnerUni, it) }
        viewModel.faculties.observe(viewLifecycleOwner) { setupSearchOptionSpinner(spinnerFaculty, it) }
        viewModel.programs.observe(viewLifecycleOwner) { setupSearchOptionSpinner(spinnerProgram, it) }
        viewModel.years.observe(viewLifecycleOwner) { setupSearchOptionSpinner(spinnerYear, it) }
        viewModel.activities.observe(viewLifecycleOwner) { setupSearchOptionSpinner(spinnerActivity, it) }
    }

    private fun setupChainListeners() {
        // Kada se izabere Univerzitet -> Učitaj Fakultete
        spinnerUni.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerUni.selectedItem as? SearchOption
                selected?.let { viewModel.loadFaculties(it.id) }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        // Kada se izabere Fakultet -> Učitaj Programe
        spinnerFaculty.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerFaculty.selectedItem as? SearchOption
                selected?.let { viewModel.loadPrograms(it.id) }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        // Kada se izabere Program -> Učitaj Godine
        spinnerProgram.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerProgram.selectedItem as? SearchOption
                selected?.let { viewModel.loadYears(it.id) }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun applyFilters() {
        val sessionManager = SessionManager(requireContext())

        // Prikupljanje podataka iz svih spinnera
        val selectedCity = if (spinnerCity.selectedItemPosition > 0) spinnerCity.selectedItem.toString() else null
        val selectedActivity = spinnerActivity.selectedItem as? SearchOption
        val selectedUni = spinnerUni.selectedItem as? SearchOption
        val selectedFaculty = spinnerFaculty.selectedItem as? SearchOption
        val selectedProgram = spinnerProgram.selectedItem as? SearchOption
        val selectedYear = spinnerYear.selectedItem as? SearchOption

        val filters = UserSearchRequestDto(
            city = selectedCity,
            universityId = selectedUni?.id,
            facultyId = selectedFaculty?.id,
            programId = selectedProgram?.id,
            studyYearId = selectedYear?.id,
            optionId = selectedActivity?.id?.toIntOrNull() // Pretvaramo u Int jer backend za aktivnosti obično prima Int
        )

        viewModel.performSearch(sessionManager.getUserId() ?: "", filters)
        closeFilter()
    }

    private fun setupSearchOptionSpinner(spinner: Spinner, items: List<SearchOption>) {
        // Ako je lista prazna, ne postavljaj adapter
        if (items.isEmpty()) return

        val adapter = object : ArrayAdapter<SearchOption>(requireContext(), android.R.layout.simple_spinner_item, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.text = items[position].name
                return v
            }
            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getDropDownView(position, convertView, parent) as TextView
                v.text = items[position].name
                return v
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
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
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val searchText = s.toString()
                val users = viewModel.otherUsers.value ?: emptyList()
                userAdapter.updateUsers(users.filter {
                    it.firstName.contains(searchText, ignoreCase = true) ||
                            it.lastName?.contains(searchText, ignoreCase = true) == true
                })
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun updateHeader(user: UserProfileDto1) {
        val headerLayout = requireView().findViewById<LinearLayout>(R.id.headerLayout)
        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)
        headerLayout.findViewById<TextView>(R.id.usernameText).text = user.firstName

        val imageUrl = user.profileImageUrl?.let { "http://192.168.1.50:5050$it" }
        Glide.with(requireContext())
            .load(imageUrl)
            .placeholder(R.drawable.account_pic)
            .error(R.drawable.account_pic)
            .circleCrop()
            .into(profileImage)
    }
}