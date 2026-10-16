package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun LocalesScreen(
    locales: List<LocalEntity>,
    onHomeClick: () -> Unit,
    onComprarTicket: (LocalEntity) -> Unit
) {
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

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CelesteChip
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Viña del Mar", fontSize = 11.sp, color = AzulOscuro, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEBF5FA),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Familiar · 7-10 p. · Pizza y Pastas · Radio 5 km", fontSize = 12.sp, color = AzulOscuro, fontWeight = FontWeight.SemiBold)
                            Text("📅 Mar 29 Dic · 20:00", fontSize = 11.sp, color = Color.Gray)
                        }
                        Icon(Icons.Default.Edit, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(18.dp))
                    }
                }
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
            Text(
                "💧 ${locales.size} propuestas a medida para ti",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AzulOscuro,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(locales) { local ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            // Cabecera con Imagen de comida y Ranking
                            Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                                AsyncImage(
                                    model = local.imagenUrl.ifBlank { "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=800&q=80" },
                                    contentDescription = local.nombre,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                // Filtro oscurecido para legibilidad
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.35f))
                                )
                                // Chip Ranking 1°
                                Surface(
                                    color = AzulPrimario,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(12.dp).align(Alignment.TopStart)
                                ) {
                                    Text(local.ranking, color = BlancoPuro, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                                // Chip Categoría
                                Surface(
                                    color = Color.Black.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(12.dp).align(Alignment.TopEnd)
                                ) {
                                    Text(local.especialidad, color = BlancoPuro, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                                // Título sobre la foto
                                Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                                    Text(local.nombre, color = BlancoPuro, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = NaranjaAcento, modifier = Modifier.size(14.dp))
                                        Text(" ${local.calificacion} (${local.resenas}) · a ${local.distanciaKm} km", color = BlancoPuro, fontSize = 12.sp)
                                    }
                                }
                            }

                            // Cuerpo de información
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(local.direccion, fontSize = 12.sp, color = Color.Gray)
                                    Surface(
                                        color = Color(0xFFFFFBEB),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(local.horarioLimite, color = Color(0xFFB45309), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Beneficios incluidos
                                Surface(
                                    color = Color(0xFFF0FDF4),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = VerdeDescuento, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(local.beneficioExtra, fontSize = 12.sp, color = AzulOscuro)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Precios y Ahorro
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
                                            Text("$${local.valorConsumo}", textDecoration = TextDecoration.LineThrough, fontSize = 12.sp, color = Color.Gray)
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
                                                    Text("TICKET APP", color = BlancoPuro, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Compra por", fontSize = 12.sp, color = AzulOscuro)
                                            }
                                            Text("$${local.valorConTicket}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AzulOscuro)
                                        }
                                        Text(
                                            "🎉 Ahorras $${local.valorConsumo - local.valorConTicket}",
                                            color = VerdeDescuento,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.align(Alignment.End).padding(top = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Botón principal de compra
                                Button(
                                    onClick = { onComprarTicket(local) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                                ) {
                                    Text("Ver Detalle y Comprar Ticket →", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}