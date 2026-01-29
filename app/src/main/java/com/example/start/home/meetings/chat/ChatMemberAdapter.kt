package com.example.start.home.meetings.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.start.R
import com.example.start.shared.data_classes.dtos.ChatMemberInfoDto

class ChatMembersAdapter(
    private val onMapClick: (ChatMemberInfoDto) -> Unit
) : androidx.recyclerview.widget.ListAdapter<ChatMemberInfoDto, ChatMembersAdapter.VH>(DIFF) {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val iv = v.findViewById<android.widget.ImageView>(R.id.ivAvatar)
        val tvName = v.findViewById<android.widget.TextView>(R.id.tvName)
        val tvMeta = v.findViewById<android.widget.TextView>(R.id.tvMeta)
        val tvAction = v.findViewById<android.widget.TextView>(R.id.tvAction)
        val onlineDot = v.findViewById<View>(R.id.viewOnlineDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_member, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val m = getItem(position)

        holder.onlineDot.visibility = if (m.presenceStatus == 1) View.VISIBLE else View.GONE

        val imageUrl = m.profileImageUrl?.let {
            "http://192.168.1.50:5050$it"
//            "http://softeng.pmf.kg.ac.rs:10000$it"
        }

        holder.iv.load(imageUrl) {
            crossfade(true)
            placeholder(R.drawable.user_image)
            error(R.drawable.user_image)
        }

        holder.tvName.text = m.fullName

        holder.tvMeta.text =
            if (m.presenceStatus == 1) "Aktivan/na sada"
            else "Poslednji put: ${prettyLastSeen(m.lastSeenAt ?: m.presenceUpdatedAt)}"

        val canShowMap = m.isLocationVisible && m.latitude != null && m.longitude != null
        holder.tvAction.visibility = if (canShowMap) View.VISIBLE else View.GONE
        holder.tvAction.setOnClickListener { onMapClick(m) }
    }

    companion object {
        private val DIFF = object : androidx.recyclerview.widget.DiffUtil.ItemCallback<ChatMemberInfoDto>() {
            override fun areItemsTheSame(a: ChatMemberInfoDto, b: ChatMemberInfoDto) =
                a.userId.equals(b.userId, ignoreCase = true)

            override fun areContentsTheSame(a: ChatMemberInfoDto, b: ChatMemberInfoDto) =
                a == b
        }
    }

    private fun prettyLastSeen(iso: String?): String {
        if (iso.isNullOrBlank()) return "—"
        return runCatching {
            val odt = java.time.OffsetDateTime.parse(iso)
            val now = java.time.OffsetDateTime.now()
            val mins = java.time.Duration.between(odt, now).toMinutes()
            when {
                mins < 1 -> "malopre"
                mins < 60 -> "pre ${mins} min"
                mins < 24 * 60 -> "pre ${mins / 60} h"
                else -> odt.toLocalDateTime().toString().replace('T', ' ').take(16)
            }
        }.getOrElse { iso.take(16) }
    }
}