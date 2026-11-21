package com.example.cocinacapital.data.api

import retrofit2.http.GET

interface CuponApiService {
    @GET("cupones")
    suspend fun obtenerCupones(): List<CuponDto>
}