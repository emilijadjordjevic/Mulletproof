package com.example.start.home.meetings.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.start.R
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import java.time.OffsetDateTime

class ChatAdapter(
    private val myUserId: String,
    private val avatarUrlProvider: (String) -> String?,
    private val onUserClick: (String) -> Unit,
    private val onMyMessageLongPress: (ChatMessageDto) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ChatMessageDto>()
    private val ids = HashSet<String>()

    fun setMessages(list: List<ChatMessageDto>) {
        items.clear()
        ids.clear()
        list.forEach { m -> if (ids.add(m.id)) items.add(m) }
        notifyDataSetChanged()
    }

    fun updateMessage(updated: ChatMessageDto) {
        val idx = items.indexOfFirst { it.id == updated.id }
        if (idx == -1) return
        items[idx] = updated
        notifyItemChanged(idx)
    }

    fun addMessage(msg: ChatMessageDto) {
        if (!ids.add(msg.id)) return
        items.add(msg)
        notifyItemInserted(items.lastIndex)
    }

    fun removeMessage(messageId: String) {
        val idx = items.indexOfFirst { it.id == messageId }
        if (idx == -1) return
        ids.remove(messageId)
        items.removeAt(idx)
        notifyItemRemoved(idx)
    }

    private fun norm(s: String?) = s?.trim()?.lowercase().orEmpty()

    override fun getItemViewType(position: Int): Int {
        val s = norm(items[position].senderUserId)
        val me = norm(myUserId)
        return if (s == me) VIEW_ME else VIEW_OTHER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_ME) {
            MeVH(inflater.inflate(R.layout.item_message_me, parent, false))
        } else {
            OtherVH(inflater.inflate(R.layout.item_message_other, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val m = items[position]
        val time = prettyTime(m.createdAt)

        when (holder) {
            is MeVH -> {
                holder.bind(m, time)
                holder.itemView.setOnLongClickListener { onMyMessageLongPress(m); true }
            }
            is OtherVH -> {
                val avatar = avatarUrlProvider(m.senderUserId)
                holder.bind(m, time, avatar, onUserClick)
            }
        }
    }

    override fun getItemCount() = items.size

    class MeVH(v: View) : RecyclerView.ViewHolder(v) {
        private val tvMessage = v.findViewById<TextView>(R.id.tvMessage)
        private val tvTime = v.findViewById<TextView>(R.id.tvTime)

        fun bind(m: ChatMessageDto, time: String) {
            tvMessage.text = m.content
            tvTime.text = time
        }
    }

    class OtherVH(v: View) : RecyclerView.ViewHolder(v) {
        private val tvSender = v.findViewById<TextView>(R.id.tvSender)
        private val tvMessage = v.findViewById<TextView>(R.id.tvMessage)
        private val tvTime = v.findViewById<TextView>(R.id.tvTime)
        private val ivAvatar = v.findViewById<android.widget.ImageView>(R.id.ivMsgAvatar)

        fun bind(
            m: ChatMessageDto,
            time: String,
            avatarUrl: String?,
            onUserClick: (String) -> Unit
        ) {
            tvSender.text = m.senderName ?: "User"
            tvMessage.text = m.content
            tvTime.text = time

            ivAvatar.load(avatarUrl) {
                crossfade(true)
                placeholder(R.drawable.user_image)
                error(R.drawable.user_image)
            }

            ivAvatar.setOnClickListener { onUserClick(m.senderUserId) }
            tvSender.setOnClickListener { onUserClick(m.senderUserId) }
        }
    }

    companion object {
        private const val VIEW_OTHER = 0
        private const val VIEW_ME = 1

        fun prettyTime(iso: String): String {
            return runCatching {
                OffsetDateTime.parse(iso).toLocalTime().toString().take(5)
            }.getOrElse { iso.take(16) }
        }
    }
}