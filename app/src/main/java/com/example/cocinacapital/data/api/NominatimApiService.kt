package com.example.cocinacapital.data.api

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface NominatimApiService {
    @GET("search")
    suspend fun buscarDirecciones(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("countrycodes") countrycodes: String = "cl",
        @Query("limit") limit: Int = 5,
        @Query("addressdetails") addressdetails: Int = 1,
        @Header("User-Agent") userAgent: String = "CocinaCapitalApp/1.0"
    ): List<NominatimPlaceDto>

    @GET("reverse")
    suspend fun geocodificacionInversa(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("format") format: String = "json",
        @Query("addressdetails") addressdetails: Int = 1,
        @Header("User-Agent") userAgent: String = "CocinaCapitalApp/1.0"
    ): NominatimPlaceDto
}