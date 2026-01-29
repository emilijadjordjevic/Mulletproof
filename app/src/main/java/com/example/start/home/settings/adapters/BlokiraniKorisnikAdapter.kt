package com.example.start.home.settings.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.BlokiraniKorisnikResponse

class BlokiraniKorisnikAdapter(
    private val items: List<BlokiraniKorisnikResponse>,
    private val onUnblock: (BlokiraniKorisnikResponse) -> Unit
) : RecyclerView.Adapter<BlokiraniKorisnikAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val avatar: ImageView = view.findViewById(R.id.userAvatar)
        val name: TextView = view.findViewById(R.id.userName)
        val faculty: TextView = view.findViewById(R.id.userFaculty)
        val city: TextView = view.findViewById(R.id.userCity)
        val year: TextView = view.findViewById(R.id.userYear)
        val unblock: View = view.findViewById(R.id.unblockButton)
        val blockedBadge: ImageView = view.findViewById(R.id.blockedBadgee)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.blokirani_korisnik, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        val fullName = "${item.firstName ?: ""} ${item.lastName ?: ""}".trim()
        holder.name.text = if (fullName.isNotEmpty()) fullName else "Korisnik"

        holder.faculty.text = item.facultyName ?: "Fakultet nije naveden"
        holder.city.text = item.city ?: "Grad nije naveden"

        holder.year.visibility = View.GONE

        val fullUrl = item.profileImageUrl?.let { imagePath ->
            if (imagePath.startsWith("http")) {
                imagePath
            } else {
//                "http://192.168.1.50:5050/$imagePath"
//                "http://192.168.1.7:5050/$imagePath"
                "http://softeng.pmf.kg.ac.rs:10000$imagePath"
            }
        }

        holder.avatar.load(fullUrl) {
            crossfade(true)
            placeholder(R.drawable.user_image)
            error(R.drawable.user_image)
            transformations(CircleCropTransformation())
        }
        // --------------------------------

        holder.unblock.setOnClickListener {
            onUnblock(item)
        }
    }

    override fun getItemCount(): Int = items.size
}