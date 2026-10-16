package com.example.cocinacapital.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.data.room.*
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

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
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
                        horarioLimite = "Hasta las 21:00 hrs",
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
                        horarioLimite = "Hasta las 22:30 hrs",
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
                        horarioLimite = "Hasta las 23:00 hrs",
                        beneficioExtra = "Papas rústicas con queso cheddar adicionales"
                    ),
                    LocalEntity(
                        nombre = "Sushi Burger Home",
                        especialidad = "Hamburguesas",
                        direccion = "6 Poniente 150",
                        distanciaKm = 2.8,
                        valorConsumo = 28790,
                        valorConTicket = 20000,
                        calificacion = 4.5,
                        resenas = 334,
                        imagenUrl = "https://lh3.googleusercontent.com/gps-cs-s/ANWiy9Q07Y2puhikmxqcLXkEibI_YvgaLjHodYY3iXdYgc1YbbPgjQnnc0VqyCz9qwjIhe8_gtayhITshgFz5mi6KFTcQO2KkBvbfo8ZIYVldN0JwP__1YPlzx88JNGluEhV57B-01pIfI8TVlVZ=s1360-w1360-h1020",
                        ranking = "2°",
                        horarioLimite = "Hasta las 23:30 hrs",
                        beneficioExtra = "Porción de cheesecake para cada usuario."
                    ),
                    LocalEntity(
                        nombre = "Don Vito e Zanoni",
                        especialidad = "Pastas",
                        direccion = "8 norte 375.",
                        distanciaKm = 1.3,
                        valorConsumo = 80000,
                        valorConTicket = 60000,
                        calificacion = 5.0,
                        resenas = 3700,
                        imagenUrl = "https://lh3.googleusercontent.com/gps-cs-s/ANWiy9Q39-65qcopDbdWUisVH3GC6Ls1Bm0mFN29MxPTE6Lozlnxfm0bJk1VOluGo5CdMHTgXpaBoYLIO_s6V4XuuSovXrb2qGnwegRJOkRWPHkCe7gBi6y9sHro9H0gaO37pPs2EG_UrmxPCUFf=s1360-w1360-h1020",
                        ranking = "1°",
                        horarioLimite = "Hasta las 22:30 hrs.",
                        beneficioExtra = "Porción de pasta gratis para niños."
                    ),
                    LocalEntity(
                        nombre = "La Criolla Sangucheria",
                        especialidad = "Sandwiches",
                        direccion = "5 norte 301",
                        distanciaKm = 0.3,
                        valorConsumo = 10000,
                        valorConTicket = 5000,
                        calificacion = 3.3,
                        resenas = 45,
                        imagenUrl = "https://lh3.googleusercontent.com/grass-cs/AABkmLdA-kgEmEVL4bD7FLyJsPFhCD2VqLKZmnYoUTMjZMPSLfO2YeYak0mcFIFmX9G4JMfJ8-BAXLA7C8bbqpMT1TJWBPywYzSfihAZkWTIT8DFzELo4sd-OfXeLIbujeJeNBCZtE_t=s1360-w1360-h1020",
                        ranking = "3.3",
                        horarioLimite = "Hasta las 23:00 hrs.",
                        beneficioExtra = "Agrandar papas fritas gratis."
                    ),
                    LocalEntity(
                        nombre = "Masamá",
                        especialidad = "Comida italiana",
                        direccion = "Av. Libertad 1168",
                        distanciaKm = 1.7,
                        valorConsumo = 50000,
                        valorConTicket = 30000,
                        calificacion = 4.5,
                        resenas = 2000,
                        imagenUrl = "https://lh3.googleusercontent.com/grass-cs/AABkmLeUTUpHoYBlddqwoGKmeYblnBXPHfDx2rYnCbHqOXDbEA1npJVmAeUREjr2A2t66WYg8GTl-mdZr-sePtPzt9cMtMU9oy1OtMVrID91dARM6IkW7wxPVRe-2gpO9UZzUV2Lh8Kf3A=w289-h312-n-k-no",
                        ranking = "2°",
                        horarioLimite = "Hasta las 23:00 hrs.",
                        beneficioExtra = "Brownie con helado gratis, por pareja."
                    ),
                    LocalEntity(
                        nombre = "Flor de Chile",
                        especialidad = "Comida chilena",
                        direccion = "8 norte 601, esquina 1 poniente",
                        distanciaKm = 0.3,
                        valorConsumo = 30000,
                        valorConTicket = 25000,
                        calificacion = 4.4,
                        resenas = 5600,
                        imagenUrl = "https://lh3.googleusercontent.com/gps-cs-s/ANWiy9Q-tM7dOTfKV-Xc1x6cdm7f7WCgKDi-rep1CkzLB33aAOdg-i6CO2FttoujoQ6vGDJOZgVWpEdiP9Czbfrw9LnBbV3Ztm0lsYnx3OT52dlFnr5NQdBFvX92xwmFwt-PnPgYfF1bJGaupvmQ=s1360-w1360-h1020",
                        ranking = "1°",
                        horarioLimite = "Hasta las 23:00 hrs.",
                        beneficioExtra = "Pisco sour gratis por usuario."
                    ),
                    LocalEntity(
                        nombre = "Mesita Grande",
                        especialidad = "Pastas y pizza",
                        direccion = "Av. San Martín 640",
                        distanciaKm = 0.2,
                        valorConsumo = 20000,
                        valorConTicket = 15000,
                        calificacion = 4.2,
                        resenas = 925,
                        imagenUrl = "https://lh3.googleusercontent.com/gps-cs-s/ANWiy9SNRR6wP4WADbtgugoc_IqissXSqIwWE7stqXZl-kGPRtDyYZt0POVoXCccHknwzhSsQA6j3wIgd39u5TRtTo1Mtf0LioNVnDWf33nYLxhxxnsDFyPfbZzOkkaUmoQ64B9xUp1fUsaiMEtq=s1360-w1360-h1020",
                        ranking = "3°",
                        horarioLimite = "Hasta las 00:00 hrs.",
                        beneficioExtra = "Palitos de ajo queso gratis por mesa."
                    ),
                    LocalEntity(
                        nombre = "Empanadas Memé",
                        especialidad = "Empanadas",
                        direccion = "Pje. San Luis 1084",
                        distanciaKm = 0.9,
                        valorConsumo = 7000,
                        valorConTicket = 6000,
                        calificacion = 4.5,
                        resenas = 66,
                        imagenUrl = "https://lh3.googleusercontent.com/gps-cs-s/ANWiy9TCqd7f1xqb75SwAPlxCGt-Etbw-dK77wxHRO30gvf5RM-1ApNuoozA5_WR2IkaMQ_GfJdEtJG3ZrdY9VfYorlV9WQTyuVlMk82CVgcBkr5tmb6mhlJg9KdtRoEiJfty4O8Ry6cgg=s1360-w1360-h1020",
                        ranking = "1°",
                        horarioLimite = "Hasta las 16:00 hrs.",
                        beneficioExtra = "Bebida gratis junto con la empanada."
                    ),
                    LocalEntity(
                        nombre = "Pau San",
                        especialidad = "Comida china",
                        direccion = "Quinta 122",
                        distanciaKm = 1.0,
                        valorConsumo = 15000,
                        valorConTicket = 10000,
                        calificacion = 4.0,
                        resenas = 706,
                        imagenUrl = "https://lh3.googleusercontent.com/grass-cs/AABkmLd_gp6uUuAZFVfjoI8uZXC0BdZM2dKskkl2QCwrINPCA8255g8fyMwEnaSZup0KhbVhJtdpwpMUVh6I8ysx1kgzu9jLYtswArBVCrJz9ttDvznoke0APVqzGFsNwi9YDQ=s294-w294-h220-n-k-no",
                        ranking = "1°",
                        horarioLimite = "Hasta las 20:00 hrs.",
                        beneficioExtra = "Wantan gratis."
                    ),
                    LocalEntity(
                        nombre = "La Chingana del Barrio",
                        especialidad = "Carnes y parrilla",
                        direccion = "3 Poniente 563",
                        distanciaKm = 2.1,
                        valorConsumo = 30000,
                        valorConTicket = 25000,
                        calificacion = 4.4,
                        resenas = 1614,
                        imagenUrl = "https://lh3.googleusercontent.com/gps-cs-s/ANWiy9SGo6UtcZSCPD3DyyCAy6duPV75il9BEgpElElmMv7FUKtEnARnkFt09IwdZSd_r8DUgUkytBZFy9hCp06eorzLx9n8qCuUasHtkvDylmep6UwNh8mtwEK79GBYpqn_Lmp7PooDB0tS1NJP=s1360-w1360-h1020",
                        ranking = "1°",
                        horarioLimite = "Hasta las 2:30 hrs.",
                        beneficioExtra = "Tres guarniciones gratis por mesa."
                    )
                )
            )
            listaLocales = db.localDao().obtenerTodos()
            usuarioActual = db.usuarioDao().obtenerUsuario()
            listaTickets = db.ticketDao().obtenerTodos()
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
                usuario = usuarioActual,
                onNavigateToFiltro = { navController.navigate("filtro") },
                onNavigateToMisTickets = { navController.navigate("mis_tickets") },
                onNavigateToCanjear = { navController.navigate("canjear") },
                onNavigateToBeneficios = { navController.navigate("beneficios") },
                onNavigateToPerfil = { navController.navigate("perfil") }
            )
        }

        composable("mis_tickets") {
            MisTicketsScreen(
                locales = listaLocales,
                onHomeClick = { volverAlHome() },
                onNavigateToFiltro = { navController.navigate("filtro") },
                onNavigateToMisTickets = { navController.navigate("mis_tickets") },
                onNavigateToCanjear = { navController.navigate("canjear") },
                onNavigateToBeneficios = { navController.navigate("beneficios") },
                onNavigateToPerfil = { navController.navigate("perfil") },
                onComprarTicket = { localSeleccionado ->
                    val codigoGenerado = "CC-${(1000..9999).random()}-V"
                    val nuevoTicket = TicketEntity(
                        localNombre = localSeleccionado.nombre,
                        localDireccion = localSeleccionado.direccion,
                        codigoManual = codigoGenerado,
                        montoConsumo = localSeleccionado.valorConsumo,
                        montoTicket = localSeleccionado.valorConTicket
                    )

                    scope.launch(Dispatchers.IO) {
                        db.ticketDao().insertarTicket(nuevoTicket)
                        listaTickets = db.ticketDao().obtenerTodos()

                        usuarioActual?.let { u ->
                            val actualizado = u.copy(ticketsActivos = listaTickets.size)
                            db.usuarioDao().actualizarUsuario(actualizado)
                            usuarioActual = actualizado
                        }
                    }
                    navController.navigate("canjear")
                }
            )
        }

        composable("beneficios") {
            BeneficiosScreen(
                onHomeClick = { volverAlHome() },
                onNavigateToFiltro = { navController.navigate("filtro") },
                onNavigateToMisTickets = { navController.navigate("mis_tickets") },
                onNavigateToCanjear = { navController.navigate("canjear") },
                onNavigateToBeneficios = { navController.navigate("beneficios") },
                onNavigateToPerfil = { navController.navigate("perfil") }
            )
        }

        composable("canjear") {
            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    listaTickets = db.ticketDao().obtenerTodos()
                }
            }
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
            }.sortedBy { it.distanciaKm }.take(4)

            LocalesScreen(
                locales = filtrados,
                onHomeClick = { volverAlHome() },
                onComprarTicket = { localSeleccionado ->
                    val codigoGenerado = "CC-${(1000..9999).random()}-V"
                    val nuevoTicket = TicketEntity(
                        localNombre = localSeleccionado.nombre,
                        localDireccion = localSeleccionado.direccion,
                        codigoManual = codigoGenerado,
                        montoConsumo = localSeleccionado.valorConsumo,
                        montoTicket = localSeleccionado.valorConTicket
                    )

                    scope.launch(Dispatchers.IO) {
                        db.ticketDao().insertarTicket(nuevoTicket)
                        listaTickets = db.ticketDao().obtenerTodos()

                        usuarioActual?.let { u ->
                            val actualizado = u.copy(ticketsActivos = listaTickets.size)
                            db.usuarioDao().actualizarUsuario(actualizado)
                            usuarioActual = actualizado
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
                        val usuarioAGuardar = UsuarioEntity(
                            id = usuarioActual?.id ?: 0,
                            nombre = nuevoNombre,
                            email = nuevoEmail,
                            telefono = nuevoTelefono,
                            ticketsActivos = listaTickets.size
                        )
                        db.usuarioDao().insertarUsuario(usuarioAGuardar)
                        usuarioActual = usuarioAGuardar
                    }
                },
                onCerrarSesion = {
                    scope.launch(Dispatchers.IO) {
                        db.clearAllTables()
                        listaLocales = emptyList()
                        usuarioActual = null
                        listaTickets = emptyList()
                    }
                    volverAlHome()
                },
                onIrACanjear = { navController.navigate("canjear") },
                onHomeClick = { volverAlHome() }
            )
        }
    }
}