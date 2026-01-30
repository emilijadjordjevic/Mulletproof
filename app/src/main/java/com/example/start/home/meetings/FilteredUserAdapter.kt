package com.example.start.home.meetings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.bumptech.glide.Glide
import com.example.start.R
import com.example.start.home.homepage.UserProfileDto1
import com.google.android.material.button.MaterialButton

class FilteredUserAdapter(
    private val onAddClick: (UserProfileDto1) -> Unit
) : RecyclerView.Adapter<FilteredUserAdapter.VH>() {

    private var items = listOf<UserProfileDto1>()

    fun submit(newList: List<UserProfileDto1>) {
        this.items = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user_search, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = items[position]

        // Construct display name
        val fullName = listOfNotNull(u.firstName, u.lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "Korisnik" }

        // Construct metadata (City + University)
        val meta = listOfNotNull(u.city, u.universityName)
            .filter { it.isNotBlank() }
            .joinToString(" • ")

        holder.name.text = fullName
        holder.meta.text = meta

        val fullImageUrl = "http://softeng.pmf.kg.ac.rs:10000/" + u.profileImageUrl

        Glide.with(holder.itemView.context)
            .load(fullImageUrl)
            .placeholder(R.drawable.user_image)
            .error(R.drawable.user_image)
//            .centerCrop()
            .circleCrop()
            .into(holder.avatar)

        holder.btnAdd.setOnClickListener { onAddClick(u) }
        holder.itemView.setOnClickListener { onAddClick(u) }
    }

    override fun getItemCount() = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val avatar: ImageView = v.findViewById(R.id.imgAvatar)
        val name: TextView = v.findViewById(R.id.tvName)
        val meta: TextView = v.findViewById(R.id.tvMeta)
        val btnAdd: MaterialButton = v.findViewById(R.id.btnAdd)
    }
}