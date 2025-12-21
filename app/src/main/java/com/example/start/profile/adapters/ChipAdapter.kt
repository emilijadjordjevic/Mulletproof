package com.example.start.profile.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.start.R
import com.example.start.shared.data_classes.dtos.PreferenceChip

class ChipAdapter(
    private val items: List<PreferenceChip>,
    preSelectedIds: Set<String> = emptySet(),
    private val onSelectionChanged: (Set<String>) -> Unit
) : RecyclerView.Adapter<ChipAdapter.VH>() {

    private val selectedIds = preSelectedIds.toMutableSet()

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvChip: TextView = itemView.findViewById(R.id.tvChip)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_chip, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvChip.text = item.label

        holder.tvChip.isSelected = selectedIds.contains(item.id)

        holder.tvChip.setOnClickListener {
            if (selectedIds.contains(item.id)) selectedIds.remove(item.id)
            else selectedIds.add(item.id)

            notifyItemChanged(position)
            onSelectionChanged(selectedIds)
        }
    }

    override fun getItemCount(): Int = items.size

    fun getSelectedIds(): Set<String> = selectedIds.toSet()
}