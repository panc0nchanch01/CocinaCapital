package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.ui.theme.*

@Composable
fun MisTicketsScreen(
    locales: List<LocalEntity>,
    onHomeClick: () -> Unit,
    onNavigateToFiltro: () -> Unit,
    onNavigateToMisTickets: () -> Unit,
    onNavigateToCanjear: () -> Unit,
    onNavigateToBeneficios: () -> Unit,
    onNavigateToPerfil: () -> Unit,
    onComprarTicket: (LocalEntity) -> Unit
) {
    // Tomamos las 4 propuestas ordenadas por distancia de la base de datos local
    val ticketsSugeridos = locales.sortedBy { it.distanciaKm }.take(4)

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BlancoPuro)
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
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CelesteChip)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Inicio", tint = AzulOscuro)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Wallet, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("MIS TICKETS", fontWeight = FontWeight.Black, fontSize = 14.sp, color = AzulOscuro)
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CelesteChip
                    ) {
                        Text("📍 4 por distancia", fontSize = 11.sp, color = AzulPrimario, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = BlancoPuro) {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToFiltro,
                    icon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    label = { Text("Buscar") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = onNavigateToMisTickets,
                    icon = { Icon(Icons.Default.Wallet, contentDescription = "Mis Tickets") },
                    label = { Text("Mis Tickets") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToCanjear,
                    icon = {
                        Surface(
                            shape = CircleShape,
                            color = AzulPrimario,
                            modifier = Modifier.size(44.dp),
                            shadowElevation = 4.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.ConfirmationNumber, contentDescription = "Canjear", tint = BlancoPuro, modifier = Modifier.size(22.dp))
                            }
                        }
                    },
                    label = { Text("Canjear") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToBeneficios,
                    icon = { Icon(Icons.Default.Star, contentDescription = "Beneficios") },
                    label = { Text("Beneficios") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToPerfil,
                    icon = { Icon(Icons.Default.Menu, contentDescription = "Más") },
                    label = { Text("Más") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7FAFC))
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEFF6FF),
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocalActivity, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Sugerencias de Tickets Cercanos", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AzulOscuro)
                        Text("4 propuestas ordenadas por distancia para acceder rápido si estás apurado.", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            if (ticketsSugeridos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay tickets disponibles en la base de datos.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(ticketsSugeridos) { local ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Box(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                                    AsyncImage(
                                        model = local.imagenUrl.ifBlank { "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=800&q=80" },
                                        contentDescription = local.nombre,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.35f))
                                    )
                                    Surface(
                                        color = AzulPrimario,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.padding(10.dp).align(Alignment.TopStart)
                                    ) {
                                        Text("${local.distanciaKm} km", color = BlancoPuro, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                                        Text(local.nombre, color = BlancoPuro, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(local.direccion, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                                    }
                                }

                                Column(modifier = Modifier.padding(14.dp)) {
                                    Surface(
                                        color = Color(0xFFF0FDF4),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = VerdeDescuento, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(local.beneficioExtra, fontSize = 12.sp, color = AzulOscuro, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Normal: $${local.valorConsumo}", fontSize = 11.sp, color = Color.Gray, textDecoration = TextDecoration.LineThrough)
                                            Text("Ticket: $${local.valorConTicket}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = AzulPrimario)
                                        }

                                        Button(
                                            onClick = { onComprarTicket(local) },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                                        ) {
                                            Text("Comprar Ticket ⚡", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
