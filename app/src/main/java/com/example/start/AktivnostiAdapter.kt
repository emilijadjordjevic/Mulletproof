package com.example.start

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.animation.AnimationUtils
class AktivnostiAdapter(private val items: List<AktivnostiClan>) :
    RecyclerView.Adapter<AktivnostiAdapter.ActivityViewHolder>() {
    private var selectedItems = mutableSetOf<Int>()

    class ActivityViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.imgIcon)
        val title: TextView = view.findViewById(R.id.txtTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.clan_activity, parent, false)
        return ActivityViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        val item = items[position]
        holder.icon.setImageResource(item.icon)
        holder.title.text = item.title
        holder.itemView.isSelected = selectedItems.contains(position)

        holder.itemView.setOnClickListener {
            if (selectedItems.contains(position)) {
                selectedItems.remove(position)
            } else {
                selectedItems.add(position)
            }

            holder.itemView.startAnimation(
                AnimationUtils.loadAnimation(holder.itemView.context, R.anim.select_animacija)
            )

            holder.itemView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)

            notifyItemChanged(position)
        }

    }

    override fun getItemCount(): Int = items.size

    fun hasSelection(): Boolean {
        return selectedItems.isNotEmpty()
    }
}