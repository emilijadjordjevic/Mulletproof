package com.example.start.home.homepage

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.start.EventDetailActivity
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
            viewModel.fetchMyEvents()
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.eventsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())


        eventAdapter = EventAdapter(emptyList()) { event ->
            val intent = Intent(requireContext(), EventDetailActivity::class.java)
            intent.putExtra("EVENT_ID", event.id)
            startActivity(intent)
        }
        recyclerView.adapter = eventAdapter


        viewModel.events.observe(viewLifecycleOwner) { events ->
            eventAdapter.updateEvents(events)
            swipeRefresh.isRefreshing = false
        }

    }
}