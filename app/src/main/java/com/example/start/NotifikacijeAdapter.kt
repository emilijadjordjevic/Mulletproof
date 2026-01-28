package com.example.start

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import android.util.Log

class NotifikacijeAdapter(
    private val onOpen: (Notifikacija) -> Unit,

    private val onInviteAccept: (Notifikacija) -> Unit,
    private val onInviteDecline: (Notifikacija) -> Unit,

    private val onJoinReqApprove: (Notifikacija) -> Unit,
    private val onJoinReqDecline: (Notifikacija) -> Unit,
) : RecyclerView.Adapter<NotifikacijeAdapter.NotifViewHolder>() {

    private val items = mutableListOf<Notifikacija>()

    class NotifViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNaslov: TextView = view.findViewById(R.id.tvNotifTitle)
        val tvOpis: TextView = view.findViewById(R.id.tvNotifBody)
        val tvVremeRel: TextView = view.findViewById(R.id.tvTimeAgo)
        val tvDatum: TextView = view.findViewById(R.id.tvDate)
        val tvLokacija: TextView = view.findViewById(R.id.tvLocation)
        val layoutDugmad: View = view.findViewById(R.id.buttonLayout)
        val unreadDot: View = view.findViewById(R.id.unreadDot)
        val btnAccept: MaterialButton = view.findViewById(R.id.btnAccept)
        val btnDecline: MaterialButton = view.findViewById(R.id.btnDecline)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotifViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notifikacija, parent, false)
        return NotifViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotifViewHolder, position: Int) {
        val notif = items[position]

        holder.tvNaslov.text = notif.naslov
        holder.tvOpis.text = notif.opis
        holder.tvVremeRel.text = notif.vremeRelativno

        holder.tvDatum.text = notif.datum ?: ""
        holder.tvLokacija.text = notif.lokacija ?: ""

        holder.tvDatum.visibility = if (notif.datum != null) View.VISIBLE else View.GONE
        holder.tvLokacija.visibility = if (notif.lokacija != null) View.VISIBLE else View.GONE

        holder.unreadDot.visibility = if (notif.isUnread) View.VISIBLE else View.GONE

        fun hideButtons() {
            Log.d("NOTIF_BTN", "HIDE id=${notif.id}")
            holder.layoutDugmad.visibility = View.GONE
            holder.btnAccept.setOnClickListener(null)
            holder.btnDecline.setOnClickListener(null)
        }

        fun showButtons(
            acceptText: String,
            declineText: String,
            onAcceptClick: () -> Unit,
            onDeclineClick: () -> Unit
        ) {
            Log.d("NOTIF_BTN", "SHOW id=${notif.id} action=${notif.action}")
            holder.layoutDugmad.visibility = View.VISIBLE
            holder.btnAccept.text = acceptText
            holder.btnDecline.text = declineText
            holder.btnAccept.setOnClickListener { onAcceptClick() }
            holder.btnDecline.setOnClickListener { onDeclineClick() }
        }
        Log.d(
            "NOTIF_UI",
            "id=${notif.id} rawType=${notif.rawType} action=${notif.action} unread=${notif.isUnread} joinReqId=${notif.meetingJoinRequestId} inviteId=${notif.meetingInviteId}"
        )
        when (notif.action) {
            NotifAction.INVITE_ACCEPT_DECLINE -> {
                if (notif.meetingInviteId == null) hideButtons()
                else showButtons(
                    acceptText = "Prihvati",
                    declineText = "Odbij",
                    onAcceptClick = { onInviteAccept(notif) },
                    onDeclineClick = { onInviteDecline(notif) }
                )
            }

            NotifAction.JOINREQ_APPROVE_DECLINE -> {
                if (notif.meetingJoinRequestId == null) hideButtons()
                else showButtons(
                    acceptText = "Odobri",
                    declineText = "Odbij",
                    onAcceptClick = { onJoinReqApprove(notif) },
                    onDeclineClick = { onJoinReqDecline(notif) }
                )
            }

            NotifAction.NONE -> hideButtons()
        }

        holder.itemView.setOnClickListener { onOpen(notif) }
    }

    override fun getItemCount() = items.size

    fun setAll(list: List<Notifikacija>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    fun prepend(item: Notifikacija) {
        if (items.any { it.id == item.id }) return
        items.add(0, item)
        notifyItemInserted(0)
    }

    fun removeById(id: String) {
        val idx = items.indexOfFirst { it.id == id }
        if (idx == -1) return
        items.removeAt(idx)
        notifyItemRemoved(idx)
    }

    fun markRead(id: String) {
        val idx = items.indexOfFirst { it.id == id }
        if (idx == -1) return
        val old = items[idx]
        items[idx] = old.copy(isUnread = false)
        notifyItemChanged(idx)
    }

    fun remove(id: String) {
        val idx = items.indexOfFirst { it.id == id }
        if (idx == -1) return
        items.removeAt(idx)
        notifyItemRemoved(idx)
    }
}