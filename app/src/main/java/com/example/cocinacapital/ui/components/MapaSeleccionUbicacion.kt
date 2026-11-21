package com.example.cocinacapital.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.utils.OsmdroidHelper
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.infowindow.InfoWindow

@Composable
fun MapaSeleccionUbicacion(
    selectedLat: Double,
    selectedLon: Double,
    radioKm: Double,
    locales: List<LocalEntity> = emptyList(),
    onLocationTap: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    OsmdroidHelper.aplicarTileSource(this, ctx)
                    setMultiTouchControls(true)
                    controller.setZoom(14.0)
                    controller.setCenter(GeoPoint(selectedLat, selectedLon))

                    // Receptor de toques en el mapa para mover el pin seleccionado
                    val mapEventsReceiver = object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            if (p != null) {
                                onLocationTap(p.latitude, p.longitude)
                            }
                            return true
                        }
                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    }
                    overlays.add(MapEventsOverlay(mapEventsReceiver))

                    // Círculo de Radio de Búsqueda (1 a 10 km)
                    val circlePolygon = Polygon(this).apply {
                        points = Polygon.pointsAsCircle(
                            GeoPoint(selectedLat, selectedLon),
                            radioKm * 1000.0
                        )
                        fillColor = AndroidColor.argb(40, 2, 132, 199)
                        strokeColor = AndroidColor.argb(180, 2, 132, 199)
                        strokeWidth = 3f
                        infoWindow = null
                        setOnClickListener { _, _, _ -> false }
                    }
                    overlays.add(circlePolygon)

                    // Marcador de Ubicación Seleccionada (Sin InfoWindow)
                    val mainMarker = Marker(this).apply {
                        position = GeoPoint(selectedLat, selectedLon)
                        title = null
                        snippet = null
                        infoWindow = null
                        setOnMarkerClickListener { _, _ -> true }
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    overlays.add(mainMarker)

                    // Pines de Cupones de la API
                    locales.take(20).forEach { local ->
                        val localMarker = Marker(this).apply {
                            position = GeoPoint(local.lat, local.lon)
                            title = null
                            snippet = null
                            infoWindow = null
                            setOnMarkerClickListener { _, _ -> true }
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        }
                        overlays.add(localMarker)
                    }

                    invalidate()
                }
            },
            update = { mapView ->
                mapView.controller.setCenter(GeoPoint(selectedLat, selectedLon))
                InfoWindow.closeAllInfoWindowsOn(mapView)
                mapView.overlays.clear()

                // Eventos de toque
                val mapEventsReceiver = object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                        if (p != null) {
                            onLocationTap(p.latitude, p.longitude)
                        }
                        return true
                    }
                    override fun longPressHelper(p: GeoPoint?): Boolean = false
                }
                mapView.overlays.add(MapEventsOverlay(mapEventsReceiver))

                // Círculo del Radio
                val circlePolygon = Polygon(mapView).apply {
                    points = Polygon.pointsAsCircle(
                        GeoPoint(selectedLat, selectedLon),
                        radioKm * 1000.0
                    )
                    fillColor = AndroidColor.argb(40, 2, 132, 199)
                    strokeColor = AndroidColor.argb(180, 2, 132, 199)
                    strokeWidth = 3f
                    infoWindow = null
                    setOnClickListener { _, _, _ -> false }
                }
                mapView.overlays.add(circlePolygon)

                // Marcador Principal (Sin InfoWindow)
                val mainMarker = Marker(mapView).apply {
                    position = GeoPoint(selectedLat, selectedLon)
                    title = null
                    snippet = null
                    infoWindow = null
                    setOnMarkerClickListener { _, _ -> true }
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(mainMarker)

                // Cupones de la API
                locales.take(20).forEach { local ->
                    val localMarker = Marker(mapView).apply {
                        position = GeoPoint(local.lat, local.lon)
                        title = null
                        snippet = null
                        infoWindow = null
                        setOnMarkerClickListener { _, _ -> true }
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    mapView.overlays.add(localMarker)
                }

                mapView.invalidate()
            },
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
        )
    }
}