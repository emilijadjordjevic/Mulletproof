package com.example.start.home.search

import android.annotation.SuppressLint
import android.app.DatePickerDialog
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
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.homepage.EventAdapter
import com.example.start.home.homepage.HomeActivity
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.api.RetrofitInstance
import java.text.SimpleDateFormat
import java.util.*

class EventSearchFragment : Fragment(R.layout.fragment_search_event) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var eventAdapter: EventAdapter
    private lateinit var viewModel: SearchViewModel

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
        super.onViewCreated(view, savedInstanceState)

        // 1. Inicijalizacija View-ova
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

        // 2. RecyclerView Setup
        recyclerView = view.findViewById(R.id.eventsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        eventAdapter = EventAdapter(mutableListOf()) { event ->
            // Otvaranje detalja događaja (prilagodi po potrebi)
//            (activity as? HomeActivity)?.openEventDetails(event) // todo
        }
        recyclerView.adapter = eventAdapter

        // 3. ViewModel Setup (Deljeni sa SearchFragment-om)
        val repo = UserRepository(RetrofitInstance.api)
        viewModel = ViewModelProvider(requireActivity(), SearchViewModelFactory(repo))[SearchViewModel::class.java]

        setupObservers()

        // Prvo učitavanje
        if (viewModel.searchEvents.value.isNullOrEmpty()) {
            viewModel.fetchEvents()
        }

        // 4. Setup City Spinner (Isto kao kod User-a)
        setupCitySpinner()

        // 5. Setup Date Pickers
        setupDatePickers()

        // 6. Filter Panel UI Logika
        setupFilterPanelUI(cvFilterToggle, btnCloseFilter)

        // 7. Search Text Watcher
        setupSearchTextWatcher(etSearch)

        // 8. Listeners
        btnApplyFull.setOnClickListener {
            applyFilters(closePanel = true)
        }

        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        swipeRefresh.setColorSchemeResources(R.color.purple_figma)
        swipeRefresh.setOnRefreshListener {
            viewModel.fetchEvents() // Osveži sve
            // Reset filtere vizuelno ako želiš, ili zadrži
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

    private fun setupObservers() {
        viewModel.searchEvents.observe(viewLifecycleOwner) { events ->
            eventAdapter.updateEvents(events)
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            }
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

    private fun setupDatePickers() {
        tvDateFrom.setOnClickListener {
            showDatePicker { date, timestamp ->
                selectedStartDate = timestamp
                tvDateFrom.text = date
                tvDateFrom.setTextColor(resources.getColor(R.color.purple_figma, null))
            }
        }

        tvDateTo.setOnClickListener {
            showDatePicker { date, timestamp ->
                selectedEndDate = timestamp
                tvDateTo.text = date
                tvDateTo.setTextColor(resources.getColor(R.color.purple_figma, null))
            }
        }
    }

    private fun showDatePicker(onDateSelected: (String, Long) -> Unit) {
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(year, month, dayOfMonth)
                val format = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                onDateSelected(format.format(selectedCalendar.time), selectedCalendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun setupResetButton() {
        btnResetFilters.setOnClickListener {
            spinnerCity.setSelection(0)

            selectedStartDate = null
            selectedEndDate = null
            tvDateFrom.text = "Izaberi datum"
            tvDateFrom.setTextColor(resources.getColor(R.color.black, null)) // Ili siva boja
            tvDateTo.text = "Izaberi datum"
            tvDateTo.setTextColor(resources.getColor(R.color.black, null))

            // Opcionalno: odmah primeni reset
            // applyFilters(false)
        }
    }

    private fun applyFilters(closePanel: Boolean) {
        val selectedCity = if (spinnerCity.selectedItemPosition == 0) null else spinnerCity.selectedItem.toString()

        // Logika za poziv ViewModel-a
        // Pretpostavka: Imaš metodu u ViewModelu koja prihvata ove parametre
        // viewModel.performEventSearch(selectedCity, selectedStartDate, selectedEndDate)

        // Za sada, ako nemaš tu metodu, samo ponovo učitaj sve
        // Ali ovde bi trebalo da ide filtriranje
        Toast.makeText(context, "Primena filtera: $selectedCity, $selectedStartDate - $selectedEndDate", Toast.LENGTH_SHORT).show()

        if (closePanel) closeFilter()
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

        // Rotacija strelice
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
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Implementiraj local search ili API search on typing
                // eventAdapter.filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}