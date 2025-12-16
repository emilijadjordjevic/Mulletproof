package com.example.start

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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
