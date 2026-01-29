package com.example.start.home.meetings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.joinRequests.PendingJoinRequestDto
import com.google.android.material.button.MaterialButton

class PendingJoinRequestsAdapter(
    private val items: MutableList<PendingJoinRequestDto>,
    private val onApprove: (PendingJoinRequestDto) -> Unit,
    private val onDecline: (PendingJoinRequestDto) -> Unit
) : RecyclerView.Adapter<PendingJoinRequestsAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvUser: TextView = view.findViewById(R.id.tvUser)
        val tvMsg: TextView = view.findViewById(R.id.tvMsg)
        val btnApprove: MaterialButton = view.findViewById(R.id.btnApprove)
        val btnDecline: MaterialButton = view.findViewById(R.id.btnDecline)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pending_join_request, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvUser.text = "UserId: ${item.requesterUserId}"
        holder.tvMsg.text = item.message ?: holder.itemView.context.getString(R.string.nema_poruka)
        holder.btnApprove.setOnClickListener { onApprove(item) }
        holder.btnDecline.setOnClickListener { onDecline(item) }
    }

    override fun getItemCount(): Int = items.size

    fun setAll(newItems: List<PendingJoinRequestDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}