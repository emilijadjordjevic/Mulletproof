package com.example.start.home.meetings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.shared.data_classes.dtos.Meeting
import com.example.start.R
import com.example.start.shared.data_classes.dtos.meetings.MeetingListItemDto

class MeetingsAdapter(
    private val items: List<MeetingListItemDto>,
    private val onItemClick: (MeetingListItemDto) -> Unit
) : RecyclerView.Adapter<MeetingsAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.title)
        val time: TextView = view.findViewById(R.id.time)
        val location: TextView = view.findViewById(R.id.location)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meeting, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.time.text = item.startsAt
        holder.location.text = item.location

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount() = items.size
}