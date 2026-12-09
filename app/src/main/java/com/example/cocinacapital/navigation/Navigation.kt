package com.example.cocinacapital.navigation

import android.util.Log
import androidx.room.withTransaction
import com.example.cocinacapital.domain.Beneficios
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
import com.example.cocinacapital.data.room.comunaDesdeDireccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val appState = androidx.compose.runtime.saveable.rememberSaveable(saver = AppState.Saver) { AppState() }
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()

    var listaLocales by remember { mutableStateOf<List<LocalEntity>>(emptyList()) }
    var usuarioActual by remember { mutableStateOf<UsuarioEntity?>(null) }
    var listaTickets by remember { mutableStateOf<List<TicketEntity>>(emptyList()) }
    var ticketSeleccionado by remember { mutableStateOf<TicketEntity?>(null) }
    var cargandoSesion by remember { mutableStateOf(true) }

    var catalogoDisponible by remember { mutableStateOf(false) }
    suspend fun leerCatalogo() {
        try {
            listaLocales = com.example.cocinacapital.data.remote.Servicios.catalogo.listar().map { local ->
                val comunaRecibida: String? = local.comuna
                local.copy(comuna = comunaRecibida?.takeIf { it.isNotBlank() } ?: comunaDesdeDireccion(local.direccion))
            }
            catalogoDisponible = true
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Catalogo", "Falló la lectura del catálogo", e)
            catalogoDisponible = false
        }
    }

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

    fun actualizarCuenta(cambiar: suspend (UsuarioEntity) -> UsuarioEntity) {
        val id = usuarioActual?.id ?: return
        scope.launch {
            try {
                val actualizado = db.withTransaction {
                    val activo = db.usuarioDao().obtenerUsuarioActivo()
                    require(activo != null && activo.id == id) { "La sesión ya no está activa." }
                    cambiar(activo).also { db.usuarioDao().actualizarUsuario(it) }
                }
                if (usuarioActual?.id == id) usuarioActual = actualizado
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                android.widget.Toast.makeText(context, e.message, android.widget.Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Log.e("Navigation", "Error al actualizar la cuenta", e)
                android.widget.Toast.makeText(context, "No se pudo actualizar la cuenta.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    suspend fun procesarCompraTicket(local: LocalEntity): Boolean {
        val id = usuarioActual?.id ?: return false
        return try {
            val (usuario, tickets) = db.withTransaction {
                val activo = db.usuarioDao().obtenerUsuarioActivo()
                require(activo?.id == id)
                val compra = Beneficios.comprar(requireNotNull(activo), local)
                db.ticketDao().insertarTicket(compra.second)
                db.usuarioDao().actualizarUsuario(compra.first)
                val historial = if (activo.esAdmin) db.ticketDao().obtenerTodos()
                    else db.ticketDao().obtenerTicketsPorUsuario(id)
                compra.first to historial
            }
            usuarioActual = usuario
            listaTickets = tickets
            ticketSeleccionado = tickets.firstOrNull()
            true
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.widget.Toast.makeText(context, "No se pudo comprar el ticket. Revisa tu saldo.", android.widget.Toast.LENGTH_LONG).show()
            false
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
                    val dtos = if (db.localDao().obtenerTodos().isEmpty()) {
                        RetrofitClient.instance.obtenerCupones()
                    } else emptyList()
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

                    if (userActive != null && navController.currentDestination?.route == "welcome") {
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
                LaunchedEffect(cargandoSesion) { if (!cargandoSesion) leerCatalogo() }
                HomeScreen(
                    catalogoDisponible = catalogoDisponible,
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
                    val cumpleComuna = appState.comunaFiltro == "Todas" ||
                            local.comuna.contains(appState.comunaFiltro, ignoreCase = true) ||
                            appState.comunaFiltro.contains(local.comuna, ignoreCase = true)
                    cumpleComuna && Beneficios.incluir(
                        local.distanciaKm, appState.radioFiltro, local.especialidad, appState.especialidadFiltro
                    )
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
                        actualizarCuenta { activo ->
                            val existente = db.usuarioDao().obtenerUsuarioPorEmail(nuevoEmail.trim())
                            require(existente == null || existente.id == activo.id) {
                                "El correo ya está registrado."
                            }
                            activo.copy(nombre = nuevoNombre.trim(), email = nuevoEmail.trim(), telefono = nuevoTelefono.trim())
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
                        actualizarCuenta { activo ->
                            require(monto > 0 && monto <= Int.MAX_VALUE - activo.saldo) {
                                "El monto de recarga no es válido."
                            }
                            activo.copy(saldo = activo.saldo + monto)
                        }
                    },
                    onHomeClick = { volverAlHome() }
                )
            }

            composable("admin") {
                if (usuarioActual?.esAdmin != true) {
                    LaunchedEffect(cargandoSesion) {
                        if (!cargandoSesion) navController.popBackStack()
                    }
                    return@composable
                }
                LaunchedEffect(Unit) { leerCatalogo() }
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
                    catalogoDisponible = catalogoDisponible,
                    onRefrescar = { leerCatalogo() },
                    onActualizarLocal = { clave, local ->
                        com.example.cocinacapital.data.remote.Servicios.catalogo.actualizar("Bearer $clave", local.id, local)
                        leerCatalogo()
                    },
                    onCrearLocal = { clave, local ->
                        com.example.cocinacapital.data.remote.Servicios.catalogo.crear("Bearer $clave", local)
                        leerCatalogo()
                    },
                    onEliminarLocal = { clave, local ->
                        com.example.cocinacapital.data.remote.Servicios.catalogo.eliminar("Bearer $clave", local.id)
                        leerCatalogo()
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
