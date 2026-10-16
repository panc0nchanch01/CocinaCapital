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
                if (existentes.size < 12) {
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
                                distanciaKm = 1.1,
                                valorConsumo = 22000,
                                valorConTicket = 10500,
                                calificacion = 4.6,
                                resenas = 530,
                                imagenUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=800&q=80",
                                ranking = "3°",
                                horarioLimite = "Hasta 23:00 hrs",
                                beneficioExtra = "Papas rústicas con queso cheddar adicionales"
                            ),
                            LocalEntity(
                                nombre = "El Gaucho Steakhouse",
                                especialidad = "Carnes & Parrilla",
                                direccion = "3 Norte 410, Viña del Mar",
                                distanciaKm = 2.1,
                                valorConsumo = 34000,
                                valorConTicket = 17000,
                                calificacion = 4.8,
                                resenas = 820,
                                imagenUrl = "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=800&q=80",
                                ranking = "4°",
                                horarioLimite = "Hasta 22:30 hrs",
                                beneficioExtra = "Empanada de pino mendocina de cortesía"
                            ),
                            LocalEntity(
                                nombre = "Sakura Sushi Bar",
                                especialidad = "Comida Asiática",
                                direccion = "2 Poniente 450, Viña del Mar",
                                distanciaKm = 0.9,
                                valorConsumo = 26000,
                                valorConTicket = 13000,
                                calificacion = 4.8,
                                resenas = 920,
                                imagenUrl = "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?auto=format&fit=crop&w=800&q=80",
                                ranking = "5°",
                                horarioLimite = "Hasta 22:00 hrs",
                                beneficioExtra = "Tabla de gyozas de cortesía por la compra"
                            ),
                            LocalEntity(
                                nombre = "Ramen & Wok Ninja",
                                especialidad = "Comida Asiática",
                                direccion = "6 Norte 730, Viña del Mar",
                                distanciaKm = 1.6,
                                valorConsumo = 21000,
                                valorConTicket = 10500,
                                calificacion = 4.7,
                                resenas = 450,
                                imagenUrl = "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?auto=format&fit=crop&w=800&q=80",
                                ranking = "6°",
                                horarioLimite = "Hasta 21:30 hrs",
                                beneficioExtra = "Té verde matcha helado de regalo"
                            ),
                            LocalEntity(
                                nombre = "Green Garden Bistro",
                                especialidad = "Vegana & Saludable",
                                direccion = "5 Norte 620, Viña del Mar",
                                distanciaKm = 1.5,
                                valorConsumo = 19500,
                                valorConTicket = 9700,
                                calificacion = 4.9,
                                resenas = 410,
                                imagenUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=800&q=80",
                                ranking = "7°",
                                horarioLimite = "Hasta 20:30 hrs",
                                beneficioExtra = "Jugo natural orgánico de regalo"
                            ),
                            LocalEntity(
                                nombre = "Vita Bowl & Organic",
                                especialidad = "Vegana & Saludable",
                                direccion = "2 Norte 180, Viña del Mar",
                                distanciaKm = 0.8,
                                valorConsumo = 16000,
                                valorConTicket = 8000,
                                calificacion = 4.8,
                                resenas = 330,
                                imagenUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=800&q=80",
                                ranking = "8°",
                                horarioLimite = "Hasta 20:00 hrs",
                                beneficioExtra = "Porción de hummus con totopos artesanales"
                            ),
                            LocalEntity(
                                nombre = "Mar y Tierra Gourmet",
                                especialidad = "Mariscos & Pescados",
                                direccion = "Av. Perú 800, Viña del Mar",
                                distanciaKm = 2.8,
                                valorConsumo = 38000,
                                valorConTicket = 19000,
                                calificacion = 4.6,
                                resenas = 650,
                                imagenUrl = "https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?auto=format&fit=crop&w=800&q=80",
                                ranking = "9°",
                                horarioLimite = "Hasta 23:00 hrs",
                                beneficioExtra = "Ceviche degustación de cortesía"
                            ),
                            LocalEntity(
                                nombre = "Cevicheria El Ancla",
                                especialidad = "Mariscos & Pescados",
                                direccion = "Av. Marina 150, Viña del Mar",
                                distanciaKm = 1.4,
                                valorConsumo = 32000,
                                valorConTicket = 16000,
                                calificacion = 4.7,
                                resenas = 580,
                                imagenUrl = "https://images.unsplash.com/photo-1559847844-5315695dadae?auto=format&fit=crop&w=800&q=80",
                                ranking = "10°",
                                horarioLimite = "Hasta 22:00 hrs",
                                beneficioExtra = "Copa de vino blanco maridaje incluido"
                            ),
                            LocalEntity(
                                nombre = "Café del Mar & Brunch",
                                especialidad = "Café & Brunch",
                                direccion = "1 Norte 120, Viña del Mar",
                                distanciaKm = 0.5,
                                valorConsumo = 15000,
                                valorConTicket = 7500,
                                calificacion = 4.7,
                                resenas = 830,
                                imagenUrl = "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=800&q=80",
                                ranking = "11°",
                                horarioLimite = "Hasta 19:00 hrs",
                                beneficioExtra = "Muffin gourmet o medialuna a elección"
                            ),
                            LocalEntity(
                                nombre = "Brot & Coffee Roasters",
                                especialidad = "Café & Brunch",
                                direccion = "3 Poniente 220, Viña del Mar",
                                distanciaKm = 0.7,
                                valorConsumo = 14000,
                                valorConTicket = 7000,
                                calificacion = 4.9,
                                resenas = 690,
                                imagenUrl = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=800&q=80",
                                ranking = "12°",
                                horarioLimite = "Hasta 19:30 hrs",
                                beneficioExtra = "Croissant relleno de avellanas gratis"
                            ),
                            LocalEntity(
                                nombre = "Sabor Peruano Criollo",
                                especialidad = "Comida Peruana",
                                direccion = "4 Norte 210, Viña del Mar",
                                distanciaKm = 1.9,
                                valorConsumo = 31000,
                                valorConTicket = 15500,
                                calificacion = 4.8,
                                resenas = 510,
                                imagenUrl = "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=800&q=80",
                                ranking = "13°",
                                horarioLimite = "Hasta 22:00 hrs",
                                beneficioExtra = "Pisco Sour de bienvenida para la mesa"
                            ),
                            LocalEntity(
                                nombre = "Valle Sagrado Cocina Peruana",
                                especialidad = "Comida Peruana",
                                direccion = "8 Norte 330, Viña del Mar",
                                distanciaKm = 2.4,
                                valorConsumo = 29000,
                                valorConTicket = 14500,
                                calificacion = 4.6,
                                resenas = 370,
                                imagenUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?auto=format&fit=crop&w=800&q=80",
                                ranking = "14°",
                                horarioLimite = "Hasta 22:30 hrs",
                                beneficioExtra = "Causa limeña mini de cortesía"
                            ),
                            LocalEntity(
                                nombre = "Urban Fast Food & Wings",
                                especialidad = "Comida Rápida",
                                direccion = "Av. Libertad 950, Viña del Mar",
                                distanciaKm = 1.2,
                                valorConsumo = 18000,
                                valorConTicket = 9000,
                                calificacion = 4.5,
                                resenas = 390,
                                imagenUrl = "https://images.unsplash.com/photo-1561758033-d89a9ad46330?auto=format&fit=crop&w=800&q=80",
                                ranking = "15°",
                                horarioLimite = "Hasta 00:00 hrs",
                                beneficioExtra = "Porción doble de aros de cebolla crocantes"
                            ),
                            LocalEntity(
                                nombre = "Smash Burger Express",
                                especialidad = "Comida Rápida",
                                direccion = "14 Norte 510, Viña del Mar",
                                distanciaKm = 1.8,
                                valorConsumo = 16000,
                                valorConTicket = 8000,
                                calificacion = 4.7,
                                resenas = 610,
                                imagenUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?auto=format&fit=crop&w=800&q=80",
                                ranking = "16°",
                                horarioLimite = "Hasta 01:00 hrs",
                                beneficioExtra = "Nuggets x6 acompañantes gratis"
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
                    appState = appState,
                    onNavigateToFiltro = { navController.navigate("filtro") },
                    onNavigateToPromociones = { navController.navigate("promociones") },
                    onNavigateToPedidos = { navController.navigate("pedidos") },
                    onNavigateToPerfil = { navController.navigate("perfil") }
                )
            }

            composable("promociones") {
                PromocionesScreen(
                    locales = listaLocales,
                    usuarioActual = usuarioActual,
                    onHomeClick = { volverAlHome() },
                    onComprarPromo = { localSeleccionado ->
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
                                    val nuevoSaldo = (u.saldo - localSeleccionado.valorConTicket).coerceAtLeast(0)
                                    val actualizado = u.copy(
                                        ticketsActivos = ticketsActualizados.size,
                                        saldo = nuevoSaldo
                                    )
                                    db.usuarioDao().actualizarUsuario(actualizado)
                                    withContext(Dispatchers.Main) {
                                        usuarioActual = actualizado
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al comprar promo: ${e.message}")
                            }
                        }
                        navController.navigate("pedidos")
                    }
                )
            }

            composable("tienda_auth") {
                TiendaAuthScreen(
                    onLoginSuccess = { navController.navigate("tienda") },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("tienda") {
                TiendaScreen(
                    locales = listaLocales,
                    onHomeClick = { volverAlHome() },
                    onActualizarLocal = { localActualizado ->
                        scope.launch(Dispatchers.IO) {
                            try {
                                db.localDao().actualizarLocal(localActualizado)
                                val localesActualizados = db.localDao().obtenerTodos()
                                withContext(Dispatchers.Main) {
                                    listaLocales = localesActualizados
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al actualizar local: ${e.message}")
                            }
                        }
                    }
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
                    appState.especialidadFiltro.isBlank() ||
                            local.especialidad.contains(appState.especialidadFiltro, ignoreCase = true) ||
                            appState.especialidadFiltro.contains(local.especialidad, ignoreCase = true)
                }
                val resultado = if (filtrados.isNotEmpty()) filtrados else listaLocales

                LocalesScreen(
                    locales = resultado,
                    usuarioActual = usuarioActual,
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
                                    val nuevoSaldo = (u.saldo - localSeleccionado.valorConTicket).coerceAtLeast(0)
                                    val actualizado = u.copy(
                                        ticketsActivos = ticketsActualizados.size,
                                        saldo = nuevoSaldo
                                    )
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

            composable("mis_tickets") {
                MisTicketsScreen(
                    tickets = listaTickets,
                    onHomeClick = { volverAlHome() },
                    onSelectTicket = { _ ->
                        navController.navigate("canjear")
                    }
                )
            }

            composable("pedidos") {
                PedidosScreen(
                    tickets = listaTickets,
                    onHomeClick = { volverAlHome() }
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
                                    sesionActiva = true,
                                    saldo = usuarioActual?.saldo ?: 50000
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
                    onIrAMisTickets = { navController.navigate("mis_tickets") },
                    onIrAPedidos = { navController.navigate("pedidos") },
                    onRecargarSaldo = { montoRecarga ->
                        scope.launch(Dispatchers.IO) {
                            try {
                                usuarioActual?.let { u ->
                                    val nuevoSaldo = u.saldo + montoRecarga
                                    val actualizado = u.copy(saldo = nuevoSaldo)
                                    db.usuarioDao().actualizarUsuario(actualizado)
                                    withContext(Dispatchers.Main) {
                                        usuarioActual = actualizado
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al recargar saldo: ${e.message}")
                            }
                        }
                    },
                    onHomeClick = { volverAlHome() },
                    onNavigateToTiendaAuth = { navController.navigate("tienda_auth") }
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
