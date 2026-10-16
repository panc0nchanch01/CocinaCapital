package com.example.cocinacapital.ui.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.room.AppDatabase
import com.example.cocinacapital.data.room.UsuarioEntity
import com.example.cocinacapital.ui.theme.*
import com.example.cocinacapital.utils.Validaciones
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AuthScreen(
    onAuthSuccess: (UsuarioEntity) -> Unit,
    onHomeClick: (() -> Unit)? = null
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Iniciar Sesión, 1 = Crear Cuenta

    // Iniciar Sesión State
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    // Registro State
    var regNombre by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regTelefono by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var regError by remember { mutableStateOf<String?>(null) }

    var cargando by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BlancoPuro)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onHomeClick != null) {
                    IconButton(
                        onClick = onHomeClick,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CelesteChip)
                    ) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Ir al Inicio",
                            tint = AzulOscuro,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = if (selectedTab == 0) "Iniciar Sesión" else "Crear Cuenta",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulOscuro
                )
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
            // Header Logo
            Surface(
                color = AzulPrimario,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = BlancoPuro, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("COCINA CAPITAL", fontWeight = FontWeight.Black, fontSize = 18.sp, color = BlancoPuro)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = BlancoPuro,
                contentColor = AzulPrimario,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                        loginError = null
                    },
                    text = {
                        Text(
                            "Iniciar Sesión",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 15.sp
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        regError = null
                    },
                    text = {
                        Text(
                            "Crear Cuenta",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 15.sp
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (selectedTab == 0) {
                // TAB 1: INICIAR SESIÓN
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Bienvenido de nuevo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = AzulOscuro
                        )
                        Text(
                            "Ingresa tus credenciales para acceder a tu cuenta y tus vouchers",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        AnimatedVisibility(visible = loginError != null) {
                            loginError?.let { msg ->
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Text(
                                        text = msg,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = loginEmail,
                            onValueChange = {
                                loginEmail = it
                                loginError = null
                            },
                            label = { Text("Correo Electrónico") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = AzulPrimario) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = {
                                loginPassword = it
                                loginError = null
                            },
                            label = { Text("Contraseña") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AzulPrimario) },
                            trailingIcon = {
                                IconButton(onClick = { loginPasswordVisible = !loginPasswordVisible }) {
                                    Icon(
                                        if (loginPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Mostrar Contraseña"
                                    )
                                }
                            },
                            visualTransformation = if (loginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                val valEmail = Validaciones.validarEmail(loginEmail)
                                val valPass = Validaciones.validarContrasena(loginPassword)

                                if (!valEmail.exitoso) {
                                    loginError = valEmail.mensajeError
                                    return@Button
                                }
                                if (!valPass.exitoso) {
                                    loginError = valPass.mensajeError
                                    return@Button
                                }

                                cargando = true
                                scope.launch(Dispatchers.IO) {
                                    val usuario = db.usuarioDao().login(loginEmail.trim(), loginPassword)
                                    withContext(Dispatchers.Main) {
                                        cargando = false
                                        if (usuario != null) {
                                            // Actualizar sesión activa en BD
                                            scope.launch(Dispatchers.IO) {
                                                db.usuarioDao().cerrarTodasLasSesiones()
                                                val usuarioSesion = usuario.copy(sesionActiva = true)
                                                db.usuarioDao().actualizarUsuario(usuarioSesion)
                                                withContext(Dispatchers.Main) {
                                                    onAuthSuccess(usuarioSesion)
                                                }
                                            }
                                        } else {
                                            loginError = "Correo o contraseña incorrectos. Si no tienes cuenta, crea una en la pestaña 'Crear Cuenta'."
                                        }
                                    }
                                }
                            },
                            enabled = !cargando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (cargando) {
                                CircularProgressIndicator(color = BlancoPuro, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Iniciar Sesión", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            } else {
                // TAB 2: CREAR CUENTA
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Crear una nueva cuenta",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = AzulOscuro
                        )
                        Text(
                            "Registra tus datos para guardar tus compras de tickets y ofertas",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        AnimatedVisibility(visible = regError != null) {
                            regError?.let { msg ->
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Text(
                                        text = msg,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = regNombre,
                            onValueChange = {
                                regNombre = it
                                regError = null
                            },
                            label = { Text("Nombre Completo") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AzulPrimario) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = {
                                regEmail = it
                                regError = null
                            },
                            label = { Text("Correo Electrónico") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = AzulPrimario) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = regTelefono,
                            onValueChange = {
                                regTelefono = it
                                regError = null
                            },
                            label = { Text("Teléfono (+56 9...)") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = AzulPrimario) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = {
                                regPassword = it
                                regError = null
                            },
                            label = { Text("Contraseña") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AzulPrimario) },
                            trailingIcon = {
                                IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                                    Icon(
                                        if (regPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Mostrar Contraseña"
                                    )
                                }
                            },
                            visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = regConfirmPassword,
                            onValueChange = {
                                regConfirmPassword = it
                                regError = null
                            },
                            label = { Text("Confirmar Contraseña") },
                            leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = null, tint = AzulPrimario) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                val valNombre = Validaciones.validarNombre(regNombre)
                                val valEmail = Validaciones.validarEmail(regEmail)
                                val valPass = Validaciones.validarContrasena(regPassword)

                                if (!valNombre.exitoso) {
                                    regError = valNombre.mensajeError
                                    return@Button
                                }
                                if (!valEmail.exitoso) {
                                    regError = valEmail.mensajeError
                                    return@Button
                                }
                                if (!valPass.exitoso) {
                                    regError = valPass.mensajeError
                                    return@Button
                                }
                                if (regPassword != regConfirmPassword) {
                                    regError = "Las contraseñas no coinciden."
                                    return@Button
                                }

                                cargando = true
                                scope.launch(Dispatchers.IO) {
                                    val existente = db.usuarioDao().obtenerUsuarioPorEmail(regEmail.trim())
                                    if (existente != null) {
                                        withContext(Dispatchers.Main) {
                                            cargando = false
                                            regError = "Ya existe una cuenta con este correo electrónico. Intenta iniciar sesión."
                                        }
                                    } else {
                                        db.usuarioDao().cerrarTodasLasSesiones()
                                        val nuevoUsuario = UsuarioEntity(
                                            nombre = regNombre.trim(),
                                            email = regEmail.trim(),
                                            contrasena = regPassword,
                                            telefono = regTelefono.ifBlank { "+56 9 1234 5678" },
                                            ticketsActivos = 0,
                                            sesionActiva = true
                                        )
                                        val generatedId = db.usuarioDao().insertarUsuario(nuevoUsuario)
                                        val usuarioCreado = nuevoUsuario.copy(id = generatedId.toInt())

                                        withContext(Dispatchers.Main) {
                                            cargando = false
                                            onAuthSuccess(usuarioCreado)
                                        }
                                    }
                                }
                            },
                            enabled = !cargando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (cargando) {
                                CircularProgressIndicator(color = BlancoPuro, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Registrar y Guardar Cuenta", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
