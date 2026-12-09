package com.example.cocinacapital.ui.views

import android.widget.Toast
import kotlinx.coroutines.launch
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    usuarioActual: UsuarioEntity?,
    locales: List<LocalEntity>,
    onHomeClick: () -> Unit,
    onCerrarSesion: () -> Unit,
    catalogoDisponible: Boolean,
    onRefrescar: suspend () -> Unit,
    onActualizarLocal: suspend (String, LocalEntity) -> Unit,
    onCrearLocal: suspend (String, LocalEntity) -> Unit,
    onEliminarLocal: suspend (String, LocalEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Administrar Locales, 1 = Crear Nuevo Local
    var localAEditar by remember { mutableStateOf<LocalEntity?>(null) }
    val context = LocalContext.current

    var clave by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }
    var eliminar by remember { mutableStateOf<LocalEntity?>(null) }
    val scope = rememberCoroutineScope()
    fun guardar(operacion: suspend () -> Unit) {
        if (ocupado) return
        if (clave.isBlank() || !catalogoDisponible) {
            Toast.makeText(context, "Conecta el catálogo e ingresa la clave del servicio", Toast.LENGTH_LONG).show()
            return
        }
        ocupado = true
        scope.launch {
            try {
                operacion()
                Toast.makeText(context, "Cambio guardado en el servidor", Toast.LENGTH_SHORT).show()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(context, "No se pudo confirmar el cambio. Actualiza el catálogo y revisa la clave.", Toast.LENGTH_LONG).show()
            } finally { ocupado = false }
        }
    }

    eliminar?.let { local ->
        AlertDialog(onDismissRequest = { eliminar = null }, title = { Text("¿Eliminar ${local.nombre}?") },
            confirmButton = { TextButton(onClick = { guardar { onEliminarLocal(clave, local); eliminar = null } }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { eliminar = null }) { Text("Cancelar") } })
    }

    // Formularo Crear Nuevo Local
    var nuevoNombre by remember { mutableStateOf("") }
    var nuevaEspecialidad by remember { mutableStateOf("") }
    var nuevaDireccion by remember { mutableStateOf("") }
    var nuevoValorConsumo by remember { mutableStateOf("") }
    var nuevoValorConTicket by remember { mutableStateOf("") }
    var nuevoBeneficioExtra by remember { mutableStateOf("") }
    var nuevoHorario by remember { mutableStateOf("Hasta 23:00 hrs") }
    var nuevaLatitud by remember { mutableStateOf("-33.0245") }
    var nuevaLongitud by remember { mutableStateOf("-71.5518") }
    var nuevaImagenUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=800&q=80") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CocinaCapitalBrandLogo(logoSize = 28.dp, showText = false)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Panel de Administración", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onHomeClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = AzulOscuro)
                    }
                },
                actions = {
                    TextButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Salir", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salir", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                .padding(16.dp)
        ) {
            OutlinedTextField(value = clave, onValueChange = { clave = it }, singleLine = true,
                label = { Text("Clave del servicio de catálogo") }, visualTransformation = PasswordVisualTransformation())
            TextButton(onClick = { scope.launch { onRefrescar() } }, enabled = !ocupado) {
                Text(if (catalogoDisponible) "Actualizar catálogo" else "Sin conexión · Reintentar")
            }
            // Header Administrador
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AzulOscuro,
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AzulPrimario,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(26.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = usuarioActual?.nombre ?: "Administrador Cocina Capital",
                            color = BlancoPuro,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "ROL: ADMINISTRADOR DE LOCALES (${usuarioActual?.email ?: "admin@cocinacapital.cl"})",
                            color = Color(0xFF93C5FD),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Tab Selector: Administrar vs Crear
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = BlancoPuro,
                contentColor = AzulPrimario,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Locales Existentes (${locales.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("+ Crear Nuevo Local", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                // TAB 1: LISTA DE LOCALES CON OPCION EDITAR
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(locales) { local ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(local.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulOscuro)
                                        Text("${local.especialidad} · ${local.direccion}", fontSize = 12.sp, color = Color.Gray)
                                    }

                                    Button(
                                        onClick = { localAEditar = local },
                                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Editar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                TextButton(onClick = { eliminar = local }) { Text("Eliminar local") }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFE2E8F0))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Precio Normal: $${local.valorConsumo}", fontSize = 12.sp, color = Color.Gray)
                                        Text("Precio Ticket: $${local.valorConTicket}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AzulPrimario)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Coordenadas GPS:", fontSize = 11.sp, color = Color.Gray)
                                        Text("${local.lat}, ${local.lon}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    color = Color(0xFFF0FDF4),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("🎁 ${local.beneficioExtra}", fontSize = 11.sp, color = VerdeDescuento, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                                }
                            }
                        }
                    }
                }
            } else {
                // TAB 2: FORMULARIO CREAR NUEVO LOCAL
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("Crear un Nuevo Restaurante/Local", fontWeight = FontWeight.Bold, color = AzulOscuro, fontSize = 16.sp)
                        Text("Sube los datos para publicar inmediatamente en la app.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 12.dp))

                        OutlinedTextField(
                            value = nuevoNombre,
                            onValueChange = { nuevoNombre = it },
                            label = { Text("Nombre del Local") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = nuevaEspecialidad,
                            onValueChange = { nuevaEspecialidad = it },
                            label = { Text("Especialidad (ej: Pizza, Carnes, Marisco)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = nuevaDireccion,
                            onValueChange = { nuevaDireccion = it },
                            label = { Text("Dirección completa") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = nuevoValorConsumo,
                                onValueChange = { nuevoValorConsumo = it },
                                label = { Text("Valor Consumo ($)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = nuevoValorConTicket,
                                onValueChange = { nuevoValorConTicket = it },
                                label = { Text("Precio Ticket ($)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = nuevoBeneficioExtra,
                            onValueChange = { nuevoBeneficioExtra = it },
                            label = { Text("Beneficio Extra / Oferta Regalo") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = nuevaLatitud,
                                onValueChange = { nuevaLatitud = it },
                                label = { Text("Latitud GPS") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = nuevaLongitud,
                                onValueChange = { nuevaLongitud = it },
                                label = { Text("Longitud GPS") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                val consumo = nuevoValorConsumo.toIntOrNull()
                                val ticket = nuevoValorConTicket.toIntOrNull()
                                if (nuevoNombre.isNotBlank() && nuevaEspecialidad.isNotBlank() &&
                                    consumo != null && ticket != null && consumo > 0 && ticket in 1..consumo
                                ) {
                                    val localCreado = LocalEntity(
                                        nombre = nuevoNombre.trim(),
                                        especialidad = nuevaEspecialidad.trim(),
                                        direccion = nuevaDireccion.ifBlank { "Viña del Mar" },
                                        distanciaKm = 1.5,
                                        valorConsumo = consumo,
                                        valorConTicket = ticket,
                                        calificacion = 4.8,
                                        resenas = 100,
                                        imagenUrl = nuevaImagenUrl,
                                        ranking = "${locales.size + 1}°",
                                        horarioLimite = nuevoHorario,
                                        beneficioExtra = nuevoBeneficioExtra.ifBlank { "Descuento especial por Ticket" },
                                        lat = nuevaLatitud.toDoubleOrNull() ?: -33.0245,
                                        lon = nuevaLongitud.toDoubleOrNull() ?: -71.5518
                                    )

                                    guardar {
                                        onCrearLocal(clave, localCreado)
                                        nuevoNombre = ""
                                        nuevaEspecialidad = ""
                                        nuevaDireccion = ""
                                        nuevoValorConsumo = ""
                                        nuevoValorConTicket = ""
                                        nuevoBeneficioExtra = ""
                                        selectedTab = 0
                                    }
                                } else {
                                    Toast.makeText(context, "Completa el nombre y la especialidad. El ticket debe costar entre $1 y el precio de consumo.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.AddBusiness, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar y Publicar Local 🚀", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // DIÁLOGO PARA EDITAR LOCAL
    if (localAEditar != null) {
        val target = localAEditar!!
        var editNombre by remember { mutableStateOf(target.nombre) }
        var editEspecialidad by remember { mutableStateOf(target.especialidad) }
        var editDireccion by remember { mutableStateOf(target.direccion) }
        var editValorConsumo by remember { mutableStateOf(target.valorConsumo.toString()) }
        var editValorConTicket by remember { mutableStateOf(target.valorConTicket.toString()) }
        var editBeneficioExtra by remember { mutableStateOf(target.beneficioExtra) }

        AlertDialog(
            onDismissRequest = { localAEditar = null },
            title = { Text("Editar Local: ${target.nombre}", fontWeight = FontWeight.Bold, color = AzulOscuro) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = editNombre,
                        onValueChange = { editNombre = it },
                        label = { Text("Nombre del Local") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = editEspecialidad,
                        onValueChange = { editEspecialidad = it },
                        label = { Text("Especialidad") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = editDireccion,
                        onValueChange = { editDireccion = it },
                        label = { Text("Dirección") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = editValorConsumo,
                            onValueChange = { editValorConsumo = it },
                            label = { Text("Consumo ($)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editValorConTicket,
                            onValueChange = { editValorConTicket = it },
                            label = { Text("Ticket ($)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = editBeneficioExtra,
                        onValueChange = { editBeneficioExtra = it },
                        label = { Text("Beneficio Extra") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val consumo = editValorConsumo.toIntOrNull()
                        val ticket = editValorConTicket.toIntOrNull()
                        if (editNombre.isBlank() || editEspecialidad.isBlank() || editDireccion.isBlank() ||
                            consumo == null || ticket == null || consumo <= 0 || ticket !in 1..consumo
                        ) {
                            Toast.makeText(context, "Revisa los datos y precios del local.", Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        val localModificado = target.copy(
                            nombre = editNombre,
                            especialidad = editEspecialidad,
                            direccion = editDireccion,
                            valorConsumo = consumo,
                            valorConTicket = ticket,
                            beneficioExtra = editBeneficioExtra
                        )
                        guardar {
                            onActualizarLocal(clave, localModificado)
                            localAEditar = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                ) {
                    Text("Guardar Cambios", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { localAEditar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
