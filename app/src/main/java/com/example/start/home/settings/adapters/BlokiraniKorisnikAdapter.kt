package com.example.start.home.settings.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.BlokiraniKorisnik

class BlokiraniKorisnikAdapter(private val items: List<BlokiraniKorisnik>,
                               private val onUnblock: (BlokiraniKorisnik) -> Unit) : RecyclerView.Adapter<BlokiraniKorisnikAdapter.ViewHolder>()  {class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {




    val year: TextView = view.findViewById(R.id.userYear)

    val name: TextView = view.findViewById(R.id.userName)
    val faculty: TextView = view.findViewById(R.id.userFaculty)
    val city: TextView = view.findViewById(R.id.userCity)
    val unblock: View = view.findViewById(R.id.unblockButton)
}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.blokirani_korisnik, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.name.text = item.imePrezime
        holder.year.text = item.godina
        holder.faculty.text = item.fakultet
        holder.city.text = item.grad

        holder.unblock.setOnClickListener {
            onUnblock(item)
        }
    }

    override fun getItemCount(): Int = items.size
}