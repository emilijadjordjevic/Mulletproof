package com.example.start.home.homepage

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.start.R
import com.example.start.shared.data_classes.dtos.EventDto
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Locale

class EventAdapter(
    private var events: List<EventDto>,
    private val onEventClick: (EventDto) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    inner class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.eventImage)
        val title: TextView = itemView.findViewById(R.id.tvEventTitle)
//        val date: TextView = itemView.findViewById(R.id.tvEventDate)
//        val location: TextView = itemView.findViewById(R.id.tvEventLocation)
        val button: MaterialButton = itemView.findViewById(R.id.btnShowEvent)

        fun bind(event: EventDto) {
            title.text = event.title
//            date.text = formatDate(event.startTime)
//            location.text = event.location

            // Učitavanje slike
            val imageUrl = event.imageUrl?.let {
                "http://192.168.1.50:5050$it"
//                "http://softeng.pmf.kg.ac.rs:10000$it"
            }

            Glide.with(itemView.context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_event) // stavi neku default sliku
                .error(R.drawable.ic_event)
                .centerCrop()
                .into(image)

            button.setOnClickListener { onEventClick(event) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_event_card, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(events[position])
    }

    override fun getItemCount() = events.size

    fun updateEvents(newEvents: List<EventDto>) {
        events = newEvents
        notifyDataSetChanged()
    }

    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())

            val localeLatin = Locale.forLanguageTag("sr-Latn-RS") // todo u zavisnosti od jezika?

            val outputFormat = SimpleDateFormat("dd. MMM yyyy. • HH:mm", localeLatin)

            val date = inputFormat.parse(dateString)
            if (date != null) {
                outputFormat.format(date)
            } else {
                dateString
            }
        } catch (e: Exception) {
            dateString
        }
    }
}