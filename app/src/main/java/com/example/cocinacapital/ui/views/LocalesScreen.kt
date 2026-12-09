package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.data.mapper.CuponMapper
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.components.MapaOsmdroid
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.FormatoUtils

@Composable
fun LocalesScreen(
    locales: List<LocalEntity>,
    usuarioActual: UsuarioEntity?,
    appState: AppState,
    onHomeClick: () -> Unit,
    onComprarTicket: suspend (LocalEntity) -> Boolean
) {
    var categoriaSeleccionada by remember { mutableStateOf("Todas") }
    var modoMapa by remember { mutableStateOf(false) }
    var localParaComprar by remember { mutableStateOf<LocalEntity?>(null) }
    var localRecientementeComprado by remember { mutableStateOf<LocalEntity?>(null) }
    var mostrarDialogoExito by remember { mutableStateOf(false) }
    var mostrarDialogoInsuficiente by remember { mutableStateOf(false) }
    var localCompradoNombre by remember { mutableStateOf("") }

    val categorias = listOf("Todas", "Italiana", "Carnes", "Asiática", "Saludable", "Mariscos", "Café", "Peruana", "Rápida")
    val scope = rememberCoroutineScope()
    var comprando by remember { mutableStateOf(false) }
    val saldoActual = usuarioActual?.saldo ?: 0

    val localesFiltrados = remember(locales, categoriaSeleccionada) {
        locales.filter {
            com.example.cocinacapital.domain.Beneficios.especialidadCoincide(it.especialidad, categoriaSeleccionada)
        }.sortedBy { it.distanciaKm }.take(20)
    }

    if (localParaComprar != null) {
        val local = localParaComprar!!
        val tieneSaldo = saldoActual >= local.valorConTicket

        AlertDialog(
            onDismissRequest = { localParaComprar = null },
            title = { Text("✨ Confirmar Compra de Ticket", fontWeight = FontWeight.Bold, color = AzulOscuro) },
            text = {
                Column {
                    Text("Estás a punto de adquirir tu ticket exclusivo para ${local.nombre}.", fontSize = 14.sp, color = AzulOscuro)
                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tu Saldo Virtual:", fontSize = 13.sp, color = Color.Gray)
                                Text(FormatoUtils.formatearPrecioCLP(saldoActual), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Costo del Ticket:", fontSize = 13.sp, color = Color.Gray)
                                Text(FormatoUtils.formatearPrecioCLP(local.valorConTicket), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    if (tieneSaldo) {
                        Text("🎉 ¡Disfrutarás de un gran descuento y quedará disponible en tus vouchers al instante!", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("⚠️ No tienes saldo suficiente para este ticket. Recarga tu billetera virtual para continuar.", fontSize = 12.sp, color = Color(0xFF991B1B), fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                if (tieneSaldo) {
                    Button(
                        onClick = {
                            localRecientementeComprado = local
                            localCompradoNombre = local.nombre
                            if (!comprando) {
                                comprando = true
                                scope.launch {
                                    try {
                                        mostrarDialogoExito = onComprarTicket(local)
                                        localParaComprar = null
                                    } finally { comprando = false }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                    ) {
                        Text("¡Comprar Ahora!", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            localParaComprar = null
                            mostrarDialogoInsuficiente = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Recargar Saldo")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { localParaComprar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoExito) {
        CompraExitosaDialog(
            local = localRecientementeComprado,
            onDismiss = { mostrarDialogoExito = false }
        )
    }

    if (mostrarDialogoInsuficiente) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoInsuficiente = false },
            title = { Text("⚠️ Saldo Insuficiente", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
            text = {
                Text("Tu saldo virtual actual es de $$saldoActual. Necesitas más fondos para adquirir este ticket.", fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoInsuficiente = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                ) {
                    Text("Entendido")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BlancoPuro)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onHomeClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CelesteChip)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Inicio", tint = AzulOscuro)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("COCINA CAPITAL", fontWeight = FontWeight.Black, fontSize = 13.sp, color = AzulPrimario)
                    }

                    // Virtual Wallet Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFDCFCE7)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFF166534), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(FormatoUtils.formatearPrecioCLP(saldoActual), fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Selector de Modo de Vista (Lista vs Mapa Interactivo)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CelesteChip)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!modoMapa) AzulPrimario else Color.Transparent)
                            .clickable { modoMapa = false }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = if (!modoMapa) BlancoPuro else AzulOscuro, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lista (${localesFiltrados.size})", color = if (!modoMapa) BlancoPuro else AzulOscuro, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (modoMapa) AzulPrimario else Color.Transparent)
                            .clickable { modoMapa = true }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Map, contentDescription = null, tint = if (modoMapa) BlancoPuro else AzulOscuro, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mapa Interactivo", color = if (modoMapa) BlancoPuro else AzulOscuro, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Categorías de Filtro Horizontal
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categorias.forEach { categoria ->
                        val selected = categoria == categoriaSeleccionada
                        FilterChip(
                            selected = selected,
                            onClick = { categoriaSeleccionada = categoria },
                            label = { Text(categoria, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AzulPrimario,
                                selectedLabelColor = BlancoPuro
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7FAFC))
                .padding(innerPadding)
        ) {
            if (modoMapa) {
                // Muestra el mapa interactivo OSMdroid con marcadores para los cupones filtrados (máx 20)
                MapaOsmdroid(
                    userLat = appState.userLat,
                    userLon = appState.userLon,
                    locales = localesFiltrados,
                    onComprarTicket = { localSeleccionado ->
                        localParaComprar = localSeleccionado
                    }
                )
            } else {
                // Vista de Lista con imágenes locales (res/drawable)
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text(
                        "🔥 ${localesFiltrados.size} propuestas encontradas (ordenadas por cercanía, máx 20)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulOscuro,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (localesFiltrados.isEmpty()) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.SearchOff, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(54.dp))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "No se encontraron cupones para esta búsqueda",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = AzulOscuro,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Prueba cambiando de categoría, ampliando la comuna o el radio de distancia.",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Button(
                                    onClick = { categoriaSeleccionada = "Todas" },
                                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Ver Todos los Cupones Disponibles")
                                }
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            itemsIndexed(localesFiltrados) { index, local ->
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Box(modifier = Modifier.fillMaxWidth().height(165.dp)) {
                                            // Carga de fotografías reales de comida usando Coil (AsyncImage) rotadas con seed (índice / id)
                                            val seedVal = if (local.id != 0) local.id else index
                                            val fotoUrl = local.imagenUrl.ifBlank {
                                                CuponMapper.obtenerUrlFotoComida(local.especialidad, local.nombre, seedVal)
                                            }

                                            AsyncImage(
                                                model = fotoUrl,
                                                contentDescription = local.nombre,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )

                                            // Gradiente oscuro suave inferior para resaltar nombre y rating con nitidez
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color.Transparent,
                                                                Color.Black.copy(alpha = 0.82f)
                                                            ),
                                                            startY = 30f
                                                        )
                                                    )
                                            )

                                            Surface(
                                                color = AzulPrimario,
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.padding(12.dp).align(Alignment.TopStart)
                                            ) {
                                                Text(local.ranking, color = BlancoPuro, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                            }

                                            Surface(
                                                color = Color.Black.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.padding(12.dp).align(Alignment.TopEnd)
                                            ) {
                                                Text(local.especialidad, color = BlancoPuro, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }

                                            Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                                                Text(
                                                    local.nombre,
                                                    color = BlancoPuro,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Star, contentDescription = null, tint = NaranjaAcento, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Text(
                                                        " ${local.calificacion} (${local.resenas}) · ${FormatoUtils.formatearDistancia(local.distanciaKm)}",
                                                        color = BlancoPuro,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }

                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Dirección limpia evitando duplicados de comuna
                                                Text(
                                                    "📍 ${FormatoUtils.formatearDireccionLimpia(local.direccion, local.comuna)}",
                                                    fontSize = 12.sp,
                                                    color = Color.Gray,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                                )

                                                // Etiqueta de horario en una sola línea limpia con ícono de reloj
                                                Surface(
                                                    color = Color(0xFFFFFBEB),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(12.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            local.horarioLimite,
                                                            color = Color(0xFFB45309),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Surface(
                                                color = Color(0xFFF0FDF4),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = VerdeDescuento, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(local.beneficioExtra, fontSize = 12.sp, color = AzulOscuro, fontWeight = FontWeight.Medium)
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Precios formateados en pesos chilenos ($5.600, $7.000, Ahorras $1.400)
                                            Surface(
                                                color = Color(0xFFF8FAFC),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text("Valor consumo", fontSize = 12.sp, color = Color.Gray)
                                                        Text(
                                                            FormatoUtils.formatearPrecioCLP(local.valorConsumo),
                                                            textDecoration = TextDecoration.LineThrough,
                                                            fontSize = 12.sp,
                                                            color = Color.Gray
                                                        )
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Surface(
                                                                color = AzulPrimario,
                                                                shape = RoundedCornerShape(4.dp)
                                                            ) {
                                                                Text("CUPÓN PREPAGO", color = BlancoPuro, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                                            }
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("Compra por", fontSize = 12.sp, color = AzulOscuro)
                                                        }
                                                        Text(
                                                            FormatoUtils.formatearPrecioCLP(local.valorConTicket),
                                                            fontSize = 18.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = AzulOscuro
                                                        )
                                                    }

                                                    val ahorroCalculado = (local.valorConsumo - local.valorConTicket).coerceAtLeast(0)
                                                    Text(
                                                        "🎉 Ahorras ${FormatoUtils.formatearPrecioCLP(ahorroCalculado)}",
                                                        color = VerdeDescuento,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.align(Alignment.End).padding(top = 2.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Button(
                                                onClick = { localParaComprar = local },
                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                                            ) {
                                                Text("Obtener Cupón y Generar QR →", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
