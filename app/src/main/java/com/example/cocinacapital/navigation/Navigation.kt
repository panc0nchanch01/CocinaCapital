package com.example.cocinacapital.navigation

import android.util.Log
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import com.example.cocinacapital.data.api.RetrofitClient
import com.example.cocinacapital.data.mapper.CuponMapper
import com.example.cocinacapital.data.room.*
import com.example.cocinacapital.ui.theme.AzulFondo
import com.example.cocinacapital.ui.theme.AzulPrimario
import com.example.cocinacapital.ui.views.*
import com.example.cocinacapital.utils.GeolocalizacionHelper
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
    var ticketSeleccionado by remember { mutableStateOf<TicketEntity?>(null) }
    var cargandoSesion by remember { mutableStateOf(true) }

    fun cargarDatosUsuarioYTickets(userId: Int) {
        scope.launch(Dispatchers.IO) {
            try {
                val userActive = db.usuarioDao().obtenerUsuarioActivo()
                val tickets = if (userActive?.esAdmin == true) {
                    db.ticketDao().obtenerTodos() // Administrador visualiza el historial global
                } else {
                    db.ticketDao().obtenerTicketsPorUsuario(userId)
                }
                withContext(Dispatchers.Main) {
                    listaTickets = tickets
                    if (ticketSeleccionado == null) {
                        ticketSeleccionado = tickets.firstOrNull()
                    }
                }
            } catch (e: Exception) {
                Log.e("Navigation", "Error al cargar tickets: ${e.message}")
            }
        }
    }

    fun procesarCompraTicket(localSeleccionado: LocalEntity) {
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
                val ticketsActualizados = if (usuarioActual?.esAdmin == true) {
                    db.ticketDao().obtenerTodos()
                } else if (userId != 0) {
                    db.ticketDao().obtenerTicketsPorUsuario(userId)
                } else {
                    db.ticketDao().obtenerTodos()
                }

                withContext(Dispatchers.Main) {
                    listaTickets = ticketsActualizados
                    ticketSeleccionado = nuevoTicket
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
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                // Pre-cargar cuenta de administrador en la BD local Room si no existe
                val adminExistente = db.usuarioDao().obtenerUsuarioPorEmail("admin@cocinacapital.cl")
                if (adminExistente == null) {
                    val adminUser = UsuarioEntity(
                        nombre = "Administrador Cocina Capital",
                        email = "admin@cocinacapital.cl",
                        contrasena = "admin123",
                        telefono = "+56 9 8888 9999",
                        ticketsActivos = 0,
                        sesionActiva = false,
                        saldo = 999999,
                        esAdmin = true
                    )
                    db.usuarioDao().insertarUsuario(adminUser)
                }

                // Consumo de API REST de Cupones con Retrofit
                try {
                    val dtos = RetrofitClient.instance.obtenerCupones()
                    if (dtos.isNotEmpty()) {
                        val entidades = dtos.map { dto ->
                            val dist = GeolocalizacionHelper.calcularDistanciaEnKm(
                                appState.userLat, appState.userLon, dto.latitud, dto.longitud
                            )
                            CuponMapper.toLocalEntity(dto, dist)
                        }
                        db.localDao().insertarTodos(entidades)
                    }
                } catch (apiError: Exception) {
                    Log.e("Navigation", "API REST de cupones no disponible. Utilizando datos locales de Room: ${apiError.message}")
                }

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
                                beneficioExtra = "Torta de regalo para 10 personas incluida",
                                lat = -33.0232,
                                lon = -71.5512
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
                                beneficioExtra = "Copa de espumante de bienvenida para la mesa",
                                lat = -33.0115,
                                lon = -71.5501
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
                                beneficioExtra = "Papas rústicas con queso cheddar adicionales",
                                lat = -33.0198,
                                lon = -71.5535
                            ),
                            LocalEntity(
                                nombre = "Sabor Peruano Criollo",
                                especialidad = "Comida Peruana",
                                direccion = "Plaza Sotomayor 150, Valparaíso",
                                distanciaKm = 8.5,
                                valorConsumo = 31000,
                                valorConTicket = 15500,
                                calificacion = 4.8,
                                resenas = 510,
                                imagenUrl = "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=800&q=80",
                                ranking = "4°",
                                horarioLimite = "Hasta 22:00 hrs",
                                beneficioExtra = "Pisco Sour tradicional de cortesía",
                                lat = -33.0368,
                                lon = -71.6285
                            ),
                            LocalEntity(
                                nombre = "Sushi Zen & Nikkei",
                                especialidad = "Comida Japonesa",
                                direccion = "Av. Borgoño 1200, Concón",
                                distanciaKm = 12.0,
                                valorConsumo = 34000,
                                valorConTicket = 17000,
                                calificacion = 4.9,
                                resenas = 420,
                                imagenUrl = "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?auto=format&fit=crop&w=800&q=80",
                                ranking = "5°",
                                horarioLimite = "Hasta 23:00 hrs",
                                beneficioExtra = "Cocktail de bienvenida de la casa",
                                lat = -32.9351,
                                lon = -71.5212
                            )
                        )
                    )
                    listaLocales = db.localDao().obtenerTodos()
                } else {
                    listaLocales = existentes
                }

                val userActive = db.usuarioDao().obtenerUsuarioActivo()
                val userTickets = if (userActive?.esAdmin == true) {
                    db.ticketDao().obtenerTodos()
                } else if (userActive != null) {
                    db.ticketDao().obtenerTicketsPorUsuario(userActive.id)
                } else {
                    emptyList()
                }

                withContext(Dispatchers.Main) {
                    usuarioActual = userActive
                    listaTickets = userTickets
                    ticketSeleccionado = userTickets.firstOrNull()
                    cargandoSesion = false

                    if (userActive != null) {
                        val destino = if (userActive.esAdmin) "perfil" else "home"
                        navController.navigate(destino) {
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
            enterTransition = { slideInHorizontally(initialOffsetX = { 300 }) + fadeIn(animationSpec = tween(300)) },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -300 }) + fadeOut(animationSpec = tween(300)) },
            popEnterTransition = { slideInHorizontally(initialOffsetX = { -300 }) + fadeIn(animationSpec = tween(300)) },
            popExitTransition = { slideOutHorizontally(targetOffsetX = { 300 }) + fadeOut(animationSpec = tween(300)) }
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
                        val destino = if (usuarioAutenticado.esAdmin) "perfil" else "home"
                        navController.navigate(destino) {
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
                    locales = listaLocales,
                    onNavigateToFiltro = { navController.navigate("filtro") },
                    onNavigateToPromociones = { navController.navigate("promociones") },
                    onNavigateToPedidos = { navController.navigate("mis_tickets") },
                    onNavigateToPerfil = { navController.navigate("perfil") }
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
                val userLat = appState.userLat
                val userLon = appState.userLon
                val filtrados = listaLocales.map { local ->
                    val distReal = GeolocalizacionHelper.calcularDistanciaEnKm(userLat, userLon, local.lat, local.lon)
                    local.copy(distanciaKm = distReal)
                }.filter { local ->
                    val dentroRadio = local.distanciaKm <= appState.radioFiltro
                    val cumpleComuna = appState.comunaFiltro == "Todas" ||
                            local.comuna.contains(appState.comunaFiltro, ignoreCase = true) ||
                            appState.comunaFiltro.contains(local.comuna, ignoreCase = true)
                    val cumpleEspecialidad = appState.especialidadFiltro.isBlank() ||
                            local.especialidad.contains(appState.especialidadFiltro, ignoreCase = true) ||
                            appState.especialidadFiltro.contains(local.especialidad, ignoreCase = true)
                    dentroRadio && cumpleComuna && cumpleEspecialidad
                }
                .sortedBy { local -> local.distanciaKm }
                .take(20) // REGLA DE LÍMITES: Máximo 20 cupones por zona/búsqueda

                LocalesScreen(
                    locales = filtrados,
                    usuarioActual = usuarioActual,
                    appState = appState,
                    onHomeClick = { volverAlHome() },
                    onComprarTicket = { localSeleccionado ->
                        procesarCompraTicket(localSeleccionado)
                    }
                )
            }

            composable("promociones") {
                PromocionesScreen(
                    locales = listaLocales,
                    usuarioActual = usuarioActual,
                    appState = appState,
                    onHomeClick = { volverAlHome() },
                    onComprarPromo = { localSeleccionado ->
                        procesarCompraTicket(localSeleccionado)
                    }
                )
            }

            composable("mis_tickets") {
                MisTicketsScreen(
                    tickets = listaTickets,
                    usuarioActual = usuarioActual,
                    onHomeClick = { volverAlHome() },
                    onSelectTicket = { ticket ->
                        ticketSeleccionado = ticket
                        navController.navigate("canjear")
                    }
                )
            }

            composable("canjear") {
                CanjearScreen(
                    ticket = ticketSeleccionado ?: listaTickets.firstOrNull(),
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
                                    saldo = usuarioActual?.saldo ?: 50000,
                                    esAdmin = usuarioActual?.esAdmin ?: false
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
                                    ticketSeleccionado = null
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
                    onIrAPedidos = { navController.navigate("mis_tickets") },
                    onIrAAdmin = {
                        navController.navigate("admin")
                    },
                    onRecargarSaldo = { monto ->
                        usuarioActual?.let { u ->
                            val actualizado = u.copy(saldo = u.saldo + monto)
                            scope.launch(Dispatchers.IO) {
                                try {
                                    db.usuarioDao().actualizarUsuario(actualizado)
                                    withContext(Dispatchers.Main) {
                                        usuarioActual = actualizado
                                    }
                                } catch (e: Exception) {
                                    Log.e("Navigation", "Error al recargar saldo: ${e.message}")
                                }
                            }
                        }
                    },
                    onHomeClick = { volverAlHome() }
                )
            }

            composable("admin") {
                AdminScreen(
                    usuarioActual = usuarioActual,
                    locales = listaLocales,
                    onHomeClick = { volverAlHome() },
                    onCerrarSesion = {
                        scope.launch(Dispatchers.IO) {
                            try {
                                db.usuarioDao().cerrarTodasLasSesiones()
                                withContext(Dispatchers.Main) {
                                    usuarioActual = null
                                    listaTickets = emptyList()
                                    ticketSeleccionado = null
                                    navController.navigate("welcome") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al cerrar sesión: ${e.message}")
                            }
                        }
                    },
                    onActualizarLocal = { localModificado ->
                        scope.launch(Dispatchers.IO) {
                            try {
                                db.localDao().actualizarLocal(localModificado)
                                val actualizados = db.localDao().obtenerTodos()
                                withContext(Dispatchers.Main) {
                                    listaLocales = actualizados
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al actualizar local: ${e.message}")
                            }
                        }
                    },
                    onCrearLocal = { nuevoLocal ->
                        scope.launch(Dispatchers.IO) {
                            try {
                                db.localDao().insertar(nuevoLocal)
                                val actualizados = db.localDao().obtenerTodos()
                                withContext(Dispatchers.Main) {
                                    listaLocales = actualizados
                                }
                            } catch (e: Exception) {
                                Log.e("Navigation", "Error al crear local: ${e.message}")
                            }
                        }
                    }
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
