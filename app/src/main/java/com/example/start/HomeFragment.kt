package com.example.start

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var recyclerView: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        Log.d("userid", SessionManager(requireContext().getUserId().orEmpty())

        recyclerView = view.findViewById(R.id.usersRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val users = listOf(
            User("Aleksandra Petrović", "3. godina", "PMF", "Kragujevac"),
            User("Marko Jovanović", "2. godina", "ETF", "Beograd"),
            User("Aleksandra Petrović", "3. godina", "PMF", "Kragujevac"),
            User("Marko Jovanović", "2. godina", "ETF", "Beograd"),
            User("Aleksandra Petrović", "3. godina", "PMF", "Kragujevac"),
            User("Marko Jovanović", "2. godina", "ETF", "Beograd"),
            User("Aleksandra Petrović", "3. godina", "PMF", "Kragujevac"),
            User("Marko Jovanović", "2. godina", "ETF", "Beograd")
        )

        recyclerView.adapter = UserAdapter(users)
    }
}
