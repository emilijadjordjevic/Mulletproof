package com.example.start.home.settings.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.BlokiraniKorisnik
import com.example.start.home.homepage.UserProfileDto1

class BlokiraniKorisnikAdapter(private val items: List<UserProfileDto1>,
                               private val onUnblock: (UserProfileDto1) -> Unit) : RecyclerView.Adapter<BlokiraniKorisnikAdapter.ViewHolder>()  {class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {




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

        holder.name.text = "${item.firstName} ${item.lastName}"
        holder.year.text = item.studyYearCode
        holder.faculty.text = item.facultyName
        holder.city.text = item.city

        holder.unblock.setOnClickListener {
            onUnblock(item)
        }
    }

    override fun getItemCount(): Int = items.size
}