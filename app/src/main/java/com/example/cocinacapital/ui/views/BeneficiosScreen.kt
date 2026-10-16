package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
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
import com.example.cocinacapital.ui.theme.*

@Composable
fun BeneficiosScreen(
    onHomeClick: () -> Unit,
    onNavigateToFiltro: () -> Unit,
    onNavigateToMisTickets: () -> Unit,
    onNavigateToCanjear: () -> Unit,
    onNavigateToBeneficios: () -> Unit,
    onNavigateToPerfil: () -> Unit
) {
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
                        Icon(Icons.Default.Star, contentDescription = null, tint = NaranjaAcento, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("BENEFICIOS", fontWeight = FontWeight.Black, fontSize = 14.sp, color = AzulOscuro)
                    }

                    Box(modifier = Modifier.size(38.dp))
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
                    selected = false,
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
                    selected = true,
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = CelesteChip,
                modifier = Modifier.size(90.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AzulPrimario,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "¡Próximamente!",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulOscuro,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Estamos preparando increíbles beneficios y sorpresas exclusivas para ti. ¡Muy pronto disponibles en Cocina Capital!",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
