package com.example.start.home.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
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
import com.example.start.shared.data_classes.enums.Gender
import com.example.start.shared.storage.SessionManager
import de.hdodenhof.circleimageview.CircleImageView
import androidx.core.view.isVisible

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
    private var selectedGender: Gender? = null



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicijalizacija UI komponenti
        val cvFilterToggle = view.findViewById<CardView>(R.id.cvFilterToggle)
        filterPanel = view.findViewById(R.id.filterPanel)
        viewDimmer = view.findViewById(R.id.viewDimmer)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnApplyFull = view.findViewById<Button>(R.id.btnApplyFull)
        val btnCloseFilter = view.findViewById<ImageView>(R.id.btnCloseFilter)
        val btnMale = view.findViewById<Button>(R.id.btnMaleFull)
        val btnFemale = view.findViewById<Button>(R.id.btnFemaleFull)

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

        btnMale.setOnClickListener {
            if (selectedGender == Gender.Male) {
                // Ako je već selektovano, poništi (unselect)
                selectedGender = null
                btnMale.setBackgroundResource(R.drawable.gender_button_default) // Tvoj default sivi/beli drawable
                btnMale.setTextColor(resources.getColor(R.color.black))
            } else {
                selectedGender = Gender.Male
                // Oboji muško dugme u ljubičasto, a žensko vrati na default
                btnMale.setBackgroundResource(R.drawable.gender_button_selected)
                btnMale.setTextColor(resources.getColor(R.color.white))

                btnFemale.setBackgroundResource(R.drawable.gender_button_default)
                btnFemale.setTextColor(resources.getColor(R.color.black))
            }
        }

        btnFemale.setOnClickListener {
            if (selectedGender == Gender.Female) {
                selectedGender = null
                btnFemale.setBackgroundResource(R.drawable.gender_button_default)
                btnFemale.setTextColor(resources.getColor(R.color.black))
            } else {
                selectedGender = Gender.Female
                // Oboji žensko dugme u ljubičasto, a muško vrati na default
                btnFemale.setBackgroundResource(R.drawable.gender_button_selected)
                btnFemale.setTextColor(resources.getColor(R.color.white))

                btnMale.setBackgroundResource(R.drawable.gender_button_default)
                btnMale.setTextColor(resources.getColor(R.color.black))
            }
        }


        // Back Handling
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (filterPanel.isVisible) {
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
        viewModel.error.observe(viewLifecycleOwner) {
            it?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        }

        // Posmatranje podataka za spinnere sa dodatim placeholder tekstom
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
        // 1. Univerzitet -> Fakultet
        spinnerUni.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerUni.selectedItem as? SearchOption
                if (selected != null && selected.id.isNotEmpty()) {
                    viewModel.loadFaculties(selected.id)
                } else {
                    // Ako se vrati na "Izaberi...", isprazni sve ispod
                    clearSpinner(spinnerFaculty, "Izaberi fakultet")
                    clearSpinner(spinnerProgram, "Izaberi program")
                    clearSpinner(spinnerYear, "Izaberi godinu")
                }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        // 2. Fakultet -> Program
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

        // 3. Program -> Godina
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

    private fun applyFilters() {
        val sessionManager = SessionManager(requireContext())
        val currentUserId = sessionManager.getUserId() ?: ""

        // Izvlačenje objekata iz spinnera
        val selectedUni = spinnerUni.selectedItem as? SearchOption
        val selectedFac = spinnerFaculty.selectedItem as? SearchOption
        val selectedProg = spinnerProgram.selectedItem as? SearchOption
        val selectedYear = spinnerYear.selectedItem as? SearchOption
        val selectedActivity = spinnerActivity.selectedItem as? SearchOption

        // Kreiranje DTO-a sa proverom id.isNotEmpty()
        // Ako je ID prazan (placeholder), šaljemo null kako bi backend ignorisao taj filter
        val filters = UserSearchRequestDto(
            universityId = if (selectedUni?.id?.isNullOrEmpty() == false) selectedUni.id else null,
            facultyId = if (selectedFac?.id?.isNullOrEmpty() == false) selectedFac.id else null,
            programId = if (selectedProg?.id?.isNullOrEmpty() == false) selectedProg.id else null,
            studyYearId = if (selectedYear?.id?.isNullOrEmpty() == false) selectedYear.id else null,
            city = if (spinnerCity.selectedItemPosition > 0) spinnerCity.selectedItem.toString() else null,
            gender = selectedGender, // Ova varijabla treba da se puni na klik btnMale/btnFemale
            optionId = if (selectedActivity?.id?.isNullOrEmpty() == false) selectedActivity.id.toIntOrNull() else null
        )

        // Slanje zahteva preko ViewModela
        viewModel.performSearch(currentUserId, filters)

        // Zatvaranje filter panela nakon primene
        closeFilter()

        // Opciono: Skroluj RecyclerView na vrh da korisnik vidi nove rezultate
        recyclerView.scrollToPosition(0)
    }

    private fun setupSearchOptionSpinner(spinner: Spinner, items: List<SearchOption>, placeholder: String) {
        val listWithPlaceholder = mutableListOf(SearchOption(id = "", name = placeholder))
        listWithPlaceholder.addAll(items)

        val adapter = object : ArrayAdapter<SearchOption>(requireContext(), android.R.layout.simple_spinner_item, listWithPlaceholder) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.text = listWithPlaceholder[position].name

                // PROMENI R.id u R.color OVDE:
                v.setTextColor(resources.getColor(R.color.purple_figma, null))
                return v
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = LayoutInflater.from(context).inflate(R.layout.spinner_dropdown_item, parent, false) as TextView
                view.text = listWithPlaceholder[position].name
                // Opciono: postavi boju teksta u dropdownu ako želiš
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
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val searchText = s.toString()
                val users = viewModel.otherUsers.value ?: emptyList()
                userAdapter.updateUsers(users.filter {
                    it.firstName!!.contains(searchText, ignoreCase = true) ||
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