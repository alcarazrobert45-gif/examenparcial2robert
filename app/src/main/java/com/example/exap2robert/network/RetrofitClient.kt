// Archivo: network/RetrofitClient.kt
package com.example.exap2robert.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // IMPORTANTE: Reemplaza esta URL con la tuya de webhook.site
    private const val BASE_URL = "https://webhook.site/b916a0f9-b689-4e83-9640-09fa8eb0a027/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ApiService::class.java)
    }
}
