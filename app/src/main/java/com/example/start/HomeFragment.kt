package com.example.start

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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

        // Step 1: Get current user
        RetrofitInstance.api.getUserById(userId)
            .enqueue(object : Callback<UserProfileDto> {
                override fun onResponse(
                    call: Call<UserProfileDto>,
                    response: Response<UserProfileDto>
                ) {
                    if (response.isSuccessful) {
                        val currentUser = response.body() ?: return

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
