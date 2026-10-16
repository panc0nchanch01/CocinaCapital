package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiendaScreen(
    locales: List<LocalEntity>,
    onHomeClick: () -> Unit,
    onActualizarLocal: (LocalEntity) -> Unit
) {
    var selectedLocalId by remember { mutableStateOf(locales.firstOrNull()?.id ?: 0) }
    val localActual = locales.find { it.id == selectedLocalId } ?: locales.firstOrNull()

    var nombre by remember(localActual) { mutableStateOf(localActual?.nombre ?: "") }
    var especialidad by remember(localActual) { mutableStateOf(localActual?.especialidad ?: "") }
    var direccion by remember(localActual) { mutableStateOf(localActual?.direccion ?: "") }
    var horarioLimite by remember(localActual) { mutableStateOf(localActual?.horarioLimite ?: "Hasta 21:00 hrs") }
    var horaValidaCanje by remember(localActual) { mutableStateOf(localActual?.horaValidaCanje ?: "12:00 - 20:00 hrs") }
    var valorConsumo by remember(localActual) { mutableStateOf(localActual?.valorConsumo?.toString() ?: "35700") }
    var valorConTicket by remember(localActual) { mutableStateOf(localActual?.valorConTicket?.toString() ?: "11900") }
    var beneficioExtra by remember(localActual) { mutableStateOf(localActual?.beneficioExtra ?: "") }

    var mensajeExito by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel de Administración de Tienda", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulOscuro) },
                navigationIcon = {
                    IconButton(onClick = onHomeClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = AzulOscuro)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlancoPuro)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF6FAFC))
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header info
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CelesteChip,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Store, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Modo Comercio / Tienda", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulOscuro)
                        Text("Configura horarios de cierre y validez de canje de tickets.", fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (locales.isNotEmpty()) {
                // Selector de Local si hay varios
                Text("Selecciona tu Local:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AzulOscuro, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    locales.forEach { local ->
                        val selected = local.id == selectedLocalId
                        FilterChip(
                            selected = selected,
                            onClick = { selectedLocalId = local.id },
                            label = { Text(local.nombre) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AzulPrimario,
                                selectedLabelColor = BlancoPuro
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Formulario de Edición de Tienda
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Configuración General", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AzulOscuro)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del Local") },
                        leadingIcon = { Icon(Icons.Default.Restaurant, contentDescription = null, tint = AzulPrimario) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = especialidad,
                        onValueChange = { especialidad = it },
                        label = { Text("Especialidad") },
                        leadingIcon = { Icon(Icons.Default.Fastfood, contentDescription = null, tint = AzulPrimario) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = direccion,
                        onValueChange = { direccion = it },
                        label = { Text("Dirección") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = AzulPrimario) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Horarios y Canje", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AzulOscuro)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = horarioLimite,
                        onValueChange = { horarioLimite = it },
                        label = { Text("Hora de Cierre / Horario Límite") },
                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = AzulPrimario) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Ej: Hasta 22:00 hrs") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = horaValidaCanje,
                        onValueChange = { horaValidaCanje = it },
                        label = { Text("Hora Válida de Canje de Ticket") },
                        leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = AzulPrimario) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Ej: 12:00 - 20:00 hrs") }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Valores y Beneficios", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AzulOscuro)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = valorConsumo,
                            onValueChange = { valorConsumo = it },
                            label = { Text("Valor Consumo ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = valorConTicket,
                            onValueChange = { valorConTicket = it },
                            label = { Text("Valor con Ticket ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = beneficioExtra,
                        onValueChange = { beneficioExtra = it },
                        label = { Text("Beneficio Extra de Cortesía") },
                        leadingIcon = { Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = AzulPrimario) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (mensajeExito) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFD1E7DD),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Text(
                                "¡Configuración de tienda guardada exitosamente!",
                                color = Color(0xFF0F5132),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (localActual != null) {
                                val localActualizado = localActual.copy(
                                    nombre = nombre,
                                    especialidad = especialidad,
                                    direccion = direccion,
                                    horarioLimite = horarioLimite,
                                    horaValidaCanje = horaValidaCanje,
                                    valorConsumo = valorConsumo.toIntOrNull() ?: localActual.valorConsumo,
                                    valorConTicket = valorConTicket.toIntOrNull() ?: localActual.valorConTicket,
                                    beneficioExtra = beneficioExtra
                                )
                                onActualizarLocal(localActualizado)
                                mensajeExito = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar Cambios de Tienda", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
