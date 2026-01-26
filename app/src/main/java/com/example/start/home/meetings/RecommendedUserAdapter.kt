package com.example.start.home.meetings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.google.android.material.button.MaterialButton

class RecommendedUserAdapter : RecyclerView.Adapter<RecommendedUserAdapter.VH>() {

    private val items = mutableListOf<UserProfileDto>()
    var onAdd: ((UserProfileDto) -> Unit)? = null

    fun submit(list: List<UserProfileDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    fun isEmpty(): Boolean = items.isEmpty()

    private fun removeAt(position: Int) {
        if (position in items.indices) {
            items.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recommended_user, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = items[position]
        val name = listOfNotNull(u.firstName, u.lastName).joinToString(" ").ifBlank { "Korisnik" }
        holder.tvName.text = name
        holder.tvMeta.text = u.city?.takeIf { it.isNotBlank() } ?: "Preporuka za tebe"

        holder.imgAvatar.load(u.profileImageUrl) {
            crossfade(true)
        }

        holder.itemView.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            onAdd?.invoke(items[pos])
            removeAt(pos)
        }

        holder.btnAdd.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            onAdd?.invoke(items[pos])
            removeAt(pos)
        }
    }

    override fun getItemCount(): Int = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val imgAvatar: ImageView = v.findViewById(R.id.imgAvatar)
        val tvName: TextView = v.findViewById(R.id.tvName)
        val tvMeta: TextView = v.findViewById(R.id.tvMeta)
        val btnAdd: MaterialButton = v.findViewById(R.id.btnAdd)
    }
}