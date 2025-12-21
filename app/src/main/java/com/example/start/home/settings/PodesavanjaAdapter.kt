package com.example.start.home.settings
import androidx.recyclerview.widget.RecyclerView
import android.widget.ImageView
import android.widget.TextView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.start.R

class PodesavanjaAdapter(
    private val items: List<SettingItem>,
    private val onClick: (SettingItem) -> Unit
) : RecyclerView.Adapter<PodesavanjaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.icon)
        val title: TextView = view.findViewById(R.id.title)
        val arrow: ImageView = view.findViewById(R.id.arrow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.stavka_podesavanja, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        if (position < items.size - 1) {
            holder.itemView.setBackgroundResource(R.drawable.item_bottom_border)
        } else {
            holder.itemView.setBackgroundResource(android.R.color.transparent)
        }

        holder.icon.setImageResource(item.icon)
        holder.title.text = item.title

        holder.itemView.setOnClickListener { onClick(item) }
    }


    override fun getItemCount() = items.size
}

data class SettingItem(val title: String, val icon: Int)
