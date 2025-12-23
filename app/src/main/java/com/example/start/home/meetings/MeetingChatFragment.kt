package com.example.start.home.meetings

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R

class MeetingChatFragment : Fragment(R.layout.fragment_meeting_chat) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.chatRecycler)
        val btnSend = view.findViewById<ImageButton>(R.id.btnSend)
        val etMessage = view.findViewById<EditText>(R.id.etMessage)

        // Setup Recyclera
        recycler.layoutManager = LinearLayoutManager(requireContext())
        // recycler.adapter = ChatAdapter(getDummyMessages())

        btnSend.setOnClickListener {
            val text = etMessage.text.toString()
            if (text.isNotEmpty()) {
                Toast.makeText(requireContext(), "Poruka poslata: $text", Toast.LENGTH_SHORT).show()
                etMessage.text.clear()
            }
        }
    }
}