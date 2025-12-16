package com.example.start

import android.content.Context
import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(context: Context) : Interceptor {

    private val session =
        SessionManager(context.applicationContext)

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = session.getToken()
        Log.d("AUTH", "Token is null? ${token == null}")
        Log.d("AUTH", "Token length: ${token?.length ?: 0}")
        val request = if (token != null) {
            Log.d("AUTH", "Added Authorization header")
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

//        Log.d("AUTH", "Request: ${req.method} ${req.url}") orization")}")

        return chain.proceed(request)
    }
}
