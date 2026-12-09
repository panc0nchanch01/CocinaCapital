package com.example.cocinacapital.data.api

import com.google.gson.annotations.SerializedName

data class CuponDto(
    @SerializedName("id") val id: String,
    @SerializedName("plato") val plato: String,
    @SerializedName("descuento") val descuento: Int,
    @SerializedName("precioOriginal") val precioOriginal: Int,
    @SerializedName("precioCupon") val precioCupon: Int,
    @SerializedName("nombreLocal") val nombreLocal: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("comuna") val comuna: String,
    @SerializedName("latitud") val latitud: Double,
    @SerializedName("longitud") val longitud: Double
)