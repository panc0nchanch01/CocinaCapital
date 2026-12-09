package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.cocinacapital.data.room.TicketEntity
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.FormatoUtils
import kotlinx.coroutines.delay

@Composable
fun CanjearScreen(
    ticket: TicketEntity?,
    onHomeClick: () -> Unit
) {
    var segundosRestantes by remember { mutableStateOf(45 * 60 + 59) }

    LaunchedEffect(Unit) {
        while (segundosRestantes > 0) {
            delay(1000L)
            segundosRestantes--
        }
    }

    val minutos = segundosRestantes / 60
    val segundos = segundosRestantes % 60
    val tiempoFormateado = String.format("%02d:%02d", minutos, segundos)

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AzulPrimario)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onHomeClick,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Volver al Inicio",
                            tint = BlancoPuro,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "COCINA\nCAPITAL",
                            color = BlancoPuro,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            lineHeight = 13.sp
                        )
                    }

                    Surface(
                        color = if (ticket != null) Color(0xFF14532D) else Color.Gray,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (ticket != null) Color(0xFF22C55E) else Color.LightGray)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (ticket != null) "Activo" else "Sin Ticket", color = BlancoPuro, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            ticket?.localNombre ?: "No tienes tickets comprados aún",
                            color = BlancoPuro,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(ticket?.localDireccion ?: "Busca un local y presiona en Comprar Ticket", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                        if (ticket != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = Color(0xFFFEF08A),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFF854D0E), modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(tiempoFormateado, color = Color(0xFF854D0E), fontWeight = FontWeight.Black, fontSize = 12.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("tiempo restante para canje", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF3F7FA))
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (ticket == null) {
                Spacer(modifier = Modifier.height(40.dp))
                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(70.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("No hay vouchers activos", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulOscuro)
                Text("Filtra un restaurante y adquiere tu primer ticket de canje.", color = Color.Gray, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Muestra este código al local", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulOscuro)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("El cajero escaneará el QR para aplicar el prepago", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)

                        Spacer(modifier = Modifier.height(20.dp))

                        // QR Code Box Placeholder
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF8FAFC),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.size(200.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = null,
                                    tint = AzulOscuro,
                                    modifier = Modifier.size(160.dp)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = AzulPrimario,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("CÓDIGO MANUAL", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(ticket.codigoManual, fontSize = 20.sp, fontWeight = FontWeight.Black, color = AzulOscuro, letterSpacing = 2.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Detalle del Canje", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulOscuro)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Consumo en local:", fontSize = 13.sp, color = Color.Gray)
                            Text(FormatoUtils.formatearPrecioCLP(ticket.montoConsumo), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Monto prepagado (Ticket):", fontSize = 13.sp, color = Color.Gray)
                            Text(FormatoUtils.formatearPrecioCLP(ticket.montoTicket), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
                        }
                    }
                }
            }
        }
    }
}
