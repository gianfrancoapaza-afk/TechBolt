package com.example.techbolt_tecsup.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.techbolt_tecsup.R
import com.example.techbolt_tecsup.data.AuthRepository

@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    authRepo: AuthRepository,
    onOpenSuccess: () -> Unit = {}
) {
    val bgColor = Color(0xFFF8BC69)
    val white = Color.White
    val buttonYellow = Color(0xFFF8BC69)
    val buttonTextColor = Color.Black
    val sen = FontFamily.SansSerif

    var profile by remember { mutableStateOf<com.example.techbolt_tecsup.data.UserProfile?>(null) }
    var loadingProfile by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }

    // dialogs & selection
    var showPinDialog by remember { mutableStateOf(false) }
    var selectedClassroomCode by remember { mutableStateOf<String?>(null) }
    var showSetPinDialog by remember { mutableStateOf(false) }

    // nuevo: para mostrar “Ingreso autorizado”
    var showAuthorizedDialog by remember { mutableStateOf(false) }

    // cargar perfil
    LaunchedEffect(Unit) {
        authRepo.fetchProfile { p ->
            profile = p
            loadingProfile = false
        }
    }

    val aulas = listOf(
        Triple("AULA_201","Lab Desarrollo de Software 201","08:00 - 11:00"),
        Triple("AULA_101","Teoría Mecánica 101","11:00 - 13:00"),
        Triple("AULA_304","Lab Electricidad 304","14:00 - 16:00")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Spacer(Modifier.height(6.dp))

            // --- CARD SUPERIOR ---
            Card(
                shape = RoundedCornerShape(12.dp),
                elevation = 6.dp,
                backgroundColor = white,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Foto con circulo amarillo detrás
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF8BC69)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ingeniero),
                            contentDescription = "Profesor",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {

                        val displayName = profile?.name
                            ?: (authRepo.currentUser()?.displayName ?: "Profesor")

                        Text(
                            text = "Ing $displayName",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontFamily = sen
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "Diseño y Desarrollo de Software",
                            fontSize = 14.sp,
                            color = Color.DarkGray,
                            fontFamily = sen
                        )

                        // ❌ ID eliminado completamente
                    }

                    OutlinedButton(
                        onClick = { showSetPinDialog = true },
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Configurar PIN", fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // --- CARD DE AULAS ---
            Card(
                shape = RoundedCornerShape(12.dp),
                elevation = 6.dp,
                backgroundColor = white,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {

                    Text("Mis Aulas", fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = sen)
                    Spacer(Modifier.height(12.dp))

                    aulas.forEach { (code, title, horario) ->

                        Card(
                            shape = RoundedCornerShape(10.dp),
                            elevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text(title, fontSize = 15.sp, fontFamily = sen, color = Color.Black)
                                Spacer(Modifier.height(6.dp))
                                Text(horario, fontSize = 13.sp, color = Color.DarkGray, fontFamily = sen)
                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        selectedClassroomCode = code
                                        showPinDialog = true
                                        message = null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        backgroundColor = buttonYellow,
                                        contentColor = buttonTextColor
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Abrir", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    message?.let {
                        Text(it, color = Color.Red, fontFamily = sen)
                        Spacer(Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        OutlinedButton(
                            onClick = {
                                authRepo.logout()
                                onLogout()
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cerrar sesión")
                        }
                    }
                }
            }
        }
    }

    // ---------------- PIN ENTRY DIALOG ----------------
    PinEntryDialog(
        visible = showPinDialog,
        onDismiss = { showPinDialog = false },
        onPinEntered = { pin ->

            val uid = authRepo.currentUser()?.uid
            if (uid == null) {
                message = "No hay sesión activa"
                showPinDialog = false
            } else {

                message = "Verificando PIN..."
                authRepo.verifyPinForUser(uid, pin) { ok, err ->

                    if (!ok) {
                        message = err ?: "PIN incorrecto"
                        showPinDialog = true
                    } else {

                        // ✔ PIN CORRECTO → Mostrar cuadro “Ingreso autorizado”
                        showAuthorizedDialog = true
                        showPinDialog = false

                        onOpenSuccess()
                    }
                }
            }
        }
    )

    // ---------------- DIALOGO “INGRESO AUTORIZADO” ----------------
    if (showAuthorizedDialog) {
        AlertDialog(
            onDismissRequest = { showAuthorizedDialog = false },
            title = {
                Text("Ingreso autorizado", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Acceso concedido correctamente.")
            },
            confirmButton = {
                TextButton(onClick = { showAuthorizedDialog = false }) {
                    Text("Aceptar")
                }
            }
        )
    }

    // ---------------- SET PIN DIALOG ----------------
    if (showSetPinDialog) {
        SetPinDialog(
            onDismiss = { showSetPinDialog = false },
            onSave = { pinInput ->
                val uid = authRepo.currentUser()?.uid
                if (uid == null) {
                    message = "No hay sesión"
                    showSetPinDialog = false
                } else {
                    authRepo.setPinForUser(uid, pinInput) { ok, err ->
                        message = if (ok) "PIN guardado correctamente"
                        else "Error guardando PIN: ${err ?: "desconocido"}"
                        showSetPinDialog = false
                    }
                }
            }
        )
    }
}

/**
 * Dialogo simple para setear PIN (temporal, solo pruebas).
 * Pégalo al final del archivo (mismo package).
 */
@Composable
fun SetPinDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!loading) onDismiss() },
        title = { Text("Configurar PIN") },
        text = {
            Column {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { input ->
                        // solo dígitos y max 6
                        pin = input.filter { it.isDigit() }.take(6)
                        error = null
                    },
                    label = { Text("PIN (4-6 dígitos)") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                error?.let { Text(it, color = Color.Red) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (pin.length < 4) {
                    error = "El PIN debe tener al menos 4 dígitos"
                    return@TextButton
                }
                loading = true
                // el invocador (HomeScreen) debe cerrar el dialogo cuando termine
                onSave(pin)
                loading = false
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = { if (!loading) onDismiss() }) { Text("Cancelar") }
        }
    )
}
