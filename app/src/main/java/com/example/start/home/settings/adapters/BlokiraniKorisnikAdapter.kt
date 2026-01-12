package com.example.start.home.settings.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.home.homepage.UserProfileDto1
import com.example.start.shared.data_classes.dtos.BlokiraniKorisnikResponse

class BlokiraniKorisnikAdapter(private val items: List<BlokiraniKorisnikResponse>,
                               private val onUnblock: (BlokiraniKorisnikResponse) -> Unit) : RecyclerView.Adapter<BlokiraniKorisnikAdapter.ViewHolder>()  {class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {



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

        // Pošto response ima samo username, koristimo njega
        holder.name.text = item.username

        // Ostala polja sakrij ili postavi fixni tekst jer ih nemaš u response-u
        holder.year.text = "Blokiran korisnik"
        holder.faculty.visibility = View.GONE
        holder.city.visibility = View.GONE

        holder.unblock.setOnClickListener {
            onUnblock(item)
        }
    }

    override fun getItemCount(): Int = items.size
}