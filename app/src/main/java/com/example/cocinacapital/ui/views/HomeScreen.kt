package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.theme.*

@Composable
fun HomeScreen(
    usuario: UsuarioEntity?,
    onNavigateToFiltro: () -> Unit,
    onNavigateToMisTickets: () -> Unit,
    onNavigateToCanjear: () -> Unit,
    onNavigateToBeneficios: () -> Unit,
    onNavigateToPerfil: () -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = BlancoPuro) {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToFiltro,
                    icon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    label = { Text("Buscar") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToMisTickets,
                    icon = { Icon(Icons.Default.Wallet, contentDescription = "Mis Tickets") },
                    label = { Text("Mis Tickets") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = onNavigateToCanjear,
                    icon = {
                        Surface(
                            shape = CircleShape,
                            color = AzulPrimario,
                            modifier = Modifier.size(46.dp),
                            shadowElevation = 4.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.ConfirmationNumber, contentDescription = "Canjear", tint = BlancoPuro, modifier = Modifier.size(24.dp))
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
                .background(AzulFondo)
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToPerfil() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Bienvenido/a", color = Color.Gray, fontSize = 13.sp)
                    Text("${usuario?.nombre ?: "Usuario Invitado"} 👋", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AzulOscuro)
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BlancoPuro,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Viña del Mar", fontSize = 12.sp, color = AzulOscuro, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = AzulPrimario,
                    modifier = Modifier.size(46.dp)
                )
                Text(
                    "COCINA\nCAPITAL",
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = AzulPrimario,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(AzulPrimario)
                        .clickable { onNavigateToCanjear() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AttachMoney, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(32.dp))
                        Text("Canjear", color = BlancoPuro, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            Button(
                onClick = onNavigateToFiltro,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro)
            ) {
                Icon(Icons.Default.Tune, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Filtrar Locales de Comida", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}