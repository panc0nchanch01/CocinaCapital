package com.example.cocinacapital.data.remote

import com.example.cocinacapital.BuildConfig
import com.example.cocinacapital.data.room.LocalEntity
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface CatalogoApi {
    @GET("api/locales") suspend fun listar(): List<LocalEntity>
    @POST("api/locales") suspend fun crear(@Header("Authorization") auth: String, @Body local: LocalEntity)
    @PUT("api/locales/{id}") suspend fun actualizar(@Header("Authorization") auth: String, @Path("id") id: Int, @Body local: LocalEntity)
    @DELETE("api/locales/{id}") suspend fun eliminar(@Header("Authorization") auth: String, @Path("id") id: Int)
}

object Servicios {
    private fun cliente(url: String) = Retrofit.Builder().baseUrl(url)
        .addConverterFactory(GsonConverterFactory.create()).build()

    val catalogo by lazy { cliente(BuildConfig.CATALOGO_URL).create(CatalogoApi::class.java) }
}
