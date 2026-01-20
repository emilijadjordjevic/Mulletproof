package com.example.start.home.meetings

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.joinRequests.PendingJoinRequestDto
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class PendingJoinRequestsActivity : AppCompatActivity() {

    private lateinit var meetingId: String
    private val items = mutableListOf<PendingJoinRequestDto>()
    private lateinit var adapter: PendingJoinRequestsAdapter

    private var actionInFlight = false

    private var lastToast: Toast? = null
    private fun toast(msg: String, long: Boolean = false) {
        lastToast?.cancel()
        lastToast = Toast.makeText(
            this,
            msg,
            if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        )
        lastToast?.show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending_join_requests)

        meetingId = intent.getStringExtra("MEETING_ID") ?: run {
            toast("Nedostaje MEETING_ID")
            finish()
            return
        }

        val rv = findViewById<RecyclerView>(R.id.rv)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = PendingJoinRequestsAdapter(
            items,
            onApprove = { item -> approve(item) },
            onDecline = { item -> decline(item) }
        )
        rv.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.getPendingJoinRequests(meetingId)

                if (resp.isSuccessful) {
                    val list = resp.body().orEmpty()
                    Log.d("PendingJoinRequests", "Load OK size=${list.size}")
                    adapter.setAll(list)


                } else {
                    val errText = safeErrorBody(resp.errorBody()?.string())
                    Log.e("PendingJoinRequests", "Load failed code=${resp.code()} err=$errText")

                    toast("Greška: ${resp.code()}${if (errText != null) "\n$errText" else ""}", long = true)
                    adapter.setAll(emptyList())
                }

            } catch (e: Exception) {
                Log.e("PendingJoinRequests", "Load exception", e)
                toast("Mrežna greška: ${prettyError(e)}", long = true)
                adapter.setAll(emptyList())
            }
        }
    }

    private fun approve(item: PendingJoinRequestDto) {
        if (actionInFlight) return
        actionInFlight = true

        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.approveJoinRequest(item.requestId)

                if (resp.isSuccessful) {
                    toast("Odobreno ✅")
                    load()
                } else {
                    val errText = safeErrorBody(resp.errorBody()?.string())
                    Log.e("PendingJoinRequests", "Approve failed code=${resp.code()} err=$errText")
                    toast("Ne može: ${resp.code()}${if (errText != null) "\n$errText" else ""}", long = true)
                }

            } catch (e: Exception) {
                Log.e("PendingJoinRequests", "Approve exception", e)
                toast("Mrežna greška: ${prettyError(e)}", long = true)
            } finally {
                actionInFlight = false
            }
        }
    }

    private fun decline(item: PendingJoinRequestDto) {
        if (actionInFlight) return
        actionInFlight = true

        lifecycleScope.launch {
            try {
                val resp = RetrofitInstance.api.declineJoinRequest(item.requestId)

                if (resp.isSuccessful) {
                    toast("Odbijeno ❌")
                    load()
                } else {
                    val errText = safeErrorBody(resp.errorBody()?.string())
                    Log.e("PendingJoinRequests", "Decline failed code=${resp.code()} err=$errText")
                    toast("Ne može: ${resp.code()}${if (errText != null) "\n$errText" else ""}", long = true)
                }

            } catch (e: Exception) {
                Log.e("PendingJoinRequests", "Decline exception", e)
                toast("Mrežna greška: ${prettyError(e)}", long = true)
            } finally {
                actionInFlight = false
            }
        }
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