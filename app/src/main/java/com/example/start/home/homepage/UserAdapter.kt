package com.example.start.home.homepage

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.start.R
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.google.android.material.button.MaterialButton


class UserAdapter(
    private val users: MutableList<UserProfileDto1>,
    private val onUserClick: (UserProfileDto1) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.userName)
        val year: TextView = view.findViewById(R.id.userYear)
        val faculty: TextView = view.findViewById(R.id.userFaculty)
        val city: TextView = view.findViewById(R.id.userCity)
        val button: MaterialButton = view.findViewById(R.id.showProfileButton)
        val profileImage = view.findViewById<ImageView>(R.id.profileImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.user_card_item, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.name.text = "${user.firstName} ${user.lastName}"
        holder.year.text = user.studyYearCode
        holder.faculty.text = user.facultyName
        holder.city.text = user.city

        val imageUrl = user.profileImageUrl?.let {
//            "http://softeng.pmf.kg.ac.rs:10000$it"
            "http://192.168.1.50:5050$it" // zare
//            "http://192.168.1.7:5050$it" // ana
        }

        Glide.with(holder.itemView)
            .load(imageUrl)
            .placeholder(R.drawable.user_image)
            .error(R.drawable.user_image)
            .circleCrop()
            .into(holder.profileImage)


        holder.button.setOnClickListener {
            // TODO: Open profile
//            val context = it.context
//            val intent = Intent(context, HomeProfileActivity::class.java)
//
//            // ✅ pass whole object
//            intent.putExtra(HomeProfileActivity.EXTRA_USER, user)
//
//            context.startActivity(intent)
            onUserClick(user)
        }
    }

    override fun getItemCount() = users.size

    fun updateUsers(newUsers: List<UserProfileDto1>) {
        users.clear()
        users.addAll(newUsers)
        notifyDataSetChanged()
    }
}
