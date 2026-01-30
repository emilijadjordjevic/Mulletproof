package com.example.start

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto
import coil.load // Ensure you have the Coil library for images

class ParticipantSearchAdapter(
    private val onClick: (UserProfileDto) -> Unit
) : RecyclerView.Adapter<ParticipantSearchAdapter.VH>() {

    private val items = mutableListOf<UserProfileDto>()

    fun submit(newItems: List<UserProfileDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    // ✅ Update VH to use tvMeta instead of tvSub
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvName)
        val meta: TextView = v.findViewById(R.id.tvMeta)
        val avatar: ImageView = v.findViewById(R.id.imgAvatar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_search, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = items[position]

        val displayName = listOfNotNull(u.firstName, u.lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "Korisnik" }

        val displayMeta = listOfNotNull(u.city, u.universityName)
            .filter { it.isNotBlank() }
            .joinToString(" • ")

        holder.name.text = displayName
        holder.meta.text = displayMeta

        // Handle visibility if meta is empty
        holder.meta.visibility = if (displayMeta.isBlank()) View.GONE else View.VISIBLE

        // Load the image if your layout has an ImageView
        holder.avatar.load(u.profileImageUrl) {
            placeholder(R.drawable.user_image)
            error(R.drawable.user_image)
        }

        holder.itemView.setOnClickListener { onClick(u) }
    }

    override fun getItemCount() = items.size
}