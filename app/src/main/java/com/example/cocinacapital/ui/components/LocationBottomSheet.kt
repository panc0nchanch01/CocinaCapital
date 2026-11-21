package com.example.cocinacapital.ui.components

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.data.api.NominatimClient
import com.example.cocinacapital.data.api.NominatimPlaceDto
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.GeolocalizacionHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationBottomSheet(
    appState: AppState,
    locales: List<LocalEntity> = emptyList(),
    onDismiss: () -> Unit,
    onConfirmLocation: (Double, Double, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var queryText by remember { mutableStateOf("") }
    var sugerencias by remember { mutableStateOf<List<NominatimPlaceDto>>(emptyList()) }
    var buscando by remember { mutableStateOf(false) }

    var tempLat by remember { mutableDoubleStateOf(appState.userLat) }
    var tempLon by remember { mutableDoubleStateOf(appState.userLon) }
    var tempNombre by remember { mutableStateOf(appState.ubicacionActual) }

    // Debounce de 400ms para autocompletado con la API Nominatim
    LaunchedEffect(queryText) {
        if (queryText.trim().length >= 3) {
            buscando = true
            delay(400L)
            try {
                val resultados = NominatimClient.instance.buscarDirecciones(query = queryText.trim())
                sugerencias = resultados
            } catch (e: Exception) {
                Log.e("LocationBottomSheet", "Error en autocompletado Nominatim: ${e.message}")
                sugerencias = emptyList()
            } finally {
                buscando = false
            }
        } else {
            sugerencias = emptyList()
            buscando = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BlancoPuro,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header del Modal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tu ubicación", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.clip(CircleShape).background(CelesteChip)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = AzulOscuro)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buscador redondeado estilo PedidosYa / Uber Eats
            OutlinedTextField(
                value = queryText,
                onValueChange = { queryText = it },
                placeholder = { Text("Ingresa tu dirección, calle o sector...", fontSize = 13.sp, color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AzulPrimario) },
                trailingIcon = {
                    if (queryText.isNotEmpty()) {
                        IconButton(onClick = { queryText = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar text", tint = Color.Gray)
                        }
                    } else if (buscando) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AzulPrimario, strokeWidth = 2.dp)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AzulPrimario,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedContainerColor = Color(0xFFF8FAFC),
                    unfocusedContainerColor = Color(0xFFF8FAFC)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Lista desplegable de Autocompletado Nominatim
            AnimatedVisibility(visible = sugerencias.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BlancoPuro,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 12.dp)
                        .heightIn(max = 200.dp)
                ) {
                    LazyColumn(modifier = Modifier.padding(8.dp)) {
                        items(sugerencias) { place ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        tempLat = place.lat
                                        tempLon = place.lon
                                        tempNombre = place.nombreCorto
                                        queryText = ""
                                        sugerencias = emptyList()
                                    }
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        place.nombreCorto,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = AzulOscuro,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        place.displayName,
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fila Clicable "Ubicación actual"
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF0F9FF),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        GeolocalizacionHelper.obtenerUbicacionActual(
                            context = context,
                            onExito = { lat, lon, desc ->
                                tempLat = lat
                                tempLon = lon
                                tempNombre = desc

                                // Geocodificación inversa para nombre real de la calle/comuna
                                scope.launch {
                                    try {
                                        val rev = NominatimClient.instance.geocodificacionInversa(lat, lon)
                                        if (rev.nombreCorto.isNotBlank()) {
                                            tempNombre = rev.nombreCorto
                                        }
                                    } catch (e: Exception) {
                                        Log.e("LocationBottomSheet", "Error en geocodificación inversa: ${e.message}")
                                    }
                                }
                            },
                            onError = { _ -> }
                        )
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AzulPrimario),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(20.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text("Ubicación actual", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AzulOscuro)
                        Text("Usar la ubicación de tu dispositivo", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Chips Rápidos de Comuna (LazyRow, maxLines = 1)
            Text("Accesos Rápidos por Comuna:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
            Spacer(modifier = Modifier.height(6.dp))

            val comunas = listOf(
                Triple("Viña del Mar", -33.0153, -71.5500),
                Triple("Valparaíso", -33.0458, -71.6225),
                Triple("Concón", -32.9248, -71.5186)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(comunas) { (nombreComuna, lat, lon) ->
                    val selected = tempNombre.contains(nombreComuna, ignoreCase = true)
                    SuggestionChip(
                        onClick = {
                            tempLat = lat
                            tempLon = lon
                            tempNombre = "$nombreComuna, Centro"
                        },
                        label = {
                            Text(
                                nombreComuna,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = {
                            Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (selected) AzulPrimario else CelesteChip,
                            labelColor = if (selected) BlancoPuro else AzulOscuro,
                            iconContentColor = if (selected) BlancoPuro else AzulPrimario
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Mapa Interactivo OSMdroid (220.dp con bordes redondeados)
            Text("📍 Ajusta la posición en el mapa:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
            Spacer(modifier = Modifier.height(6.dp))

            MapaSeleccionUbicacion(
                selectedLat = tempLat,
                selectedLon = tempLon,
                radioKm = appState.radioFiltro,
                locales = locales,
                onLocationTap = { newLat, newLon ->
                    tempLat = newLat
                    tempLon = newLon
                    scope.launch {
                        try {
                            val rev = NominatimClient.instance.geocodificacionInversa(newLat, newLon)
                            if (rev.nombreCorto.isNotBlank()) {
                                tempNombre = rev.nombreCorto
                            } else {
                                tempNombre = "Ubicación (${newLat.toString().take(6)}, ${newLon.toString().take(6)})"
                            }
                        } catch (e: Exception) {
                            tempNombre = "Ubicación (${newLat.toString().take(6)}, ${newLon.toString().take(6)})"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Botón Principal Ancho "Confirmar ubicación"
            Button(
                onClick = {
                    onConfirmLocation(tempLat, tempLon, tempNombre)
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirmar ubicación", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}