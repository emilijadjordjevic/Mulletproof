package com.example.start.home.meetings.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.ChatMessageDto

class ChatAdapter(
    private val myUserId: String,
    private val onMyMessageLongPress: (ChatMessageDto) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ChatMessageDto>()
    private val ids = HashSet<String>()

    fun setMessages(list: List<ChatMessageDto>) {
        items.clear()
        ids.clear()
        list.forEach { m ->
            if (ids.add(m.id)) items.add(m)
        }
        notifyDataSetChanged()
    }

    fun addMessage(msg: ChatMessageDto) {
        if (!ids.add(msg.id)) return
        items.add(msg)
        notifyItemInserted(items.lastIndex)
    }
    private fun norm(s: String?) = s?.trim()?.lowercase().orEmpty()

    override fun getItemViewType(position: Int): Int {
        val s = norm(items[position].senderUserId)
        val me = norm(myUserId)
        android.util.Log.d("CHAT", "sender=$s me=$me content=${items[position].content}")
        return if (s == me) VIEW_ME else VIEW_OTHER
    }

    fun removeMessage(messageId: String) {
        val idx = items.indexOfFirst { it.id == messageId }
        if (idx == -1) return
        ids.remove(messageId)
        items.removeAt(idx)
        notifyItemRemoved(idx)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_ME) {
            val v = inflater.inflate(R.layout.item_message_me, parent, false)
            MeVH(v)
        } else {
            val v = inflater.inflate(R.layout.item_message_other, parent, false)
            OtherVH(v)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val m = items[position]
        when (holder) {
            is MeVH -> {
                holder.bind(m)
                holder.itemView.setOnLongClickListener {
                    onMyMessageLongPress(m)
                    true
                }
            }
            is OtherVH -> holder.bind(m)
        }
    }

    override fun getItemCount() = items.size

    class MeVH(v: View) : RecyclerView.ViewHolder(v) {
        private val tvMessage = v.findViewById<TextView>(R.id.tvMessage)
        private val tvTime = v.findViewById<TextView>(R.id.tvTime)

        fun bind(m: ChatMessageDto) {
            tvMessage.text = m.content
            tvTime.text = m.createdAt.take(16) // quick
        }
    }

    class OtherVH(v: View) : RecyclerView.ViewHolder(v) {
        private val tvSender = v.findViewById<TextView>(R.id.tvSender)
        private val tvMessage = v.findViewById<TextView>(R.id.tvMessage)
        private val tvTime = v.findViewById<TextView>(R.id.tvTime)

        fun bind(m: ChatMessageDto) {
            tvSender.text = m.senderName ?: "User"
            tvMessage.text = m.content
            tvTime.text = m.createdAt.take(16)
        }
    }

    companion object {
        private const val VIEW_OTHER = 0
        private const val VIEW_ME = 1
    }
}