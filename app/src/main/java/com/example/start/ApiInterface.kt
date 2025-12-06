package com.example.start
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiInterface {
    @POST("api/auth/start-registration")

    fun startRegistration(

        @Body emailRequest: EmailRequest

    ): Call<VerifyResponse>


}