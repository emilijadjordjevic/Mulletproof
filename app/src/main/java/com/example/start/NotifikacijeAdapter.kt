package com.example.start

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NotifikacijeAdapter(private val lista: List<Notifikacija>) :
    RecyclerView.Adapter<NotifikacijeAdapter.NotifViewHolder>() {

    class NotifViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNaslov: TextView = view.findViewById(R.id.tvNotifTitle)
        val tvOpis: TextView = view.findViewById(R.id.tvNotifBody)
        val tvVremeRel: TextView = view.findViewById(R.id.tvTimeAgo)
        val tvDatum: TextView = view.findViewById(R.id.tvDate)
        val tvLokacija: TextView = view.findViewById(R.id.tvLocation)
        val layoutDugmad: View = view.findViewById(R.id.buttonLayout)
        val unreadDot: View = view.findViewById(R.id.unreadDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotifViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notifikacija, parent, false)
        return NotifViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotifViewHolder, position: Int) {
        val notif = lista[position]

        holder.tvNaslov.text = notif.naslov
        holder.tvOpis.text = notif.opis
        holder.tvVremeRel.text = notif.vremeRelativno

        holder.tvDatum.text = notif.datum ?: ""
        holder.tvLokacija.text = notif.lokacija ?: ""
        holder.tvDatum.visibility = if (notif.datum != null) View.VISIBLE else View.GONE
        holder.tvLokacija.visibility = if (notif.lokacija != null) View.VISIBLE else View.GONE

        holder.layoutDugmad.visibility = if (notif.tip == NotifType.SASTANAK) View.VISIBLE else View.GONE

        holder.unreadDot.visibility = if (notif.isUnread) View.VISIBLE else View.GONE
    }

    override fun getItemCount() = lista.size
}