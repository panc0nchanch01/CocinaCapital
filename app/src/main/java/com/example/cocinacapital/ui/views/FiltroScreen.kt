package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.Validaciones

@Composable
fun FiltroScreen(
    appState: AppState,
    onHomeClick: () -> Unit,
    onBuscarLocales: () -> Unit
) {
    var radioSeleccionado by remember { mutableStateOf(appState.radioFiltro) }
    var comunaSeleccionada by remember { mutableStateOf(appState.comunaFiltro) }
    var personas by remember { mutableIntStateOf(appState.personasFiltro) }
    var especialidadSeleccionada by remember { mutableStateOf(appState.especialidadFiltro) }

    val serviciosSeleccionados = remember { mutableStateOf(setOf("Calefacción", "Silla de Bebé")) }
    val validacionPersonas = remember(personas) { Validaciones.validarCantidadPersonas(personas) }

    val radios = listOf(1.0 to "1 km", 2.0 to "2 km", 3.0 to "3 km", 5.0 to "5 km", 8.0 to "8 km", 10.0 to "10 km máx.")
    val comunas = listOf("Todas", "Concón", "Viña del Mar", "Valparaíso")
    val especialidades = listOf(
        "Todas",
        "Comida Italiana",
        "Comida Asiática",
        "Carnes & Parrilla",
        "Vegana & Saludable",
        "Mariscos & Pescados",
        "Café & Brunch",
        "Comida Rápida",
        "Comida Peruana"
    )

    val serviciosAdicionales = listOf(
        "Calefacción",
        "Silla de Bebé",
        "Vista al Mar",
        "WiFi Gratis",
        "Terraza Exterior",
        "Estacionamiento",
        "Acceso Silla de Ruedas",
        "Reserva Online"
    )

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BlancoPuro)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CelesteChip)
                ) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = "Ir al Inicio",
                        tint = AzulOscuro,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Búsqueda y Filtros de Comida", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF6FAFC))
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Radio de Búsqueda
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Radio de Búsqueda (Distancia Máxima)", fontWeight = FontWeight.Bold, color = AzulOscuro, fontSize = 16.sp)
                    Text("Filtrará locales cercanos a ${appState.ubicacionActual}", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        radios.forEach { (dist, texto) ->
                            val selected = radioSeleccionado == dist
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) AzulOscuro else CelesteChip)
                                    .clickable { radioSeleccionado = dist }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Text(texto, color = if (selected) BlancoPuro else AzulOscuro, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Selector de Comuna
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Filtro de Comuna (Zona)", fontWeight = FontWeight.Bold, color = AzulOscuro, fontSize = 16.sp)
                    Text("Selecciona una comuna o busca en todas", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        comunas.forEach { com ->
                            val selected = comunaSeleccionada == com
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) AzulPrimario else CelesteChip)
                                    .clickable { comunaSeleccionada = com }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(com, color = if (selected) BlancoPuro else AzulOscuro, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            // Cantidad de Personas
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cantidad de Personas", fontWeight = FontWeight.Bold, color = AzulOscuro, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CelesteChip).padding(10.dp)
                    ) {
                        IconButton(onClick = { if (personas > 1) personas-- }) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = AzulOscuro)
                        }
                        Text("$personas personas", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                        IconButton(onClick = { personas++ }) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = AzulOscuro)
                        }
                    }
                    if (!validacionPersonas.exitoso) {
                        Text(validacionPersonas.mensajeError ?: "", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            // Especialidad Gastronómica
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Especialidad Gastronómica", fontWeight = FontWeight.Bold, color = AzulOscuro, fontSize = 16.sp)
                        if (especialidadSeleccionada.isNotBlank()) {
                            Text(
                                "Limpiar",
                                fontSize = 12.sp,
                                color = AzulPrimario,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { especialidadSeleccionada = "" }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    especialidades.chunked(2).forEach { fila ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            fila.forEach { esp ->
                                val selected = if (esp == "Todas") especialidadSeleccionada.isBlank() else especialidadSeleccionada == esp
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) AzulOscuro else CelesteChip)
                                        .clickable {
                                            especialidadSeleccionada = if (esp == "Todas") "" else esp
                                        }
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        esp,
                                        color = if (selected) BlancoPuro else AzulOscuro,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Servicios Adicionales
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Servicios Adicionales (Opcional)", fontWeight = FontWeight.Bold, color = AzulOscuro, fontSize = 16.sp)
                    Text("Comodidades preferidas para tu grupo", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp))

                    serviciosAdicionales.chunked(2).forEach { fila ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            fila.forEach { servicio ->
                                val seleccionado = serviciosSeleccionados.value.contains(servicio)
                                FilterChip(
                                    selected = seleccionado,
                                    onClick = {
                                        serviciosSeleccionados.value = if (seleccionado) {
                                            serviciosSeleccionados.value - servicio
                                        } else {
                                            serviciosSeleccionados.value + servicio
                                        }
                                    },
                                    label = { Text(servicio, fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AzulPrimario,
                                        selectedLabelColor = BlancoPuro
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (validacionPersonas.exitoso) {
                        appState.radioFiltro = radioSeleccionado
                        appState.comunaFiltro = comunaSeleccionada
                        appState.personasFiltro = personas
                        appState.especialidadFiltro = especialidadSeleccionada
                        onBuscarLocales()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Buscar Propuestas de Comida", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
