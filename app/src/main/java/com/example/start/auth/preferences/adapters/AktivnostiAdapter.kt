package com.example.start.auth.preferences.adapters

import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.start.R
import com.example.start.shared.data_classes.dtos.OptionDto

class AktivnostiAdapter(
    private var items: List<OptionDto>
) : RecyclerView.Adapter<AktivnostiAdapter.ActivityViewHolder>() {

    private val selectedIds = mutableSetOf<Int>()

    class ActivityViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.imgIcon)
        val card: CardView = view.findViewById(R.id.cardView)
        val title: TextView = view.findViewById(R.id.txtTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.clan_activity, parent, false)
        return ActivityViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        val item = items[position]

        holder.title.text = item.name
        holder.icon.setLayerType(View.LAYER_TYPE_SOFTWARE, null)

        val fullImageUrl = "http://192.168.1.12:5050/" + item.imageUrl

        Glide.with(holder.itemView)
            .load(fullImageUrl)
            .into(holder.icon)


        val selected = selectedIds.contains(item.id)
        val color = if (selected) "#F6EEFF" else "#FFFFFF"
        holder.card.setCardBackgroundColor(color.toColorInt())

//        holder.icon.imageTintList = ColorStateList.valueOf(color.toColorInt())

        holder.itemView.setOnClickListener {
            if (selectedIds.contains(item.id)) selectedIds.remove(item.id)
            else selectedIds.add(item.id)

            holder.itemView.startAnimation(
                AnimationUtils.loadAnimation(holder.itemView.context, R.anim.select_animacija)
            )

            holder.itemView.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

            notifyItemChanged(position)
        }
    }

//    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
//        val item = items[position]
//        holder.icon.setImageResource(item.icon)
//        holder.title.text = item.title
//        holder.itemView.isSelected = selectedItems.contains(position)
//
//        holder.itemView.setOnClickListener {
//            if (selectedItems.contains(position)) {
//                selectedItems.remove(position)
//            } else {
//                selectedItems.add(position)
//            }
//
//            holder.itemView.startAnimation(
//                AnimationUtils.loadAnimation(holder.itemView.context, R.anim.select_animacija)
//            )
//
//            holder.itemView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
//
//            notifyItemChanged(position)
//        }
//
//    }



    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<OptionDto>) {
        items = newItems
        selectedIds.clear()
        notifyDataSetChanged()
    }

    fun hasSelection(): Boolean = selectedIds.isNotEmpty()

    fun getSelectedIds(): List<Int> = selectedIds.toList()
}