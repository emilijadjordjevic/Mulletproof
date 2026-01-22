package com.example.start.home.homepage

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.start.R

class HomeEventsFragment : Fragment(R.layout.fragment_home_events) {

    private lateinit var eventAdapter: EventAdapter
    private lateinit var viewModel: HomeViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]

        val swipeRefresh = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefreshEvents)
        swipeRefresh.setColorSchemeResources(R.color.purple_figma)


        swipeRefresh.setOnRefreshListener {
            viewModel.fetchEvents()
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.eventsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())


        eventAdapter = EventAdapter(emptyList()) { event ->
            // TODO: Prikaz dogadjaja

            Toast.makeText(context, "Kliknuto na: ${event.title}", Toast.LENGTH_SHORT).show()
        }
        recyclerView.adapter = eventAdapter


        viewModel.events.observe(viewLifecycleOwner) { events ->
            eventAdapter.updateEvents(events)
            swipeRefresh.isRefreshing = false
        }

    }
}