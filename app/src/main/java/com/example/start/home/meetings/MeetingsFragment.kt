package com.example.start.home.meetings

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.meetings.MeetingListItemDto
import com.example.start.shared.data_classes.dtos.meetings.PublicMeetingListItemDto
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class MeetingsFragment : Fragment(R.layout.fragment_meetings) {

    private val myMeetingsList = mutableListOf<MeetingListItemDto>()
    private val publicMeetingsList = mutableListOf<PublicMeetingListItemDto>()

    private lateinit var recycler: RecyclerView
    private lateinit var addMeetingFab: FloatingActionButton

    private lateinit var myAdapter: MeetingsAdapter
    private lateinit var publicAdapter: PublicMeetingsAdapter

    private enum class Tab { MY, PUBLIC }
    private var currentTab: Tab = Tab.MY

    private lateinit var detailsLauncher: androidx.activity.result.ActivityResultLauncher<Intent>

    private var lastToast: Toast? = null
    private fun toast(msg: String, long: Boolean = false) {
        lastToast?.cancel()
        lastToast = Toast.makeText(
            requireContext(),
            msg,
            if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        )
        lastToast?.show()
    }
    private var joinInFlight = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        detailsLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    if (currentTab == Tab.MY) loadMyMeetings() else loadPublicMeetings()
                }
            }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recycler = view.findViewById(R.id.meetingsRecycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        addMeetingFab = view.findViewById(R.id.addMeetingFab)

        val headerLayout = view.findViewById<View>(R.id.headerLayout)
        val meetingHistory = headerLayout.findViewById<FrameLayout>(R.id.meetingHistory)
        meetingHistory.setOnClickListener {
            startActivity(Intent(requireContext(), MeetingHistoryActivity::class.java))
        }

        addMeetingFab.setOnClickListener {
            startActivity(Intent(requireContext(), KreirajActivity::class.java))
        }

        myAdapter = MeetingsAdapter(myMeetingsList) { meeting ->
            val intent = Intent(requireContext(), MeetingDetailsActivity::class.java).apply {
                putExtra("MEETING_ID", meeting.id)
            }
            detailsLauncher.launch(intent)
        }

        publicAdapter = PublicMeetingsAdapter(
            publicMeetingsList,
            onJoinClick = { m -> requestJoin(m) },
            onOpenDetails = { m ->
                val intent = Intent(requireContext(), MeetingDetailsActivity::class.java).apply {
                    putExtra("MEETING_ID", m.id)
                }
                detailsLauncher.launch(intent)
            }
        )

        val tabMy = view.findViewById<TextView>(R.id.tabMy)
        val tabPublic = view.findViewById<TextView>(R.id.tabPublic)

        tabMy.setOnClickListener { switchTab(Tab.MY) }
        tabPublic.setOnClickListener { switchTab(Tab.PUBLIC) }

        switchTab(Tab.MY)

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    android.app.AlertDialog.Builder(requireContext())
                        .setTitle("Napuštanje aplikacije")
                        .setMessage("Da li ste sigurni da želite da izađete?")
                        .setPositiveButton("Da") { _, _ -> requireActivity().finish() }
                        .setNegativeButton("Ne", null)
                        .show()
                }
            }
        )
    }

    override fun onResume() {
        super.onResume()
        if (currentTab == Tab.MY) loadMyMeetings() else loadPublicMeetings()
    }

    private fun switchTab(tab: Tab) {
        currentTab = tab

        val tabMy = view?.findViewById<TextView>(R.id.tabMy)
        val tabPublic = view?.findViewById<TextView>(R.id.tabPublic)

        if (tab == Tab.MY) {
            tabMy?.setBackgroundResource(R.drawable.bg_tab_selected)
            tabMy?.setTextColor(resources.getColor(android.R.color.white, null))
            tabPublic?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            tabPublic?.setTextColor(resources.getColor(R.color.purple_figma, null))

            recycler.adapter = myAdapter
            addMeetingFab.visibility = View.VISIBLE
            loadMyMeetings()
        } else {
            tabPublic?.setBackgroundResource(R.drawable.bg_tab_selected)
            tabPublic?.setTextColor(resources.getColor(android.R.color.white, null))
            tabMy?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            tabMy?.setTextColor(resources.getColor(R.color.purple_figma, null))

            recycler.adapter = publicAdapter
            addMeetingFab.visibility = View.GONE
            loadPublicMeetings()
        }
    }

    private fun loadMyMeetings() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getMyMeetings()
                if (response.isSuccessful) {
                    val list = response.body().orEmpty()
                    myMeetingsList.clear()
                    myMeetingsList.addAll(list)
                    myAdapter.notifyDataSetChanged()
                    toggleEmptyState(list.isEmpty())
                } else {
                    val err = safeErrorBody(response.errorBody()?.string())
                    Log.e("MeetingsFragment", "getMyMeetings failed code=${response.code()} err=$err")
                    toast("Greška: ${response.code()}${if (err != null) "\n$err" else ""}", long = true)
                    toggleEmptyState(true)
                }
            } catch (e: Exception) {
                Log.e("MeetingsFragment", "My meetings exception", e)
                toast("Mrežna greška: ${prettyError(e)}", long = true)
                toggleEmptyState(true)
            }
        }
    }

    private fun loadPublicMeetings() {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getPublicMeetings()
                if (response.isSuccessful) {
                    val list = response.body().orEmpty()
                    publicAdapter.setAll(list)
                    toggleEmptyState(list.isEmpty())
                } else {
                    val err = safeErrorBody(response.errorBody()?.string())
                    Log.e("MeetingsFragment", "getPublicMeetings failed code=${response.code()} err=$err")
                    toast("Greška: ${response.code()}${if (err != null) "\n$err" else ""}", long = true)
                    publicAdapter.setAll(emptyList())
                    toggleEmptyState(true)
                }
            } catch (e: Exception) {
                Log.e("MeetingsFragment", "Public meetings exception", e)
                toast("Mrežna greška: ${prettyError(e)}", long = true)
                publicAdapter.setAll(emptyList())
                toggleEmptyState(true)
            }
        }
    }

    private fun requestJoin(m: PublicMeetingListItemDto) {
        if (joinInFlight) return
        joinInFlight = true

        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.requestJoin(m.id, "")

                if (resp.isSuccessful) {
                    toast("Zahtev poslat ✅")
                    loadPublicMeetings()
                } else {
                    val err = safeErrorBody(resp.errorBody()?.string())
                    Log.e("MeetingsFragment", "requestJoin failed code=${resp.code()} err=$err")
                    toast("Ne može (${resp.code()})${if (err != null) "\n$err" else ""}", long = true)
                }

            } catch (e: Exception) {
                Log.e("MeetingsFragment", "requestJoin exception", e)
                toast("Greška: ${prettyError(e)}", long = true)
            } finally {
                joinInFlight = false
            }
        }
    }

    private fun toggleEmptyState(isEmpty: Boolean) {
        val emptyState = view?.findViewById<View>(R.id.emptyStateLayout)
        recycler.visibility = if (isEmpty) View.GONE else View.VISIBLE
        emptyState?.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    private fun safeErrorBody(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return raw.trim().take(500)
    }

    private fun prettyError(e: Exception): String {
        return when (e) {
            is UnknownHostException ->
                "Ne mogu da nađem server (URL / DNS): ${e.message}"
            is ConnectException ->
                "Ne mogu da se povežem na server (port): ${e.message}"
            is SocketTimeoutException ->
                "Server ne odgovara (timeout): ${e.message}"
            is SSLHandshakeException ->
                "SSL problem (https/sertifikat): ${e.message}"
            is HttpException ->
                "HTTP ${e.code()}: ${e.message()}"
            else ->
                "${e::class.java.simpleName}: ${e.message}"
        }
    }
}