package com.example.cocinacapital.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.data.room.AppDatabase
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.ui.views.CanjearScreen
import com.example.cocinacapital.ui.views.FiltroScreen
import com.example.cocinacapital.ui.views.HomeScreen
import com.example.cocinacapital.ui.views.LocalesScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val appState = remember { AppState() }
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }

    var listaLocales by remember { mutableStateOf<List<LocalEntity>>(emptyList()) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val existentes = db.localDao().obtenerTodos()
            if (existentes.isEmpty()) {
                db.localDao().insertarTodos(
                    listOf(
                        LocalEntity(
                            nombre = "Trattoria & Pizzeria IL Gran Capo",
                            especialidad = "Comida Italiana",
                            direccion = "Av. Valparaíso 432, Viña del Mar",
                            distanciaKm = 1.8,
                            valorConsumo = 35700,
                            valorConTicket = 11900,
                            calificacion = 4.7,
                            resenas = 1241
                        ),
                        LocalEntity(
                            nombre = "Roberta: Osteria Moderna",
                            especialidad = "Comida Italiana",
                            direccion = "7 Norte 540, Viña del Mar",
                            distanciaKm = 2.3,
                            valorConsumo = 28900,
                            valorConTicket = 14500,
                            calificacion = 4.4,
                            resenas = 708
                        ),
                        LocalEntity(
                            nombre = "Burger & Grill Viña",
                            especialidad = "Carnes & Parrilla",
                            direccion = "1 Poniente 320, Viña del Mar",
                            distanciaKm = 3.1,
                            valorConsumo = 22000,
                            valorConTicket = 10500,
                            calificacion = 4.6,
                            resenas = 530
                        )
                    )
                )
                listaLocales = db.localDao().obtenerTodos()
            } else {
                listaLocales = existentes
            }
        }
    }

    fun volverAlHome() {
        navController.navigate("home") {
            popUpTo("home") { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "home",
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable("home") {
            HomeScreen(
                onNavigateToFiltro = { navController.navigate("filtro") },
                onNavigateToCanjear = { navController.navigate("canjear") }
            )
        }

        composable("canjear") {
            CanjearScreen(
                onHomeClick = { volverAlHome() }
            )
        }

        composable("filtro") {
            FiltroScreen(
                appState = appState,
                onHomeClick = { volverAlHome() },
                onBuscarLocales = { navController.navigate("locales") }
            )
        }

        composable("locales") {
            val filtrados = listaLocales.filter { local ->
                local.distanciaKm <= appState.radioFiltro &&
                        (appState.especialidadFiltro.isBlank() || local.especialidad.contains(appState.especialidadFiltro, ignoreCase = true))
            }

            LocalesScreen(
                locales = filtrados,
                onHomeClick = { volverAlHome() },
                onComprarTicket = { localSeleccionado ->
                    // Lógica para comprar el ticket
                    navController.navigate("canjear")
                }
            )
        }
    }
}