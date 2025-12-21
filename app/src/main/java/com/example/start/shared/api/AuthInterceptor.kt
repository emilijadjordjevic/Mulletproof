package com.example.start.shared.api

import android.content.Context
import com.example.start.shared.storage.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(context: Context) : Interceptor {

    private val session =
        SessionManager(context.applicationContext)

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = session.getToken()

        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        return chain.proceed(request)
    }
}
