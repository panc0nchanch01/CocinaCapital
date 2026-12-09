package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.data.mapper.CuponMapper
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.FormatoUtils
import com.example.cocinacapital.utils.GeolocalizacionHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromocionesScreen(
    locales: List<LocalEntity>,
    usuarioActual: UsuarioEntity?,
    appState: AppState,
    onHomeClick: () -> Unit,
    onComprarPromo: suspend (LocalEntity) -> Boolean
) {
    var localParaComprar by remember { mutableStateOf<LocalEntity?>(null) }
    var localRecientementeComprado by remember { mutableStateOf<LocalEntity?>(null) }
    var mostrarDialogoExito by remember { mutableStateOf(false) }
    var mostrarDialogoInsuficiente by remember { mutableStateOf(false) }
    var localCompradoNombre by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    var comprando by remember { mutableStateOf(false) }
    val saldoActual = usuarioActual?.saldo ?: 0

    val userLat = appState.userLat
    val userLon = appState.userLon

    // Ordenar locales por cercanía real calculada desde las coordenadas del usuario
    val localesOrdenadosPorCercania = remember(locales, userLat, userLon) {
        locales.map { local ->
            val dist = GeolocalizacionHelper.calcularDistanciaEnKm(userLat, userLon, local.lat, local.lon)
            local.copy(distanciaKm = dist)
        }.sortedBy { it.distanciaKm }
    }

    if (localParaComprar != null) {
        val local = localParaComprar!!
        val tieneSaldo = saldoActual >= local.valorConTicket
        val distReal = local.distanciaKm
        val distTextoDialog = if (distReal < 0.1) "A menos de 100 m" else "${String.format(java.util.Locale.US, "%.1f", distReal)} km"

        AlertDialog(
            onDismissRequest = { localParaComprar = null },
            title = { Text("✨ Confirmar Compra de Promoción", fontWeight = FontWeight.Bold, color = AzulOscuro) },
            text = {
                Column {
                    Text("Estás a punto de adquirir tu promoción exclusiva para ${local.nombre}.", fontSize = 14.sp, color = AzulOscuro)
                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Distancia a tu ubicación:", fontSize = 13.sp, color = Color.Gray)
                                Text("$distTextoDialog (${appState.ubicacionActual})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AzulPrimario)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tu Saldo Virtual:", fontSize = 13.sp, color = Color.Gray)
                                Text(FormatoUtils.formatearPrecioCLP(saldoActual), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Costo de la Promo:", fontSize = 13.sp, color = Color.Gray)
                                Text(FormatoUtils.formatearPrecioCLP(local.valorConTicket), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ahorro reflejado:", fontSize = 13.sp, color = Color.Gray)
                                val ahorroPromo = (local.valorConsumo - local.valorConTicket).coerceAtLeast(0)
                                Text(FormatoUtils.formatearPrecioCLP(ahorroPromo), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    if (tieneSaldo) {
                        Text("🎉 ¡Disfrutarás de un gran descuento y quedará disponible en tus pedidos al instante!", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("⚠️ No tienes saldo suficiente para esta promoción. Recarga tu billetera virtual para continuar.", fontSize = 12.sp, color = Color(0xFF991B1B), fontWeight = FontWeight.SemiBold)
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
                                        mostrarDialogoExito = onComprarPromo(local)
                                        localParaComprar = null
                                    } finally { comprando = false }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                    ) {
                        Text("¡Comprar Promoción!", fontWeight = FontWeight.Bold)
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
                Text("Tu saldo virtual actual es de $$saldoActual. Necesitas más fondos para adquirir esta promoción.", fontSize = 14.sp)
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
            TopAppBar(
                title = { Text("Promociones Cercanas a ti", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulOscuro) },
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
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFEF08A),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocalOffer, contentDescription = null, tint = Color(0xFF854D0E), modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("📍 Ordenadas por Cercanía (${appState.ubicacionActual})", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF854D0E))
                        Text("Las distancias se calculan en tiempo real desde tu ubicación seleccionada.", fontSize = 12.sp, color = Color(0xFF713F12))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                itemsIndexed(localesOrdenadosPorCercania.take(5)) { index, local ->
                    val distReal = local.distanciaKm
                    val distTextoCard = FormatoUtils.formatearDistancia(distReal)

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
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

                                // Gradiente oscuro suave inferior para resaltar título y distancia con nitidez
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
                                    color = VerdeDescuento,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(12.dp).align(Alignment.TopStart)
                                ) {
                                    Text("50% OFF", color = BlancoPuro, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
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
                                    Text(
                                        "📍 ${FormatoUtils.formatearDireccionLimpia(local.direccion, local.comuna)} · $distTextoCard",
                                        color = BlancoPuro.copy(alpha = 0.95f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("¿Qué incluye esta promoción?", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AzulOscuro)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(local.beneficioExtra, fontSize = 12.sp, color = Color(0xFF475569))

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Precio Promocional", fontSize = 11.sp, color = Color.Gray)
                                        Text(FormatoUtils.formatearPrecioCLP(local.valorConTicket), fontSize = 18.sp, fontWeight = FontWeight.Black, color = AzulOscuro)
                                    }

                                    Button(
                                        onClick = { localParaComprar = local },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                                    ) {
                                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Adquirir Promo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
