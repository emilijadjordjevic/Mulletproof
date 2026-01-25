package com.example.start.home.meetings.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.start.R
import com.example.start.shared.data_classes.dtos.ChatMemberInfoDto

class ChatMembersAdapter(
    private val items: List<ChatMemberInfoDto>,
    private val onMapClick: (ChatMemberInfoDto) -> Unit
) : RecyclerView.Adapter<ChatMembersAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val iv = v.findViewById<android.widget.ImageView>(R.id.ivAvatar)
        val tvName = v.findViewById<android.widget.TextView>(R.id.tvName)
        val tvMeta = v.findViewById<android.widget.TextView>(R.id.tvMeta)
        val tvAction = v.findViewById<android.widget.TextView>(R.id.tvAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_member, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val m = items[position]

        holder.iv.load(m.profileImageUrl) {
            crossfade(true)
            placeholder(R.drawable.user_image)
            error(R.drawable.user_image)
        }

        holder.tvName.text = m.fullName

        val last = m.locationUpdatedAt ?: m.statusUpdatedAt
        holder.tvMeta.text = if (last != null) "poslednji put: $last" else "—"

        val canShowMap = m.isLocationVisible && m.latitude != null && m.longitude != null
        holder.tvAction.visibility = if (canShowMap) View.VISIBLE else View.GONE
        holder.tvAction.setOnClickListener { onMapClick(m) }
    }

    override fun getItemCount() = items.size
}