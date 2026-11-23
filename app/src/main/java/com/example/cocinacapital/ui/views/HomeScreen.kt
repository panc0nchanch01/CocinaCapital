package com.example.cocinacapital.ui.views

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.cocinacapital.data.AppState
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.GeolocalizacionHelper

@Composable
fun HomeScreen(
    usuario: UsuarioEntity?,
    catalogoDisponible: Boolean,
    appState: AppState,
    locales: List<LocalEntity> = emptyList(),
    onNavigateToFiltro: () -> Unit,
    onNavigateToPromociones: () -> Unit,
    onNavigateToPedidos: () -> Unit,
    onNavigateToPerfil: () -> Unit
) {
    var showLocationDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (locationGranted) {
            GeolocalizacionHelper.obtenerUbicacionActual(
                context = context,
                onExito = { lat, lon, desc ->
                    appState.ubicacionActual = desc
                    GeolocalizacionHelper.evaluarPromocionMasCercanaYNotificar(
                        context = context,
                        locales = locales,
                        userLat = lat,
                        userLon = lon,
                        nombreCiudad = appState.ubicacionActual
                    )
                },
                onError = { _ -> }
            )
        }
    }

    // Solicitar permisos nativos de GPS y Notificaciones automáticamente solo 1 vez al ingresar a la app tras iniciar sesión
    LaunchedEffect(Unit) {
        if (!appState.notificacionEnviada) {
            appState.notificacionEnviada = true
            val permisosAObtener = mutableListOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permisosAObtener.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            permissionLauncher.launch(permisosAObtener.toTypedArray())
        }
    }

    val fondoGradiente = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFD6EBF8),
            Color(0xFFEAF5FC),
            Color(0xFFD0E7F6)
        )
    )

    if (showLocationDialog) {
        LocationDialog(
            currentLocation = appState.ubicacionActual,
            onDismiss = { showLocationDialog = false },
            onConfirm = { nuevaUbicacion ->
                appState.ubicacionActual = nuevaUbicacion
                showLocationDialog = false

                val (lat, lon) = GeolocalizacionHelper.obtenerCoordenadasCiudad(nuevaUbicacion)
                GeolocalizacionHelper.evaluarPromocionMasCercanaYNotificar(
                    context = context,
                    locales = locales,
                    userLat = lat,
                    userLon = lon,
                    nombreCiudad = nuevaUbicacion
                )
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            AppBottomBar(
                currentRoute = "home",
                onNavigateToBusqueda = onNavigateToFiltro,
                onNavigateToPromociones = onNavigateToPromociones,
                onNavigateToMisTickets = onNavigateToPedidos,
                onNavigateToPerfil = onNavigateToPerfil
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(fondoGradiente)
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header / Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.clickable { onNavigateToPerfil() }) {
                        Text(
                            text = "Bienvenido/a",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${usuario?.nombre ?: "Usuario Invitado"} 👋",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = AzulOscuro
                        )
                    }

                    // Geolocalizador Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BlancoPuro,
                        shadowElevation = 2.dp,
                        modifier = Modifier.clickable { showLocationDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = AzulPrimario,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = appState.ubicacionActual,
                                fontSize = 12.sp,
                                color = AzulOscuro,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (!catalogoDisponible) Text("Catálogo sin sincronizar")
                RecetaDelDia()

                // Galería de Imágenes Flotantes
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularDishImage(
                            imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=400&q=80",
                            size = 74.dp
                        )
                        CircularDishImage(
                            imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=400&q=80",
                            size = 88.dp
                        )
                        CircularDishImage(
                            imageUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=400&q=80",
                            size = 74.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularDishImage(
                            imageUrl = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=400&q=80",
                            size = 80.dp
                        )

                        // Logo Oficial
                        CocinaCapitalBrandLogo(logoSize = 52.dp, showText = true)

                        CircularDishImage(
                            imageUrl = "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=400&q=80",
                            size = 80.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botón Circular "Promos"
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(AzulPrimario)
                        .clickable { onNavigateToPromociones() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = BlancoPuro,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Promos",
                            color = BlancoPuro,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun LocationDialog(
    currentLocation: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var locationText by remember { mutableStateOf(currentLocation) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Geolocalizador / Ubicación", fontWeight = FontWeight.Bold, color = AzulOscuro) },
        text = {
            Column {
                Text("Modifica tu ubicación actual para buscar locales cercanos:", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = locationText,
                    onValueChange = { locationText = it },
                    label = { Text("Ciudad / Dirección / Sector") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Accesos rápidos:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AzulPrimario)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(onClick = { locationText = "Viña del Mar, Centro" }, modifier = Modifier.weight(1f)) {
                        Text("Viña del Mar", fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = { locationText = "Valparaíso" }, modifier = Modifier.weight(1f)) {
                        Text("Valparaíso", fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = { locationText = "Concón" }, modifier = Modifier.weight(1f)) {
                        Text("Concón", fontSize = 10.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (locationText.isNotBlank()) onConfirm(locationText) },
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
            ) {
                Text("Aplicar Ubicación")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun CircularDishImage(
    imageUrl: String,
    size: androidx.compose.ui.unit.Dp
) {
    Surface(
        shape = CircleShape,
        shadowElevation = 4.dp,
        modifier = Modifier
            .size(size)
            .border(3.dp, BlancoPuro, CircleShape)
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}
