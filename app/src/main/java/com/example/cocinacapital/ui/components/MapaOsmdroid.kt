package com.example.cocinacapital.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.OsmdroidHelper
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun MapaOsmdroid(
    userLat: Double,
    userLon: Double,
    locales: List<LocalEntity>,
    onComprarTicket: (LocalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var localSeleccionadoEnMapa by remember { mutableStateOf<LocalEntity?>(null) }

    // Regla de Límites: Máximo 20 cupones en el mapa
    val localesLimites = remember(locales) { locales.take(20) }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    OsmdroidHelper.aplicarTileSource(this, ctx)
                    setMultiTouchControls(true)
                    controller.setZoom(13.5)
                    controller.setCenter(GeoPoint(userLat, userLon))

                    // Marcador de Ubicación del Usuario
                    val markerUsuario = Marker(this).apply {
                        position = GeoPoint(userLat, userLon)
                        title = "📍 Tu Ubicación Actual"
                        snippet = "GPS en tiempo real"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        infoWindow = null
                        setOnMarkerClickListener { _, _ -> true }
                    }
                    overlays.add(markerUsuario)

                    // Marcadores de Locales/Cupones (Máximo 20)
                    localesLimites.forEach { local ->
                        val marker = Marker(this).apply {
                            position = GeoPoint(local.lat, local.lon)
                            title = local.nombre
                            snippet = "${local.especialidad} · $${local.valorConTicket}"
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            infoWindow = null
                            setOnMarkerClickListener { _, _ ->
                                localSeleccionadoEnMapa = local
                                true
                            }
                        }
                        overlays.add(marker)
                    }

                    invalidate()
                }
            },
            update = { mapView ->
                mapView.controller.setCenter(GeoPoint(userLat, userLon))
                mapView.overlays.clear()

                // Marcador de Usuario
                val markerUsuario = Marker(mapView).apply {
                    position = GeoPoint(userLat, userLon)
                    title = "📍 Tu Ubicación Actual"
                    snippet = "GPS en tiempo real"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    infoWindow = null
                    setOnMarkerClickListener { _, _ -> true }
                }
                mapView.overlays.add(markerUsuario)

                // Marcadores de Locales (máx 20)
                localesLimites.forEach { local ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(local.lat, local.lon)
                        title = local.nombre
                        snippet = "${local.especialidad} · $${local.valorConTicket}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        infoWindow = null
                        setOnMarkerClickListener { _, _ ->
                            localSeleccionadoEnMapa = local
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }

                mapView.invalidate()
            },
            modifier = Modifier.fillMaxSize()
        )

        // Banner superior informativo del mapa
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AzulOscuro.copy(alpha = 0.92f),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .fillMaxWidth(0.9f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "🗺️ ${localesLimites.size} marcadores en mapa (máx. 20)",
                    color = BlancoPuro,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Card inferior con el cupón seleccionado en el mapa
        if (localSeleccionadoEnMapa != null) {
            val local = localSeleccionadoEnMapa!!
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = VerdeDescuento,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    local.ranking.ifBlank { "PROMO" },
                                    color = BlancoPuro,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(local.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulOscuro)
                            Text(local.especialidad, fontSize = 13.sp, color = Color.Gray)
                        }

                        IconButton(onClick = { localSeleccionadoEnMapa = null }) {
                            Text("✕", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("📍 ${local.direccion} · a ${local.distanciaKm} km", fontSize = 12.sp, color = AzulPrimario, fontWeight = FontWeight.SemiBold)

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("$${local.valorConsumo}", textDecoration = TextDecoration.LineThrough, fontSize = 12.sp, color = Color.Gray)
                            Text("$${local.valorConTicket}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = VerdeDescuento)
                        }

                        Button(
                            onClick = {
                                onComprarTicket(local)
                                localSeleccionadoEnMapa = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Obtener Ticket QR", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}