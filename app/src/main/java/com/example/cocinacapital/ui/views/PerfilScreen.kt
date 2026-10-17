package com.example.cocinacapital.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.theme.*

@Composable
fun PerfilScreen(
    usuarioActual: UsuarioEntity?,
    totalTickets: Int,
    onGuardarUsuario: (String, String, String) -> Unit,
    onCerrarSesion: () -> Unit,
    onIrAAuth: () -> Unit,
    onIrACanjear: () -> Unit,
    onIrAMisTickets: () -> Unit,
    onIrAPedidos: () -> Unit,
    onRecargarSaldo: (Int) -> Unit,
    onHomeClick: () -> Unit,
    onIrAAdmin: (() -> Unit)? = null,
    onNavigateToTiendaAuth: (() -> Unit)? = null
) {
    var editando by remember { mutableStateOf(false) }
    var nombre by remember(usuarioActual) { mutableStateOf(usuarioActual?.nombre ?: "") }
    var email by remember(usuarioActual) { mutableStateOf(usuarioActual?.email ?: "") }
    var telefono by remember(usuarioActual) { mutableStateOf(usuarioActual?.telefono ?: "") }

    var mostrarDialogoRecarga by remember { mutableStateOf(false) }
    var montoRecarga by remember { mutableStateOf("10000") }

    if (mostrarDialogoRecarga) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRecarga = false },
            title = { Text("💳 Recargar Saldo Virtual", fontWeight = FontWeight.Bold, color = AzulOscuro) },
            text = {
                Column {
                    Text("Ingresa el monto a recargar a tu billetera de Cocina Capital:", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = montoRecarga,
                        onValueChange = { montoRecarga = it },
                        label = { Text("Monto ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(onClick = { montoRecarga = "5000" }, modifier = Modifier.weight(1f)) {
                            Text("+$5mil", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { montoRecarga = "10000" }, modifier = Modifier.weight(1f)) {
                            Text("+$10mil", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { montoRecarga = "20000" }, modifier = Modifier.weight(1f)) {
                            Text("+$20mil", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val m = montoRecarga.toIntOrNull() ?: 10000
                        onRecargarSaldo(m)
                        mostrarDialogoRecarga = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                ) {
                    Text("Confirmar Recarga", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRecarga = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BlancoPuro)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onHomeClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CelesteChip)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Inicio", tint = AzulOscuro)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Mi Cuenta", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF6FAFC))
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cabecera con Avatar y Nombre
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(if (usuarioActual != null) AzulPrimario else Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = usuarioActual?.nombre?.take(1)?.uppercase() ?: "U",
                    color = BlancoPuro,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                usuarioActual?.nombre ?: "Invitado / Sin Sesión",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulOscuro
            )
            Text(
                usuarioActual?.email ?: "Inicia sesión para guardar tus datos y vouchers",
                fontSize = 13.sp,
                color = Color.Gray
            )

            if (usuarioActual?.esAdmin == true) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = AzulOscuro,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("ROL: ADMINISTRADOR", color = BlancoPuro, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (usuarioActual == null) {
                // INVITADO: MOSTRAR BOTÓN PARA IR A LOGIN / REGISTRO
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = AzulPrimario,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Inicia Sesión o Regístrate",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = AzulOscuro
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Guarda tus tickets prepagados, tu perfil y accede desde cualquier dispositivo.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = onIrAAuth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Iniciar Sesión / Crear Cuenta", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            } else if (!editando) {
                // VISTA DE USUARIO AUTENTICADO

                // Si es ADMIN, mostrar botón de Panel de Administración
                if (usuarioActual.esAdmin && onIrAAdmin != null) {
                    Button(
                        onClick = onIrAAdmin,
                        colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = BlancoPuro)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("⚙️ Panel de Administración (Gestión)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Tarjeta de Billetera Virtual y Saldo
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = AzulPrimario),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Saldo Disponible Billetera", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                                Text("$${usuarioActual.saldo}", color = BlancoPuro, fontSize = 24.sp, fontWeight = FontWeight.Black)
                            }
                            Button(
                                onClick = { mostrarDialogoRecarga = true },
                                colors = ButtonDefaults.buttonColors(containerColor = BlancoPuro),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("+ Recargar", color = AzulOscuro, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.2f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onIrAMisTickets() },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("$totalTickets Vouchers Activos para Canje", color = BlancoPuro, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = BlancoPuro)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Detalles del Usuario
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Información de Contacto", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AzulOscuro)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(usuarioActual.email, fontSize = 14.sp, color = AzulOscuro)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFE2E8F0))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(usuarioActual.telefono.ifBlank { "+56 9 1234 5678" }, fontSize = 14.sp, color = AzulOscuro)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Historial de Pedidos y Compras
                OutlinedButton(
                    onClick = onIrAPedidos,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AzulOscuro)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Historial de Pedidos y Compras", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Un solo botón para editar la información de la cuenta
                OutlinedButton(
                    onClick = { editando = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Editar Información")
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onCerrarSesion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cerrar Sesión", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }

            } else {
                // FORMULARIO DE EDICIÓN
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            "Editar Perfil",
                            fontWeight = FontWeight.Bold,
                            color = AzulOscuro,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre Completo") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Correo Electrónico") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = telefono,
                            onValueChange = { telefono = it },
                            label = { Text("Teléfono (+56 9...)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                if (nombre.isNotBlank() && email.isNotBlank()) {
                                    onGuardarUsuario(nombre, email, telefono)
                                    editando = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Guardar Cambios", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = { editando = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancelar", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
