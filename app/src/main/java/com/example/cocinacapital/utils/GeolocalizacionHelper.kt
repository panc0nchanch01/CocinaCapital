package com.example.cocinacapital.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.example.cocinacapital.data.room.LocalEntity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlin.math.roundToInt

object GeolocalizacionHelper {

    // Coordenadas predeterminadas por ciudad
    const val VINA_LAT = -33.0245
    const val VINA_LON = -71.5518
    const val VALPO_LAT = -33.0472
    const val VALPO_LON = -71.6127
    const val CONCON_LAT = -32.9248
    const val CONCON_LON = -71.5173

    fun tienePermisosUbicacion(context: Context): Boolean {
        val fineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineLocation || coarseLocation
    }

    fun obtenerCoordenadasCiudad(ciudad: String): Pair<Double, Double> {
        return when {
            ciudad.contains("Valparaíso", ignoreCase = true) -> Pair(VALPO_LAT, VALPO_LON)
            ciudad.contains("Concón", ignoreCase = true) -> Pair(CONCON_LAT, CONCON_LON)
            else -> Pair(VINA_LAT, VINA_LON)
        }
    }

    fun obtenerUbicacionActual(
        context: Context,
        onExito: (Double, Double, String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!tienePermisosUbicacion(context)) {
            onError("Se requieren permisos de ubicación para utilizar el GPS.")
            return
        }

        try {
            val fusedLocationClient: FusedLocationProviderClient =
                LocationServices.getFusedLocationProviderClient(context)

            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        onExito(
                            location.latitude,
                            location.longitude,
                            "GPS Detectado (${location.latitude.roundTo(4)}, ${location.longitude.roundTo(4)})"
                        )
                    } else {
                        onExito(VINA_LAT, VINA_LON, "Viña del Mar, Centro")
                    }
                }
                .addOnFailureListener {
                    onExito(VINA_LAT, VINA_LON, "Viña del Mar, Centro")
                }
        } catch (e: SecurityException) {
            onError("Error de seguridad al acceder a la ubicación: ${e.localizedMessage}")
        }
    }

    fun calcularDistanciaEnKm(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val resultados = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, resultados)
        val metros = resultados[0]
        val km = metros / 1000.0
        return (km * 10).roundToInt() / 10.0
    }

    fun evaluarPromocionMasCercanaYNotificar(
        context: Context,
        locales: List<LocalEntity>,
        userLat: Double = VINA_LAT,
        userLon: Double = VINA_LON,
        nombreCiudad: String = "Viña del Mar"
    ): LocalEntity? {
        if (locales.isEmpty()) return null

        // Calcular matemáticamente la distancia real de cada local a las coordenadas actuales (userLat, userLon)
        // ignorando cualquier dato estático previo.
        val localMasCercano = locales.minByOrNull { local ->
            calcularDistanciaEnKm(userLat, userLon, local.lat, local.lon)
        } ?: return null

        val distanciaRealCalculada = calcularDistanciaEnKm(userLat, userLon, localMasCercano.lat, localMasCercano.lon)
        val ahorro = localMasCercano.valorConsumo - localMasCercano.valorConTicket

        // Enviar notificación a la barra de tareas con la distancia real calculada y la zona seleccionada
        NotificacionHelper.enviarNotificacionPromocionZona(
            context = context,
            zona = nombreCiudad,
            localNombre = localMasCercano.nombre,
            distanciaKm = distanciaRealCalculada,
            montoAhorro = ahorro
        )

        return localMasCercano
    }

    private fun Double.roundTo(decimals: Int): Double {
        var multiplier = 1.0
        repeat(decimals) { multiplier *= 10 }
        return kotlin.math.round(this * multiplier) / multiplier
    }
}
