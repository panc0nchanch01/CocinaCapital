package com.example.cocinacapital.ui.views

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.cocinacapital.ui.theme.BlancoPuro

@Composable
fun AppBottomBar(
    currentRoute: String,
    onNavigateToBusqueda: () -> Unit,
    onNavigateToPromociones: () -> Unit,
    onNavigateToMisTickets: () -> Unit,
    onNavigateToPerfil: () -> Unit
) {
    NavigationBar(containerColor = BlancoPuro) {
        NavigationBarItem(
            selected = currentRoute == "filtro" || currentRoute == "locales" || currentRoute == "home",
            onClick = onNavigateToBusqueda,
            icon = { Icon(Icons.Default.Search, contentDescription = "Búsqueda") },
            label = { Text("Búsqueda") }
        )
        NavigationBarItem(
            selected = currentRoute == "promociones",
            onClick = onNavigateToPromociones,
            icon = { Icon(Icons.Default.LocalOffer, contentDescription = "Promociones") },
            label = { Text("Promociones") }
        )
        NavigationBarItem(
            selected = currentRoute == "mis_tickets" || currentRoute == "canjear",
            onClick = onNavigateToMisTickets,
            icon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = "Mis Tickets") },
            label = { Text("Mis Tickets") }
        )
        NavigationBarItem(
            selected = currentRoute == "perfil",
            onClick = onNavigateToPerfil,
            icon = { Icon(Icons.Default.Person, contentDescription = "Mi Perfil") },
            label = { Text("Mi Perfil") }
        )
    }
}
