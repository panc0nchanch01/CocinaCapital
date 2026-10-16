package com.example.cocinacapital.navigation

import android.util.Log
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.data.room.*
import com.example.cocinacapital.ui.theme.AzulFondo
import com.example.cocinacapital.ui.theme.AzulPrimario
import com.example.cocinacapital.ui.views.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val appState = remember { AppState() }
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()

    var listaLocales by remember { mutableStateOf<List<LocalEntity>>(emptyList()) }
    var usuarioActual by remember { mutableStateOf<UsuarioEntity?>(null) }
    var listaTickets by remember { mutableStateOf<List<TicketEntity>>(emptyList()) }
    var cargandoSesion by remember { mutableStateOf(true) }

    fun cargarDatosUsuarioYTickets(userId: Int) {
        scope.launch(Dispatchers.IO) {
            try {
                val tickets = db.ticketDao().obtenerTicketsPorUsuario(userId)
                withContext(Dispatchers.Main) {
                    listaTickets = tickets
                }
            } catch (e: Exception) {
                Log.e("Navigation", "Error al cargar tickets: ${e.message}")
            }
        }
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val existentes = db.localDao().obtenerTodos()
                if (existentes.isEmpty()) {
                    db.localDao().insertarTodos(
                        listOf(
                            LocalEntity(
                                nombre = "Trattoria & Pizzeria IL Gran Capo",
                                especialidad = "Pizza y Pastas",
                                direccion = "Av. Valparaíso 432, Viña del Mar",
                                distanciaKm = 1.8,
                                valorConsumo = 35700,
                                valorConTicket = 11900,
                                calificacion = 4.7,
                                resenas = 1241,
                                imagenUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=800&q=80",
                                ranking = "1°",
                                horarioLimite = "Hasta 21:00 hrs",
                                beneficioExtra = "Torta de regalo para 10 personas incluida"
                            ),
                            LocalEntity(
                                nombre = "Roberta: Osteria Moderna",
                                especialidad = "Comida Italiana",
                                direccion = "7 Norte 540, Viña del Mar",
                                distanciaKm = 2.3,
                                valorConsumo = 28900,
                                valorConTicket = 14500,
                                calificacion = 4.4,
                                resenas = 708,
                                imagenUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=800&q=80",
                                ranking = "2°",
                                horarioLimite = "Hasta 22:30 hrs",
                                beneficioExtra = "Copa de espumante de bienvenida para la mesa"
                            ),
                            LocalEntity(
                                nombre = "Burger & Grill Viña",
                                especialidad = "Carnes & Parrilla",
                                direccion = "1 Poniente 320, Viña del Mar",
                                distanciaKm = 3.1,
                                valorConsumo = 22000,
                                valorConTicket = 10500,
                                calificacion = 4.6,
                                resenas = 530,
                                imagenUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=800&q=80",
                                ranking = "3°",
                                horarioLimite = "Hasta 23:00 hrs",
                                beneficioExtra = "Papas rústicas con queso cheddar adicionales"
                            )
                        )
                    )
                    listaLocales = db.localDao().obtenerTodos()
                } else {
                    listaLocales = existentes
                }

                val userActive = db.usuarioDao().obtenerUsuarioActivo()
                val userTickets = if (userActive != null) {
                    db.ticketDao().obtenerTicketsPorUsuario(userActive.id)
                } else {
                    emptyList()
                }

                withContext(Dispatchers.Main) {
                    usuarioActual = userActive
                    listaTickets = userTickets
                    cargandoSesion = false

                    if (userActive != null) {
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("Navigation", "Error en inicialización de BD: ${e.message}")
                withContext(Dispatchers.Main) {
                    cargandoSesion = false
                }
            }
        }
    }

    fun volverAlHome() {
        navController.navigate("home") {
            popUpTo("home") { inclusive = true }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = "welcome",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable("welcome") {
                WelcomeScreen(
                    onAccederClick = {
                        navController.navigate("auth")
                    }
                )
            }

            composable("auth") {
                AuthScreen(
                    onAuthSuccess = { usuarioAutenticado ->
                        usuarioActual = usuarioAutenticado
                        cargarDatosUsuarioYTickets(usuarioAutenticado.id)
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    },
                    onHomeClick = if (usuarioActual != null) { { volverAlHome() } } else null
                )
            }

            composable("home") {
                HomeScreen(
                    usuario = usuarioActual,
                    onNavigateToFiltro = { navController.navigate("filtro") },
                    onNavigateToCanjear = { navController.navigate("canjear") },
                    onNavigateToPerfil = { navController.navigate("perfil") }
                )
            }

            composable("canjear") {
                CanjearScreen(
                    ticket = listaTickets.firstOrNull(),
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
                        val userId = usuarioActual?.id ?: 0
                        val codigoGenerado = "CC-${(1000..9999).random()}-V"
                        val nuevoTicket = TicketEntity(
                            usuarioId = userId,
                            localNombre = localSeleccionado.nombre,
                            localDireccion = localSeleccionado.direccion,
                            codigoManual = codigoGenerado,
                            montoConsumo = localSeleccionado.valorConsumo,
                            montoTicket = localSeleccionado.valorConTicket
                        )

                        scope.launch(Dispatchers.IO) {
                            try {
                                db.ticketDao().insertarTicket(nuevoTicket)
                                val ticketsActualizados = if (userId != 0) {
                                    db.ticketDao().obtenerTicketsPorUsuario(userId)
                                } else {
                                    db.ticketDao().obtenerTodos()
                                }

                                withContext(Dispatchers.Main) {
                                    listaTickets = ticketsActualizados
                                }

                                usuarioActual?.let { u ->
                                    val actualizado = u.copy(ticketsActivos = ticketsActualizados.size)
                                    db.usuarioDao().actualizarUsuario(actualizado)
                                    withContext(Dispatchers.Main) {
                                        usuarioActual = actualizado
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al comprar ticket: ${e.message}")
                            }
                        }
                        navController.navigate("canjear")
                    }
                )
            }

            composable("perfil") {
                PerfilScreen(
                    usuarioActual = usuarioActual,
                    totalTickets = listaTickets.size,
                    onGuardarUsuario = { nuevoNombre, nuevoEmail, nuevoTelefono ->
                        scope.launch(Dispatchers.IO) {
                            try {
                                val usuarioAGuardar = UsuarioEntity(
                                    id = usuarioActual?.id ?: 0,
                                    nombre = nuevoNombre,
                                    email = nuevoEmail,
                                    contrasena = usuarioActual?.contrasena ?: "",
                                    telefono = nuevoTelefono,
                                    ticketsActivos = listaTickets.size,
                                    sesionActiva = true
                                )
                                db.usuarioDao().insertarUsuario(usuarioAGuardar)
                                withContext(Dispatchers.Main) {
                                    usuarioActual = usuarioAGuardar
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al guardar usuario: ${e.message}")
                            }
                        }
                    },
                    onCerrarSesion = {
                        scope.launch(Dispatchers.IO) {
                            try {
                                db.usuarioDao().cerrarTodasLasSesiones()
                                withContext(Dispatchers.Main) {
                                    usuarioActual = null
                                    listaTickets = emptyList()
                                    navController.navigate("welcome") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al cerrar sesión: ${e.message}")
                            }
                        }
                    },
                    onIrAAuth = {
                        navController.navigate("auth")
                    },
                    onIrACanjear = { navController.navigate("canjear") },
                    onHomeClick = { volverAlHome() }
                )
            }
        }

        if (cargandoSesion) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AzulFondo),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AzulPrimario, modifier = Modifier.size(40.dp))
            }
        }
    }
}
