package com.example.start.home.meetings
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.meetings.PublicMeetingListItemDto
import com.google.android.material.button.MaterialButton
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
class PublicMeetingsAdapter(
    private val items: MutableList<PublicMeetingListItemDto>,
    private val onJoinClick: (PublicMeetingListItemDto) -> Unit,
    private val onOpenDetails: (PublicMeetingListItemDto) -> Unit
) : RecyclerView.Adapter<PublicMeetingsAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.title)
        val time: TextView = view.findViewById(R.id.time)
        val location: TextView = view.findViewById(R.id.location)
        val capacity: TextView = view.findViewById(R.id.capacity)
        val btnJoin: MaterialButton = view.findViewById(R.id.btnJoin)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_public_meeting, parent, false)
        return VH(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.title.text = item.title
        holder.location.text = item.location

        holder.time.text = try {
            val odt = OffsetDateTime.parse(item.startsAt)
            odt.toLocalDateTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy • HH:mm"))
        } catch (_: Exception) {
            item.startsAt
        }

        holder.capacity.text =
            if (item.maxParticipants == null) "${item.participantsCount}/∞"
            else "${item.participantsCount}/${item.maxParticipants}"

        holder.btnJoin.isEnabled = item.hasFreeSpots
        holder.btnJoin.text = if (item.hasFreeSpots) "Prijavi se" else "Popunjeno"

        holder.btnJoin.setOnClickListener { onJoinClick(item) }

        holder.itemView.setOnClickListener { onOpenDetails(item) }
    }

    override fun getItemCount(): Int = items.size

    fun setAll(newItems: List<PublicMeetingListItemDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}