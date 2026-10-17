package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.GeolocalizacionHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromocionesScreen(
    locales: List<LocalEntity>,
    usuarioActual: UsuarioEntity?,
    appState: AppState,
    onHomeClick: () -> Unit,
    onComprarPromo: (LocalEntity) -> Unit
) {
    var localParaComprar by remember { mutableStateOf<LocalEntity?>(null) }
    var mostrarDialogoExito by remember { mutableStateOf(false) }
    var mostrarDialogoInsuficiente by remember { mutableStateOf(false) }
    var localCompradoNombre by remember { mutableStateOf("") }

    val saldoActual = usuarioActual?.saldo ?: 50000

    // Obtener coordenadas actuales según la ubicación seleccionada (Viña del Mar, Valparaíso o Concón)
    val (userLat, userLon) = remember(appState.ubicacionActual) {
        GeolocalizacionHelper.obtenerCoordenadasCiudad(appState.ubicacionActual)
    }

    // Ordenar locales por cercanía real calculada matemáticamente
    val localesOrdenadosPorCercania = remember(locales, userLat, userLon) {
        locales.sortedBy { local ->
            GeolocalizacionHelper.calcularDistanciaEnKm(userLat, userLon, local.lat, local.lon)
        }
    }

    if (localParaComprar != null) {
        val local = localParaComprar!!
        val tieneSaldo = saldoActual >= local.valorConTicket
        val distanciaReal = GeolocalizacionHelper.calcularDistanciaEnKm(userLat, userLon, local.lat, local.lon)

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
                                Text("$distanciaReal km (${appState.ubicacionActual})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AzulPrimario)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tu Saldo Virtual:", fontSize = 13.sp, color = Color.Gray)
                                Text("$$saldoActual", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Costo de la Promo:", fontSize = 13.sp, color = Color.Gray)
                                Text("$${local.valorConTicket}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ahorro reflejado:", fontSize = 13.sp, color = Color.Gray)
                                Text("$${local.valorConsumo - local.valorConTicket} (50% OFF)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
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
                            localCompradoNombre = local.nombre
                            onComprarPromo(local)
                            localParaComprar = null
                            mostrarDialogoExito = true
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
        AlertDialog(
            onDismissRequest = { mostrarDialogoExito = false },
            title = { Text("🎉 ¡Promoción Adquirida!", fontWeight = FontWeight.Bold, color = VerdeDescuento) },
            text = {
                Text("¡Felicidades! Has adquirido la promo de '$localCompradoNombre'. Se ha descontado de tu saldo virtual y ya se encuentra guardada en tus pedidos y vouchers.", fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoExito = false },
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeDescuento)
                ) {
                    Text("¡Genial, Ver Pedidos!")
                }
            }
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
                items(localesOrdenadosPorCercania) { local ->
                    // Calcular distancia real matemáticamente desde la ubicación actual
                    val distanciaReal = GeolocalizacionHelper.calcularDistanciaEnKm(userLat, userLon, local.lat, local.lon)

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                                AsyncImage(
                                    model = local.imagenUrl.ifBlank { "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=800&q=80" },
                                    contentDescription = local.nombre,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.4f))
                                )
                                Surface(
                                    color = VerdeDescuento,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(12.dp).align(Alignment.TopStart)
                                ) {
                                    Text("50% OFF", color = BlancoPuro, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                                Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                                    Text(local.nombre, color = BlancoPuro, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("📍 ${local.direccion} · a $distanciaReal km", color = BlancoPuro.copy(alpha = 0.95f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                                        Text("$${local.valorConTicket}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = AzulOscuro)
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
