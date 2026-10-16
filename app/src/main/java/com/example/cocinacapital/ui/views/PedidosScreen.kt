package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.room.TicketEntity
import com.example.cocinacapital.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    tickets: List<TicketEntity>,
    onHomeClick: () -> Unit
) {
    var ticketSeleccionadoParaQr by remember { mutableStateOf<TicketEntity?>(null) }
    var pestanaSeleccionada by remember { mutableIntStateOf(0) } // 0 = Mis Vouchers Activos, 1 = Historial de Compras

    if (ticketSeleccionadoParaQr != null) {
        val ticket = ticketSeleccionadoParaQr!!
        AlertDialog(
            onDismissRequest = { ticketSeleccionadoParaQr = null },
            title = { Text("Codigo QR de Canje", fontWeight = FontWeight.Bold, color = AzulOscuro) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(ticket.localNombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulPrimario)
                    Text(ticket.localDireccion, fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.size(180.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                tint = AzulOscuro,
                                modifier = Modifier.size(140.dp)
                            )
                            Surface(
                                shape = CircleShape,
                                color = AzulPrimario,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("CODIGO MANUAL", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(ticket.codigoManual, fontSize = 18.sp, fontWeight = FontWeight.Black, color = AzulOscuro)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { ticketSeleccionadoParaQr = null },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                ) {
                    Text("Cerrar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Pedidos y Vouchers", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulOscuro) },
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
            // Selector de pestanas
            TabRow(
                selectedTabIndex = pestanaSeleccionada,
                containerColor = BlancoPuro,
                contentColor = AzulPrimario,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = pestanaSeleccionada == 0,
                    onClick = { pestanaSeleccionada = 0 },
                    text = { Text("Vouchers Activos (${tickets.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = pestanaSeleccionada == 1,
                    onClick = { pestanaSeleccionada = 1 },
                    text = { Text("Historial de Compras", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (pestanaSeleccionada == 0) {
                // PESTANA 0: VOUCHERS ACTIVOS CON BOTON "VER QR"
                if (tickets.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No tienes vouchers activos", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulOscuro)
                            Text("Explora locales o promociones y adquiere tu primer ticket.", color = Color.Gray, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(tickets) { ticket ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = CircleShape,
                                                color = AzulPrimario,
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(22.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(ticket.localNombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulOscuro)
                                                Text(ticket.localDireccion, fontSize = 12.sp, color = Color.Gray)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFF1F5F9),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("CODIGO MANUAL", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                Text(ticket.codigoManual, fontSize = 16.sp, fontWeight = FontWeight.Black, color = AzulOscuro)
                                            }
                                            Text("Valor: $${ticket.montoTicket}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Button(
                                        onClick = { ticketSeleccionadoParaQr = ticket },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                                    ) {
                                        Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("VER QR", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // PESTANA 1: HISTORIAL DE COMPRAS (CADUCADO / COMPLETADO)
                if (tickets.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No hay pedidos registrados", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulOscuro)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(tickets) { ticket ->
                            val esCaducado = ticket.id % 2 != 0

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (esCaducado) Color(0xFFFEE2E2) else Color(0xFFDCFCE7),
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (esCaducado) Icons.Default.TimerOff else Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = if (esCaducado) Color(0xFF991B1B) else Color(0xFF166534),
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ticket.localNombre, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AzulOscuro)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text("Codigo: ${ticket.codigoManual}", fontSize = 11.sp, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Pagado: $${ticket.montoTicket}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (esCaducado) Color(0xFFFEE2E2) else Color(0xFFFEF08A)
                                    ) {
                                        Text(
                                            text = if (esCaducado) "Caducado" else "Completado",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (esCaducado) Color(0xFF991B1B) else Color(0xFF854D0E),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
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
