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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.ui.theme.*

@Composable
fun LocalesScreen(
    locales: List<LocalEntity>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7FAFC))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AzulOscuro)
            }
            Text("Propuestas a tu medida", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
        }

        if (locales.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay locales para estos filtros.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                                Text(local.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AzulOscuro)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CelesteChip)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(local.especialidad, fontSize = 11.sp, color = AzulPrimario, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = NaranjaAcento, modifier = Modifier.size(16.dp))
                                Text(" ${local.calificacion} (${local.resenas}) · a ${local.distanciaKm} km", fontSize = 12.sp, color = Color.Gray)
                            }
                            Text(local.direccion, fontSize = 12.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Consumo: $${local.valorConsumo}", textDecoration = TextDecoration.LineThrough, fontSize = 12.sp, color = Color.Gray)
                                    Text("TICKET: $${local.valorConTicket}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = AzulOscuro)
                                }
                                Text("Ahorro: $${local.valorConsumo - local.valorConTicket}", color = VerdeDescuento, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}