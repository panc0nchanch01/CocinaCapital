package com.example.cocinacapital.data.api

import com.google.gson.annotations.SerializedName

data class NominatimPlaceDto(
    @SerializedName("place_id") val placeId: Long = 0,
    @SerializedName("display_name") val displayName: String = "",
    @SerializedName("lat") val latStr: String = "0.0",
    @SerializedName("lon") val lonStr: String = "0.0",
    @SerializedName("address") val address: NominatimAddressDto? = null
) {
    val lat: Double get() = latStr.toDoubleOrNull() ?: 0.0
    val lon: Double get() = lonStr.toDoubleOrNull() ?: 0.0

    val nombreCorto: String
        get() {
            val addr = address
            if (addr != null) {
                val calle = addr.road ?: addr.pedestrian ?: addr.suburb ?: addr.neighbourhood ?: ""
                val numero = addr.houseNumber ?: ""
                val comuna = addr.city ?: addr.town ?: addr.county ?: ""
                if (calle.isNotBlank()) {
                    val partes = listOf(calle, numero, comuna).filter { it.isNotBlank() }
                    return partes.joinToString(", ")
                }
            }
            return displayName.split(",").take(2).joinToString(",").trim()
        }
}

data class NominatimAddressDto(
    @SerializedName("road") val road: String? = null,
    @SerializedName("pedestrian") val pedestrian: String? = null,
    @SerializedName("house_number") val houseNumber: String? = null,
    @SerializedName("suburb") val suburb: String? = null,
    @SerializedName("neighbourhood") val neighbourhood: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("town") val town: String? = null,
    @SerializedName("county") val county: String? = null
)