package com.example.start.home.meetings

import MeetingDetailsViewModel
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.start.R
import com.example.start.shared.Resource
import com.example.start.shared.data_classes.dtos.meetings.MeetingParticipantDto
import com.example.start.shared.data_classes.dtos.meetings.MeetingParticipantDto1
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

class MeetingInfoFragment : Fragment(R.layout.fragment_meeting_info) {

    private val vm: MeetingDetailsViewModel by activityViewModels()

    private val meetingId: String? by lazy {
        arguments?.getString(ARG_MEETING_ID)
    }

    companion object {
        private const val ARG_MEETING_ID = "MEETING_ID"
        fun newInstance(meetingId: String) = MeetingInfoFragment().apply {
            arguments = Bundle().apply { putString(ARG_MEETING_ID, meetingId) }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = meetingId ?: return

        val rvParticipants: RecyclerView = view.findViewById(R.id.rvParticipants)
        rvParticipants.layoutManager = LinearLayoutManager(requireContext())

        // Binding osnovnih polja sastanka
        val tvTitle: TextView = view.findViewById(R.id.tvInfoTitle)
        val tvDateTime: TextView = view.findViewById(R.id.tvInfoDateTime)
        val tvLocation: TextView = view.findViewById(R.id.tvInfoLocation)
        val tvOrganizer: TextView = view.findViewById(R.id.tvInfoOrganizer)
        val tvDescription: TextView = view.findViewById(R.id.tvInfoDescription)
        val tvOnlineStatus: TextView = view.findViewById(R.id.tvInfoOnlineStatus)
        val tvOnlineUrl: TextView = view.findViewById(R.id.tvInfoOnlineUrl)
        val tvMaxParticipants: TextView = view.findViewById(R.id.tvInfoMaxParticipants)
        val linearOnlineInfo: LinearLayout = view.findViewById(R.id.linearOnlineInfo)
        val linearOnlineUrl: LinearLayout = view.findViewById(R.id.linearOnlineUrl)
        val linearMaxParticipants: LinearLayout = view.findViewById(R.id.linearMaxParticipants)

        // Observer za sastanak
        vm.meeting.observe(viewLifecycleOwner) { m ->
            if (m == null) return@observe

            tvTitle.text = m.title
            tvLocation.text = m.location
            tvDescription.text = m.description ?: ""
            tvOrganizer.text = m.organizerName
            m?.let {
                tvTitle.text = it.title
                tvLocation.text = it.location
                tvDescription.text = it.description ?: ""
                tvOrganizer.text = it.organizerName

                try {
                    val odt = OffsetDateTime.parse(m.startsAt)
                    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy • HH:mm")
                    tvDateTime.text = odt.toLocalDateTime().format(formatter)
                } catch (e: Exception) {
                    tvDateTime.text = m.startsAt
                    try {
                        val odt = OffsetDateTime.parse(it.startsAt)
                        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy • HH:mm")
                        tvDateTime.text = odt.toLocalDateTime().format(formatter)
                    } catch (e: Exception) {
                        tvDateTime.text = it.startsAt
                    }
                }
            }

            // Observer za učesnike - prosleđujemo meetingId adapteru
            vm.participants.observe(viewLifecycleOwner) { list ->
                if (list != null) {
                    rvParticipants.adapter = ParticipantsAdapter(list, id)
                }

                // Online status
                if (m.isOnline) {
                    linearOnlineInfo.visibility = View.VISIBLE
                    tvOnlineStatus.text = "Online"

                    if (!m.onlineMeetingUrl.isNullOrBlank()) {
                        linearOnlineUrl.visibility = View.VISIBLE
                        tvOnlineUrl.text = m.onlineMeetingUrl
                        tvOnlineUrl.setOnClickListener {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(m.onlineMeetingUrl))
                            try {
                                startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(
                                    requireContext(),
                                    "Ne mogu otvoriti link",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } else {
                        linearOnlineUrl.visibility = View.GONE
                    }
                } else {
                    linearOnlineInfo.visibility = View.VISIBLE
                    tvOnlineStatus.text = "Uživo"
                    linearOnlineUrl.visibility = View.GONE
                }
                // Max participants
                if (m.maxParticipants != null) {
                    linearMaxParticipants.visibility = View.VISIBLE
                    tvMaxParticipants.text =
                        "${m.currentParticipantsCount} / ${m.maxParticipants} učesnika"
                } else {
                    linearMaxParticipants.visibility = View.VISIBLE
                    tvMaxParticipants.text = "${m.currentParticipantsCount} učesnika"
                }
            }

            // Observer za rezultat ocenjivanja (Toast potvrda)
            vm.rateResult.observe(viewLifecycleOwner) { res ->
                when (res) {
                    is Resource.Success -> {
                        Toast.makeText(requireContext(), res.data, Toast.LENGTH_SHORT).show()
                    }

                    is Resource.Error -> {
                        Toast.makeText(requireContext(), res.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }

            vm.fetchMeetingDetails(id)
            vm.fetchMeetingParticipants(id)
        }
    }
    private inner class ParticipantsAdapter(
        private val items: List<MeetingParticipantDto1>,
        private val mId: String
    ) : RecyclerView.Adapter<ParticipantsAdapter.VH>() {

        inner class VH(v: View) : RecyclerView.ViewHolder(v)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
            VH(LayoutInflater.from(parent.context).inflate(R.layout.item_participant, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]

            // Pronalaženje svih View-ova unutar reda
            val tvName = holder.itemView.findViewById<TextView>(R.id.tvParticipantName)
            val ivPhoto = holder.itemView.findViewById<com.google.android.material.imageview.ShapeableImageView>(R.id.ivParticipantPhoto)
            val rb = holder.itemView.findViewById<RatingBar>(R.id.participantRatingBar)

            // 1. SETOVANJE PODATAKA O KORISNIKU (Ovo ti je falilo)
            tvName.text = item.fullName

            val fullUrl = if (!item.profileImageUrl.isNullOrBlank()) "http://192.168.1.50${item.profileImageUrl}" else null
            ivPhoto.load(fullUrl) {
                error(R.drawable.user_icon)
                placeholder(R.drawable.user_icon)
            }

            // 2. LOGIKA ZA ZVEZDICE (RatingBar)
            rb.onRatingBarChangeListener = null // Resetuj listener pre promene vrednosti

            val rating = item.ratingByCurrentUser ?: 0
            rb.rating = rating.toFloat()

            if (rating > 0) {
                rb.setIsIndicator(true)
                holder.itemView.alpha = 0.6f // Blago zatamnjen red jer je gotov
            } else {
                rb.setIsIndicator(false)
                holder.itemView.alpha = 1.0f

                rb.setOnRatingBarChangeListener { _, r, fromUser ->
                    if (fromUser && r > 0) {
                        // Slanje ocene na backend
                        vm.rateUser(mId, item.id, r.toInt())

                        // Odmah zaključi lokalno da ne može opet da klikne dok se ne osveži
                        rb.setIsIndicator(true)
                    }
                }
            }
        }

        override fun getItemCount() = items.size
    }
}