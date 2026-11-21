package com.example.cocinacapital.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://6b0149ba1c637a569e52f3c5.mockapi.io/api/v1/"

    val instance: CuponApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CuponApiService::class.java)
    }
}