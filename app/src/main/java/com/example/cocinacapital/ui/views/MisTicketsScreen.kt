package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.room.TicketEntity
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisTicketsScreen(
    tickets: List<TicketEntity>,
    usuarioActual: UsuarioEntity? = null,
    onHomeClick: () -> Unit,
    onSelectTicket: (TicketEntity) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (usuarioActual?.esAdmin == true) "Historial Global de Pedidos" else "Mis Vouchers Disponibles",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulOscuro
                    )
                },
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
            if (usuarioActual?.esAdmin == true) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AzulOscuro,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "👑 VISTA ADMIN: Mostrando todos los pedidos registrados (${tickets.size})",
                            color = BlancoPuro,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (tickets.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No hay pedidos ni tickets registrados aún", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulOscuro)
                        Text("Cuando los usuarios compren tickets, aparecerán listados aquí.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                Text("Vouchers almacenados en Room (${tickets.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(tickets) { ticket ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectTicket(ticket) }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = AzulPrimario,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(24.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ticket.localNombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulOscuro)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(ticket.localDireccion, fontSize = 12.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = Color(0xFFFEF08A),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text("Código: ${ticket.codigoManual}", fontSize = 11.sp, color = Color(0xFF854D0E), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Valor: $${ticket.montoTicket}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VerdeDescuento)
                                    }
                                }

                                Icon(Icons.Default.QrCode2, contentDescription = "Ver QR", tint = AzulPrimario, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
