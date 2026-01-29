package com.example.start.home.search

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.EventDetailActivity
import com.example.start.R
import com.example.start.home.homepage.EventAdapter
import com.example.start.home.homepage.HomeActivity
import com.example.start.home.homepage.HomeViewModel
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.EventDto
import com.example.start.shared.utils.LocaleManager
import java.text.SimpleDateFormat
import java.util.*

class EventSearchFragment : Fragment(R.layout.fragment_search_event) {
    private val detailLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            homeViewModel.fetchMyEvents()
            viewModel.fetchEvents()
//            Toast.makeText(context, "Lista osvežena", Toast.LENGTH_SHORT).show()
        }
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var eventAdapter: EventAdapter
    private lateinit var viewModel: SearchViewModel
    private lateinit var homeViewModel: HomeViewModel

    private lateinit var filterPanel: NestedScrollView
    private lateinit var viewDimmer: View

    // Filter UI
    private lateinit var spinnerCity: Spinner
    private lateinit var tvDateFrom: TextView
    private lateinit var tvDateTo: TextView
    private lateinit var btnResetFilters: TextView
    private lateinit var swipeRefresh: androidx.swiperefreshlayout.widget.SwipeRefreshLayout

    // Podaci za filtere
    private var selectedStartDate: Long? = null
    private var selectedEndDate: Long? = null
    private val calendar = Calendar.getInstance()

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LocaleManager.applySavedLocale(requireContext())
        super.onViewCreated(view, savedInstanceState)

        val cvFilterToggle = view.findViewById<CardView>(R.id.cvFilterToggle)
        filterPanel = view.findViewById(R.id.filterPanel)
        viewDimmer = view.findViewById(R.id.viewDimmer)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnApplyFull = view.findViewById<Button>(R.id.btnApplyFull)
        val btnCloseFilter = view.findViewById<ImageView>(R.id.btnCloseFilter)

        btnResetFilters = view.findViewById(R.id.btnResetFilters)

        spinnerCity = view.findViewById(R.id.spinnerCityFull)
        tvDateFrom = view.findViewById(R.id.tvDateFrom)
        tvDateTo = view.findViewById(R.id.tvDateTo)

        setupResetButton()

        recyclerView = view.findViewById(R.id.eventsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        eventAdapter = EventAdapter(mutableListOf()) { event ->
            val intent = Intent(requireContext(), EventDetailActivity::class.java)
            intent.putExtra("EVENT_ID", event.id)
            intent.putExtra("IS_JOINED", false)
            detailLauncher.launch(intent)
        }
        recyclerView.adapter = eventAdapter

        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]
        homeViewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]

        setupObservers()

        if (viewModel.searchEvents.value.isNullOrEmpty()) {
            viewModel.fetchEvents()
        }

        setupCitySpinner()

        setupDatePickers()

        setupFilterPanelUI(cvFilterToggle, btnCloseFilter)

//        setupSearchTextWatcher(etSearch)
        setupSearchField(etSearch)

        btnApplyFull.setOnClickListener {
            applyFilters(closePanel = true)
        }

        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        swipeRefresh.setColorSchemeResources(R.color.purple_figma)
        swipeRefresh.setOnRefreshListener {
            viewModel.fetchEvents()
            swipeRefresh.isRefreshing = false

        }

        // Back Handling
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (filterPanel.isVisible) {
                    closeFilter()
                } else {
                    isEnabled = false
                    // Prosledi back event dalje ili prikaži dialog za izlaz
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupSearchField(etSearch: EditText) {
        // Postavljamo ikonicu za brisanje (X) na desnu stranu
        etSearch.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_search, 0, R.drawable.ic_close, 0)

        etSearch.setOnTouchListener { v, event ->
            if (event.action == android.view.MotionEvent.ACTION_UP) {
                // Provera klika na desnu ikonicu (X)
                val drawableEnd = 2
                if (etSearch.compoundDrawables[drawableEnd] != null) {
                    if (event.rawX >= (etSearch.right - etSearch.compoundDrawables[drawableEnd].bounds.width() - etSearch.paddingEnd)) {
                        etSearch.setText("")
                        applyFilters(false)
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }

        setupSearchTextWatcher(etSearch)
    }

//    private fun setupObservers() {
//        viewModel.searchEvents.observe(viewLifecycleOwner) { events ->
//            eventAdapter.updateEvents(events)
//
//            updateCitySpinner(events)
//        }
//
//        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
//            if (errorMsg != null) {
//                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

    private fun setupObservers() {
        viewModel.searchEvents.observe(viewLifecycleOwner) { events ->
            // SAMO OVE DVE LINIJE:
            eventAdapter.updateEvents(events)
//            updateCitySpinner(events) // Opciono, ako želiš da se gradovi menjaju spram rezultata
        }

        viewModel.availableCities.observe(viewLifecycleOwner) { cities ->
            val cityAdapter = object : ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, cities) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val v = super.getView(position, convertView, parent) as TextView
                    v.setTextColor(resources.getColor(R.color.purple_figma, null))
                    return v
                }
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = LayoutInflater.from(context).inflate(R.layout.spinner_dropdown_item, parent, false) as TextView
                    view.text = cities[position]
                    return view
                }
            }
            spinnerCity.adapter = cityAdapter

            // Vrati selekciju na onu koja je sačuvana u ViewModelu
            spinnerCity.setSelection(viewModel.selectedCityPosition)
        }
    }

    private fun updateCitySpinner(events: List<com.example.start.shared.data_classes.dtos.EventDto>) {
        // 1. Sačuvaj šta je trenutno selektovano u ViewModelu pre osvežavanja adaptera
        val selectedCity = viewModel.getCurrentCity() ?: "Izaberi grad"

        val uniqueCities = mutableSetOf<String>()
        uniqueCities.add("Izaberi grad")

        // Bitno: Gradovi za spinner se uvek vuku iz Master liste svih događaja,
        // a ne iz trenutno filtriranih, da gradovi ne bi nestajali iz dropdown-a!
        // (Možeš koristiti neku listu gradova koju imaš od ranije ili fiksnu)

        // Popunjavanje liste gradova... (tvoj postojeći kod)
        val gradoviList = uniqueCities.toList()

        val cityAdapter = object : ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, gradoviList) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(resources.getColor(R.color.purple_figma, null))
                return v
            }
            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = LayoutInflater.from(context).inflate(R.layout.spinner_dropdown_item, parent, false) as TextView
                view.text = gradoviList[position]
                return view
            }
        }

        spinnerCity.adapter = cityAdapter

        // 2. KLJUČNO: Vrati selekciju na ono što je bilo u ViewModelu
        val position = gradoviList.indexOf(selectedCity)
        if (position >= 0) {
            spinnerCity.setSelection(position, false) // false sprečava okidanje listenera
        }
    }

    private fun setupCitySpinner() {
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
    }

//    private fun setupDatePickers() {
//        tvDateFrom.setOnClickListener {
//            showDatePicker { date, timestamp ->
//                selectedStartDate = timestamp
//                tvDateFrom.text = date
//                tvDateFrom.setTextColor(resources.getColor(R.color.purple_figma, null))
//            }
//        }
//
//        tvDateTo.setOnClickListener {
//            showDatePicker { date, timestamp ->
//                selectedEndDate = timestamp
//                tvDateTo.text = date
//                tvDateTo.setTextColor(resources.getColor(R.color.purple_figma, null))
//            }
//        }
//    }



//    private fun showDatePicker(onDateSelected: (String, Long) -> Unit) {
//        val datePickerDialog = DatePickerDialog(
//            requireContext(),
//            { _, year, month, dayOfMonth ->
//                val selectedCalendar = Calendar.getInstance()
//                selectedCalendar.set(year, month, dayOfMonth)
//                val format = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
//                onDateSelected(format.format(selectedCalendar.time), selectedCalendar.timeInMillis)
//            },
//            calendar.get(Calendar.YEAR),
//            calendar.get(Calendar.MONTH),
//            calendar.get(Calendar.DAY_OF_MONTH)
//        )
//        datePickerDialog.show()
//    }

    private fun setupDatePickers() {
        tvDateFrom.setOnClickListener {
            // Postavljamo minDate na danas
            showDatePicker(minDate = System.currentTimeMillis()) { date, timestamp ->
                selectedStartDate = timestamp
                tvDateFrom.text = date
                tvDateFrom.setTextColor(resources.getColor(R.color.purple_figma, null))

                // Resetuj "Datum do" ako je postao nevalidan u odnosu na novi "Datum od"
                selectedEndDate?.let { end ->
                    if (end <= timestamp) {
                        selectedEndDate = null
                        tvDateTo.text = "Izaberi datum"
                        tvDateTo.setTextColor(resources.getColor(R.color.black, null))
                    }
                }
            }
        }

        tvDateTo.setOnClickListener {
            // Ako je izabran start date, minDate je taj dan + 24h, inače je danas
            val minForEnd = if (selectedStartDate != null) {
                selectedStartDate!! + (24 * 60 * 60 * 1000) // +1 dan u milisekundama
            } else {
                System.currentTimeMillis()
            }

            showDatePicker(minDate = minForEnd) { date, timestamp ->
                selectedEndDate = timestamp
                tvDateTo.text = date
                tvDateTo.setTextColor(resources.getColor(R.color.purple_figma, null))
            }
        }
    }

    private fun showDatePicker(minDate: Long? = null, onDateSelected: (String, Long) -> Unit) {
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(year, month, dayOfMonth, 0, 0, 0)
                val format = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                onDateSelected(format.format(selectedCalendar.time), selectedCalendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Onemogući kliktanje prošlih datuma u kalendaru
        minDate?.let {
            datePickerDialog.datePicker.minDate = it
        }

        datePickerDialog.show()
    }

//    private fun setupResetButton() {
//        btnResetFilters.setOnClickListener {
//            spinnerCity.setSelection(0)
//
//            selectedStartDate = null
//            selectedEndDate = null
//            tvDateFrom.text = "Izaberi datum"
//            tvDateFrom.setTextColor(resources.getColor(R.color.black, null)) // Ili siva boja
//            tvDateTo.text = "Izaberi datum"
//            tvDateTo.setTextColor(resources.getColor(R.color.black, null))
//
//            // applyFilters(false)
//        }
//    }

//    private fun applyFilters(closePanel: Boolean) {
//        val selectedCity = if (spinnerCity.selectedItemPosition == 0) null else spinnerCity.selectedItem.toString()
//
//        // Logika za poziv ViewModel-a
//        // Pretpostavka: Imaš metodu u ViewModelu koja prihvata ove parametre
//        // viewModel.performEventSearch(selectedCity, selectedStartDate, selectedEndDate)
//
//        // Za sada, ako nemaš tu metodu, samo ponovo učitaj sve
//        // Ali ovde bi trebalo da ide filtriranje
//        Toast.makeText(context, "Primena filtera: $selectedCity, $selectedStartDate - $selectedEndDate", Toast.LENGTH_SHORT).show()
//
//        if (closePanel) closeFilter()
//    }

//    private fun applyFilters(closePanel: Boolean) {
//        val query = view?.findViewById<EditText>(R.id.etSearch)?.text.toString()
//        val selectedCity = if (spinnerCity.selectedItemPosition == 0) null else spinnerCity.selectedItem.toString()
//
//        // Pozivamo lokalno filtriranje
//        viewModel.performLocalEventSearch(
//            query = query,
//            city = selectedCity,
//            startDate = selectedStartDate,
//            endDate = selectedEndDate
//        )
//
//        if (closePanel) closeFilter()
//    }

    private fun applyFilters(closePanel: Boolean) {
        val selectedCity = if (spinnerCity.selectedItemPosition == 0) null else spinnerCity.selectedItem.toString()

        // SAČUVAJ POZICIJU U VIEWMODELU
        viewModel.selectedCityPosition = spinnerCity.selectedItemPosition

        viewModel.performLocalEventSearch(
            query = view?.findViewById<EditText>(R.id.etSearch)?.text.toString(),
            city = selectedCity,
            startDate = selectedStartDate,
            endDate = selectedEndDate
        )

        updateActiveFiltersUI()
        if (closePanel) closeFilter()
    }

    private fun setupResetButton() {
        btnResetFilters.setOnClickListener {
            // Resetuj UI elemente
            spinnerCity.setSelection(0)
            selectedStartDate = null
            selectedEndDate = null
            tvDateFrom.text = "Izaberi datum"
            tvDateFrom.setTextColor(android.graphics.Color.BLACK)
            tvDateTo.text = "Izaberi datum"
            tvDateTo.setTextColor(android.graphics.Color.BLACK)

            // Resetuj search polje
            view?.findViewById<EditText>(R.id.etSearch)?.setText("")

            // Primeni "prazne" filtere (prikazaće sve događaje)
            applyFilters(false)
        }
    }

    // --- COPY/PASTE LOGIKE ZA ANIMACIJU PANELA (Isto kao UserSearch) ---

    private fun setupFilterPanelUI(toggleBtn: CardView, closeBtn: ImageView) {
        toggleBtn.setOnClickListener {
            if (filterPanel.isVisible) closeFilter() else openFilter()
        }

        closeBtn.setOnClickListener { closeFilter() }
        viewDimmer.setOnClickListener { closeFilter() }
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
            .translationY(-filterPanel.height.toFloat()) // Skroluje na gore
            .setDuration(300)
            .withEndAction {
                filterPanel.visibility = View.GONE
            }
            .start()

        view?.findViewById<ImageView>(R.id.ivFilterArrow)?.animate()?.rotation(0f)?.setDuration(300)?.start()
    }

    private fun setupSearchTextWatcher(editText: EditText) {
        editText.addTextChangedListener(object : TextWatcher {
        override fun afterTextChanged(s: Editable?) {
            // Filtriraj bez zatvaranja panela
            applyFilters(closePanel = false)
        }
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun updateActiveFiltersUI() {
        val cgActiveFilters = view?.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgActiveFilters)
        val tvFilterCount = view?.findViewById<TextView>(R.id.tvFilterCount)
        cgActiveFilters?.removeAllViews()

        var count = 0

        // Grad Chip
        if (spinnerCity.selectedItemPosition > 0) {
            addFilterChip(spinnerCity.selectedItem.toString(), "city")
            count++
        }

        // Datum Od Chip
        if (selectedStartDate != null) {
            addFilterChip("Od: ${tvDateFrom.text}", "dateFrom")
            count++
        }

        // Datum Do Chip
        if (selectedEndDate != null) {
            addFilterChip("Do: ${tvDateTo.text}", "dateTo")
            count++
        }

        // Ažuriraj brojač
        if (count > 0) {
            tvFilterCount?.text = count.toString()
            tvFilterCount?.visibility = View.VISIBLE
        } else {
            tvFilterCount?.visibility = View.GONE
        }
    }

    private fun addFilterChip(text: String, tag: String) {
        val chipGroup = view?.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgActiveFilters)
        val chip = com.google.android.material.chip.Chip(requireContext()).apply {
            this.text = text
            this.isCloseIconVisible = true
            this.chipBackgroundColor = android.content.res.ColorStateList.valueOf(resources.getColor(R.color.purple_figma, null))
            this.setTextColor(android.graphics.Color.WHITE)
            this.closeIconTint = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)

            setOnCloseIconClickListener {
                when (tag) {
                    "city" -> spinnerCity.setSelection(0)
                    "dateFrom" -> {
                        selectedStartDate = null
                        tvDateFrom.text = "Izaberi datum"
                        tvDateFrom.setTextColor(android.graphics.Color.BLACK)
                    }
                    "dateTo" -> {
                        selectedEndDate = null
                        tvDateTo.text = "Izaberi datum"
                        tvDateTo.setTextColor(android.graphics.Color.BLACK)
                    }
                }
                applyFilters(false) // Ažuriraj odmah
                updateActiveFiltersUI()
            }
        }
        chipGroup?.addView(chip)
    }
}