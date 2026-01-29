package com.example.start.home.settings

import androidx.recyclerview.widget.RecyclerView
import android.widget.ImageView
import android.widget.TextView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SwitchCompat
import com.example.start.R

class PodesavanjaAdapter(
    private val items: List<SettingItem>,
    private val onClick: (SettingItem) -> Unit
) : RecyclerView.Adapter<PodesavanjaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.icon)
        val title: TextView = view.findViewById(R.id.title)
        val arrow: ImageView = view.findViewById(R.id.arrow)
//        val switchSetting: SwitchCompat = view.findViewById(R.id.switchSetting)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.stavka_podesavanja, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.itemView.setBackgroundResource(R.drawable.item_bottom_border)
//        if (position < items.size - 1) {
//            holder.itemView.setBackgroundResource(R.drawable.item_bottom_border)
//        } else {
////            holder.itemView.setBackgroundResource(android.R.color.transparent)
//            holder.itemView.setBackgroundResource(R.drawable.item_no_border)
//        }

        holder.icon.setImageResource(item.icon)
        holder.title.text = item.title

//        if (item.isSwitch) {
//            holder.arrow.visibility = View.GONE
//            holder.switchSetting.visibility = View.VISIBLE
//
//            // Sprečavamo da Switch samostalno hvata klikove, neka to radi ceo red (itemView)
//            holder.switchSetting.isClickable = false
//            holder.switchSetting.isFocusable = false
//
//            holder.switchSetting.setOnCheckedChangeListener(null)
//            holder.switchSetting.isChecked = item.isChecked
//
//            holder.itemView.setOnClickListener {
//                val newState = !item.isChecked
//                item.isChecked = newState
//                holder.switchSetting.isChecked = newState // Vizuelno pomeri slider
//                onClick(item) // Pošalji informaciju Fragmentu
//            }
//        } else {
//            holder.arrow.visibility = View.VISIBLE
//            holder.switchSetting.visibility = View.GONE
//
//            holder.itemView.setOnClickListener { onClick(item) }
//        }
    }

    override fun getItemCount() = items.size
}

data class SettingItem(val title: String,
                       val icon: Int,
                       val isSwitch: Boolean = false,
                       var isChecked: Boolean = false,

                       val id: Int = 0)
