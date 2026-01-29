package com.example.start.shared.api
import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance{
   // public const val BASE_URL = "http://softeng.pmf.kg.ac.rs:10000/"
//    public const val BASE_URL = "http://192.168.0.36:5050/"
    public const val BASE_URL = "http://192.168.1.50:5050/"

//    public const val BASE_URL = "http://192.168.1.7:5050/"
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val client by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(appContext))
            .build()
    }

    val api: ApiInterface by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)

    }

}