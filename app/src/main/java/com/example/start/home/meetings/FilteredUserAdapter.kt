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

class FilteredUserAdapter(
    private val onClick: (UserProfileDto1) -> Unit
) : RecyclerView.Adapter<FilteredUserAdapter.VH>() {

    private val items = mutableListOf<UserProfileDto1>()

    fun submit(list: List<UserProfileDto1>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        // ⚠️ Očekujem da imaš item layout sa ivAvatar, tvName, tvMeta.
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user_search, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], onClick)
    }

    override fun getItemCount() = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        private val iv = v.findViewById<ImageView>(R.id.ivAvatar)
        private val tvName = v.findViewById<TextView>(R.id.tvName)
        private val tvMeta = v.findViewById<TextView>(R.id.tvMeta)

        fun bind(u: UserProfileDto1, onClick: (UserProfileDto1) -> Unit) {
            val name = listOfNotNull(u.firstName, u.lastName).joinToString(" ").ifBlank { "Korisnik" }
            tvName.text = name
            tvMeta.text = listOfNotNull(u.city, u.universityName).joinToString(" • ")

            iv.load(u.profileImageUrl) {
                crossfade(true)
                placeholder(R.drawable.user_image)
                error(R.drawable.user_image)
            }

            itemView.setOnClickListener { onClick(u) }
        }
    }
}
