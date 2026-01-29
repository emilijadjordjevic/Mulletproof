package com.example.start.home.meetings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.start.R
import com.example.start.home.homepage.UserProfileDto1
import com.google.android.material.button.MaterialButton

class FilteredUserAdapter(
    private val onAddClick: (UserProfileDto1) -> Unit
) : RecyclerView.Adapter<FilteredUserAdapter.VH>() {

    private val items = mutableListOf<UserProfileDto1>()

    fun submit(list: List<UserProfileDto1>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user_search, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], onAddClick)
    }

    override fun getItemCount() = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {

        // Support BOTH possible ids
        private val avatar: ImageView? =
            v.findViewById(R.id.imgAvatar) ?: v.findViewById(R.id.ivAvatar)

        // Some of your adapters used tvSub instead of tvMeta
        private val nameTv: TextView? =
            v.findViewById(R.id.tvName)

        private val subTv: TextView? =
            v.findViewById(R.id.tvSub) // in case your file has tvSub instead of tvMeta

        private val metaTv: TextView? =
            v.findViewById(R.id.tvMeta)

        private val btnAdd: MaterialButton? =
            v.findViewById(R.id.btnAdd)

        fun bind(u: UserProfileDto1, onAddClick: (UserProfileDto1) -> Unit) {
            val name = listOfNotNull(u.firstName, u.lastName).joinToString(" ").ifBlank { "Korisnik" }
            val meta = listOfNotNull(u.city, u.universityName).joinToString(" • ")

            // Put name into whichever exists
            nameTv?.text = name
            subTv?.text = meta
            metaTv?.text = meta

            avatar?.load(u.profileImageUrl) {
                crossfade(true)
                placeholder(R.drawable.user_image)
                error(R.drawable.user_image)
            }

            // Click behavior
            btnAdd?.setOnClickListener { onAddClick(u) }
            itemView.setOnClickListener { onAddClick(u) }
        }
    }
}