package com.example.start.home.search

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.home.homepage.HomeProfileActivity
import com.example.start.home.homepage.UserAdapter
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.UserSearchRequestDto
import com.example.start.shared.data_classes.dtos.search.ProgramYearResponse
import com.example.start.shared.data_classes.dtos.search.SearchOption
import com.example.start.shared.data_classes.enums.Gender
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.utils.LocaleManager

class UserSearchFragment : Fragment(R.layout.fragment_search_user) {

    private val profileLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {

            applyFilters(closePanel = false)
        }
    }
    private lateinit var recyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var viewModel: SearchViewModel

    private lateinit var filterPanel: NestedScrollView
    private lateinit var viewDimmer: View

    private var pendingFacultySelectionId: String? = null
    private var pendingProgramSelectionId: String? = null
    private var pendingYearSelectionId: String? = null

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
        LocaleManager.applySavedLocale(requireContext())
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
//            // Pozivamo metodu iz HomeActivity
//            (activity as? HomeActivity)?.openUserProfile(user)
            val intent = Intent(requireContext(), HomeProfileActivity::class.java)

            val userJson = com.google.gson.Gson().toJson(user)
            intent.putExtra("USER_JSON", userJson)

            profileLauncher.launch(intent)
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
            selectedGender = if (selectedGender == Gender.Male) null else Gender.Male
            updateGenderButtons(btnMale, btnFemale, btnOther)
        }

        btnFemale.setOnClickListener {
            selectedGender = if (selectedGender == Gender.Female) null else Gender.Female
            updateGenderButtons(btnMale, btnFemale, btnOther)
        }

        btnOther.setOnClickListener {
            selectedGender = if (selectedGender == Gender.Other) null else Gender.Other
            updateGenderButtons(btnMale, btnFemale, btnOther)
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
        // KLJUČNA STVAR: Deljeni ViewModel preko requireActivity()
//        val repo = UserRepository(RetrofitInstance.api)
//        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]
//
//        setupRecyclerView(view)
//        setupFilters(view) // Ovde prebaci svu onu logiku sa spinnerima i dugmićima
//        setupObservers()
//
//        viewModel.loadInitialData()
    }

    private fun updateGenderButtons(btnMale: Button, btnFemale: Button, btnOther: Button) {
        btnMale.isSelected = (selectedGender == Gender.Male)
        btnFemale.isSelected = (selectedGender == Gender.Female)
        btnOther.isSelected = (selectedGender == Gender.Other)


        btnMale.setBackgroundResource(if (btnMale.isSelected) R.drawable.gender_button_selected else R.drawable.gender_button_default)
        btnFemale.setBackgroundResource(if (btnFemale.isSelected) R.drawable.gender_button_selected else R.drawable.gender_button_default)
        btnOther.setBackgroundResource(if (btnOther.isSelected) R.drawable.gender_button_selected else R.drawable.gender_button_default)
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

            updateGenderButtons(btnMale, btnFemale, btnOther)
            // polje za tekst pretrage
//            requireView().findViewById<EditText>(R.id.etSearch).text?.clear()

            Log.d("SEARCH_DEBUG", "Filteri resetovani")
//            applyFilters()

            refreshActiveFilterTags()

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
//        viewModel.currentUser.observe(viewLifecycleOwner) { it?.let { updateHeader(it) } }

        viewModel.otherUsers.observe(viewLifecycleOwner) {
            applyLocalFilter(viewModel.currentSearchText)

            swipeRefresh.isRefreshing = false

            refreshActiveFilterTags()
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
//        viewModel.faculties.observe(viewLifecycleOwner) {
//            setupSearchOptionSpinner(spinnerFaculty, it, "Izaberi fakultet")
//        }
        viewModel.faculties.observe(viewLifecycleOwner) { list ->
            setupSearchOptionSpinner(spinnerFaculty, list, "Izaberi fakultet")

            pendingFacultySelectionId?.let { savedId ->
                val index = list.indexOfFirst { it.id == savedId }
                if (index != -1) {
                    spinnerFaculty.setSelection(index + 1)
                }

                pendingFacultySelectionId = null
            }
        }

        viewModel.programs.observe(viewLifecycleOwner) { list ->
            setupSearchOptionSpinner(spinnerProgram, list, "Izaberi program")
            pendingProgramSelectionId?.let { savedId ->
                val index = list.indexOfFirst { it.id == savedId }
                if (index != -1) spinnerProgram.setSelection(index + 1)
                // Ne brišemo odmah ako mislimo da će nam trebati za godine,
                // ali generalno je bezbedno ovde:
                pendingProgramSelectionId = null
            }
        }

        viewModel.years.observe(viewLifecycleOwner) { list ->
            setupSearchOptionSpinner(spinnerYear, list, "Izaberi godinu")
            pendingYearSelectionId?.let { savedId ->
                val index = list.indexOfFirst { it.id == savedId }
                if (index != -1) spinnerYear.setSelection(index + 1)
                pendingYearSelectionId = null
            }
        }

        viewModel.activities.observe(viewLifecycleOwner) {
            setupSearchOptionSpinner(spinnerActivity, it, "Izaberi aktivnost")
        }
    }



    private fun setupChainListeners() {

        spinnerUni.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerUni.selectedItem as? SearchOption

                pendingFacultySelectionId = (spinnerFaculty.selectedItem as? SearchOption)?.id
                pendingProgramSelectionId = (spinnerProgram.selectedItem as? SearchOption)?.id
                pendingYearSelectionId = (spinnerYear.selectedItem as? SearchOption)?.id

                if (selected != null && selected.id.isNotEmpty()) {
                    viewModel.loadFaculties(selected.id)
                } else {
                    viewModel.loadAllFaculties()
                }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }


        spinnerFaculty.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                val selected = spinnerFaculty.selectedItem as? SearchOption

                if (selected != null && selected.id.isNotEmpty()) {
                    // Zapamti program i godinu pre učitavanja novih programa
                    pendingProgramSelectionId = (spinnerProgram.selectedItem as? SearchOption)?.id
                    pendingYearSelectionId = (spinnerYear.selectedItem as? SearchOption)?.id

                    viewModel.loadPrograms(selected.id)
                } else {
                    // Ako faks nije izabran, obično čistimo programe (jer zavise od faksa)
                    // Osim ako želiš loadAllPrograms() ako takva funkcija postoji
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
                    pendingYearSelectionId = (spinnerYear.selectedItem as? SearchOption)?.id
                    viewModel.loadYears(selected.id)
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

        refreshActiveFilterTags()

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
//        toggle.setOnClickListener {
//            viewDimmer.visibility = View.VISIBLE
//            filterPanel.visibility = View.VISIBLE
//        }
        toggle.setOnClickListener {
            if (filterPanel.isVisible) closeFilter() else openFilter()
        }
        val closeAction = View.OnClickListener { closeFilter() }
        close.setOnClickListener(closeAction)
        viewDimmer.setOnClickListener(closeAction)
    }

    private fun openFilter() {
        if (filterPanel.isVisible) return

        filterPanel.visibility = View.VISIBLE
        viewDimmer.visibility = View.VISIBLE

        val animate = AlphaAnimation(0.0f, 1.0f)
        animate.duration = 300
        animate.fillAfter = true
        viewDimmer.startAnimation(animate)

        filterPanel.translationY = -filterPanel.height.toFloat()
        filterPanel.animate()
            .translationY(0f)
            .setDuration(300)
            .start()

        view?.findViewById<ImageView>(R.id.ivFilterArrow)?.animate()?.rotation(180f)?.setDuration(300)?.start()
    }

    private fun closeFilter() {
        if (!filterPanel.isVisible) return

        val animate = AlphaAnimation(1.0f, 0.0f)
        animate.duration = 300
        animate.fillAfter = false
        viewDimmer.startAnimation(animate)
        viewDimmer.visibility = View.GONE

        filterPanel.animate()
            .translationY(-filterPanel.height.toFloat())
            .setDuration(300)
            .withEndAction {
                filterPanel.visibility = View.GONE
            }
            .start()

        view?.findViewById<ImageView>(R.id.ivFilterArrow)?.animate()?.rotation(0f)?.setDuration(300)?.start()
    }

//    private fun closeFilter() {
//        filterPanel.visibility = View.GONE
//        viewDimmer.visibility = View.GONE
//    }

    private fun setupSearchTextWatcher(etSearch: EditText) {
        etSearch.setText(viewModel.currentSearchText)


        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                viewModel.currentSearchText = query
                applyLocalFilter(query)


                if (query.isEmpty()) {
                    etSearch.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_search, 0, 0, 0)
                } else {
                    etSearch.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_search, 0, R.drawable.ic_close, 0)
                }


                val iconColor = resources.getColor(R.color.black, null)
                etSearch.compoundDrawables.forEach { it?.setTint(iconColor) }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })


        etSearch.setOnTouchListener { v, event ->
            val DRAWABLE_RIGHT = 2

            if (event.action == android.view.MotionEvent.ACTION_UP) {

                val drawableRight = etSearch.compoundDrawables[DRAWABLE_RIGHT]

                if (drawableRight != null) {

                    if (event.rawX >= (etSearch.right - drawableRight.bounds.width() - etSearch.paddingRight)) {
                        etSearch.text?.clear()
                        v.performClick()
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }
    }

    private fun toggleClearButton(etSearch: EditText) {
        if (etSearch.text.isNullOrEmpty()) {

            etSearch.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_search, 0, 0, 0)
        } else {

            etSearch.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_search, 0, R.drawable.ic_close, 0)
        }
    }

    private fun refreshActiveFilterTags() {
        val chipGroup = view?.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgActiveFilters) ?: return
        chipGroup.removeAllViews()

        // 1. Grad
        if (spinnerCity.selectedItemPosition > 0) {
            addFilterChip(spinnerCity.selectedItem.toString()) {
                spinnerCity.setSelection(0)
                applyFilters(closePanel = false)
            }
        }

        // 2. Pol
        selectedGender?.let { gender ->
            val text = when(gender) {
                Gender.Male -> "Muški"
                Gender.Female -> "Ženski"
                Gender.Other -> "Drugo"
            }
            addFilterChip(text) {
                selectedGender = null
                val btnM = requireView().findViewById<Button>(R.id.btnMaleFull)
                val btnF = requireView().findViewById<Button>(R.id.btnFemaleFull)
                val btnO = requireView().findViewById<Button>(R.id.btnOtherFull)
                updateGenderButtons(btnM, btnF, btnO)
                applyFilters(closePanel = false)
            }
        }

        // 3. Aktivnost
        val selectedActivity = spinnerActivity.selectedItem as? SearchOption
        if (selectedActivity != null && selectedActivity.id.isNotEmpty()) {
            addFilterChip(selectedActivity.name) {
                spinnerActivity.setSelection(0)
                applyFilters(closePanel = false)
            }
        }

        // 4. Univerzitet
        val selectedUni = spinnerUni.selectedItem as? SearchOption
        if (selectedUni != null && selectedUni.id.isNotEmpty()) {
            addFilterChip("${selectedUni.name}") {
                spinnerUni.setSelection(0)
                applyFilters(closePanel = false)
            }
        }

        // 5. Fakultet
        val selectedFac = spinnerFaculty.selectedItem as? SearchOption
        if (selectedFac != null && selectedFac.id.isNotEmpty()) {
            addFilterChip("${selectedFac.name}") {
                spinnerFaculty.setSelection(0)
                applyFilters(closePanel = false)
            }
        }

        // 6. Program
        val selectedLevel = spinnerProgram.selectedItem as? SearchOption
        if (selectedLevel != null && selectedLevel.id.isNotEmpty()) {
            addFilterChip(selectedLevel.name) {
                spinnerProgram.setSelection(0)
                applyFilters(closePanel = false)
            }
        }

        // 7. Godina
        val selectedYear = spinnerYear.selectedItem as? SearchOption
        if (selectedYear != null && selectedYear.id.isNotEmpty()) {
            addFilterChip(selectedYear.name) {
                spinnerYear.setSelection(0)
                applyFilters(closePanel = false)
            }
        }

        val count = chipGroup.childCount
        val tvFilterCount = view?.findViewById<TextView>(R.id.tvFilterCount)
        if (count > 0) {
            tvFilterCount?.visibility = View.VISIBLE
            tvFilterCount?.text = count.toString()
        } else {
            tvFilterCount?.visibility = View.GONE
        }
    }

    private fun addFilterChip(text: String, onRemove: () -> Unit) {
        val chipGroup = view?.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgActiveFilters) ?: return

        val chip = com.google.android.material.chip.Chip(requireContext())
        chip.text = text
        chip.isCloseIconVisible = true


        chip.setChipBackgroundColorResource(R.color.purple_figma)
        chip.setTextColor(resources.getColor(R.color.white, null))
        chip.setCloseIconTintResource(R.color.white)

        val radius = 16f // pixels
        chip.shapeAppearanceModel = chip.shapeAppearanceModel
            .toBuilder()
            .setAllCornerSizes(radius)
            .build()

        chip.setOnCloseIconClickListener {
            onRemove()
        }

        chipGroup.addView(chip)
    }
}