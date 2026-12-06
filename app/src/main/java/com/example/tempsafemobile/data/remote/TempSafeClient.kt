package com.example.tempsafemobile.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object TempSafeClient {
    private val cookies = SessionCookieJar("tempsafe.app")

    val service: TempSafeService by lazy {
        val client = OkHttpClient.Builder()
            .cookieJar(cookies)
            .connectTimeout(10, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://tempsafe.app/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TempSafeService::class.java)
    }

    fun clearSession() = cookies.clear()
}
