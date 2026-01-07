package com.example.start
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto

class ParticipantSearchAdapter(
    private val onClick: (UserProfileDto) -> Unit
) : RecyclerView.Adapter<ParticipantSearchAdapter.VH>() {

    private val items = mutableListOf<UserProfileDto>()

    fun submit(newItems: List<UserProfileDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvName)
        val sub: TextView = v.findViewById(R.id.tvSub)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_search, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = items[position]

        val displayName =
            listOfNotNull(
                u.firstName,
                u.lastName
            ).joinToString(" ")

        holder.sub.text = (u.firstName + " " + u.lastName) ?: ""
        holder.sub.visibility = if (holder.sub.text.isBlank()) View.GONE else View.VISIBLE

        holder.itemView.setOnClickListener { onClick(u) }
    }

    override fun getItemCount() = items.size
}