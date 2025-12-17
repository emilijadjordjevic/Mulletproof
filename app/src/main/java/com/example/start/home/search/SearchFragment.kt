package com.example.start.home.search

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
import com.example.start.home.homepage.UserAdapter
import com.example.start.shared.data_classes.dtos.UserProfileDto
import de.hdodenhof.circleimageview.CircleImageView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchFragment : Fragment(R.layout.fragment_home) {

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

                    } else {
                        Log.e("CurrentUser", "Error: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<UserProfileDto>, t: Throwable) {
                    Log.e("CurrentUser", "Failed to load user", t)
                }
            })


        RetrofitInstance.api.getUsersExceptMe(userId)
            .enqueue(object : Callback<List<UserProfileDto>> {

                override fun onResponse(
                    call: Call<List<UserProfileDto>>,
                    response: Response<List<UserProfileDto>>
                ) {
                    Log.d("APIHOME", response.body().toString())
                    if (response.isSuccessful) {
                        val users = response.body() ?: emptyList()



                        recyclerView.adapter = UserAdapter(
                            users.map { dto ->
                                UserProfileDto(
                                    id = dto.id.toString(),
                                    firstName = dto.firstName.orEmpty(),
                                    lastName = dto.lastName.orEmpty(),
                                    profileImageUrl = dto.profileImageUrl,
                                    gender = dto.gender,
                                    city = dto.city.orEmpty(),
                                    universityId = dto.universityId?.toString(),
                                    universityName = dto.universityName.orEmpty(),
                                    facultyId = dto.facultyId?.toString(),
                                    facultyName = dto.facultyName.orEmpty(),
                                    studyProgramId = dto.studyProgramId?.toString(),
                                    studyProgramName = dto.studyProgramName.orEmpty(),
                                    studyYearId = dto.studyYearId?.toString(),
                                    studyYearCode = dto.studyYearCode.orEmpty()
                                )
                            }
                        )
                    }
                }

                override fun onFailure(call: Call<List<UserProfileDto>>, t: Throwable) {
                    Log.e("APIHOME", "Failed to load users", t)
                }
            })
    }
}