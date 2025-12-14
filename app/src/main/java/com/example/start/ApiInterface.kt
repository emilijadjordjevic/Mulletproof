package com.example.start
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Path

interface ApiInterface {
    @Headers("Content-Type: application/json")
    @POST("api/auth/start-registration")
    fun startRegistration(

        @Body emailRequest: EmailRequest

    ): Call<VerifyResponse>


    @POST("api/auth/set-password")
    fun setPassword(@Body req: LoginDto): Call<JwtResponse>


    @POST("api/auth/complete-profile")
    fun completeProfile(@Body dto: CompleteProfileDto): Call<VerifyResponse>

    @GET("api/faculty/by-email")
    fun getUniversityAndFaculty(@Query("email") email: String): Call<UniversityFacultyDto>

    @GET("/api/faculty/{facultyId}/programs")
    fun getStudyPrograms(
        @Path("facultyId") facultyId: String
    ): Call<List<StudyProgramDto>>

    @GET("/api/faculty/programs/{studyProgramId}/years")
    fun getStudyYearsByProgram(
        @Path("studyProgramId") studyProgramId: String
    ): Call<List<StudyYearDto>>


    @POST("api/auth/login")
    fun login(@Body req: LoginDto): Call<VerifyResponse>

    @GET("api/options/by-category/{categoryId}")
    suspend fun getOptionsByCategory(
        @Path("categoryId") categoryId: Int
    ): List<OptionDto>


}