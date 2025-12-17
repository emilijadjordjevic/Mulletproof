package com.example.start.home.homepage

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.start.R
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.storage.SessionManager
import com.example.start.shared.data_classes.dtos.UserProfileDto
import de.hdodenhof.circleimageview.CircleImageView
import retrofit2.Call
import retrofit2.Response
import retrofit2.Callback

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var recyclerView: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = SessionManager(requireContext()).getUserId()

        if (userId == null) {
            Log.e("HomeFragment", "User not logged in")
            return
        }

        recyclerView = view.findViewById(R.id.usersRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())



        // Get current user
        RetrofitInstance.api.getUserById(userId)
            .enqueue(object : Callback<UserProfileDto> {
                override fun onResponse(
                    call: Call<UserProfileDto>,
                    response: Response<UserProfileDto>
                ) {
                    if (response.isSuccessful) {
                        val currentUser = response.body() ?: return

                        val headerLayout = view.findViewById<LinearLayout>(R.id.headerLayout)
                        val profileImage = headerLayout.findViewById<CircleImageView>(R.id.profileImage)
                        val usernameText = headerLayout.findViewById<TextView>(R.id.usernameText)
                        usernameText.text = currentUser.firstName

                        val profileImageUrl = "http://192.168.1.50:5050${currentUser.profileImageUrl}"

//                        Log.d("Imggg", profileImageUrl)

                        Glide.with(requireContext())
                            .load(profileImageUrl)
                            .into(profileImage)


                        val city = currentUser.city
                        val universityId = currentUser.universityId

                        // Step 2: Get filtered users using city/universityId
                        RetrofitInstance.api.getFilteredUsers(userId, city, universityId)
                            .enqueue(object : Callback<List<UserProfileDto>> {
                                override fun onResponse(
                                    call: Call<List<UserProfileDto>>,
                                    response: Response<List<UserProfileDto>>
                                ) {
                                    if (response.isSuccessful) {
                                        val users = response.body() ?: emptyList()
                                        recyclerView.adapter = UserAdapter(users)
                                    } else {
                                        Log.e("APIHOME", "Error: ${response.code()}")
                                    }
                                }

                                override fun onFailure(call: Call<List<UserProfileDto>>, t: Throwable) {
                                    Log.e("APIHOME", "Failed to load filtered users", t)
                                }
                            })

                    } else {
                        Log.e("CurrentUser", "Error: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<UserProfileDto>, t: Throwable) {
                    Log.e("CurrentUser", "Failed to load user", t)
                }
            })
    }

}
