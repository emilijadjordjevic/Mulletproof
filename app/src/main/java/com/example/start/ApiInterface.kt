package com.example.start
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiInterface {
    @Headers("Content-Type: application/json")
    @POST("api/auth/start-registration")

    fun startRegistration(

        @Body emailRequest: EmailRequest

    ): Call<VerifyResponse>


}