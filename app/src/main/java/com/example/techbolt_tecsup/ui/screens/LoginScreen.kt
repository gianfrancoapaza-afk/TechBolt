package com.example.techbolt_tecsup.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.techbolt_tecsup.R
import com.example.techbolt_tecsup.data.AuthRepository

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoRegister: () -> Unit,
    authRepo: AuthRepository
) {
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showPass by remember { mutableStateOf(false) }
    val sen = FontFamily.SansSerif

    // Fondo principal
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8BC69))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(18.dp))

            // Imagen del candado - asegúrate que existe res/drawable/candado.png
            Image(
                painter = painterResource(id = R.drawable.candado),
                contentDescription = "Icono candado",
                modifier = Modifier
                    .size(110.dp)
                    .padding(bottom = 8.dp)
            )

            // TITULO
            Text(
                "TECHBOLT",
                color = Color.White,
                fontSize = 33.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = sen
            )

            Spacer(Modifier.height(6.dp))

            // SUBTITULO
            Text(
                "Sistema de Seguridad Biométrica",
                color = Color.White,
                fontSize = 20.sp,
                fontFamily = sen
            )

            Spacer(Modifier.height(24.dp))

            // BLOQUE izquierdo para los textos de instrucción
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    "¡Bienvenido de nuevo!",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = sen
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Ingresa tu dirección de correo electrónico",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = sen
                )
            }

            Spacer(Modifier.height(12.dp))

            // Email field - fondo blanco y borde blanco
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    error = null
                },
                label = { Text("Correo electrónico", color = Color.Gray) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White,
                    backgroundColor = Color.White,
                    textColor = Color.Black,
                    cursorColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp)
            )

            // Espacio extra solicitado entre el campo de correo y la etiqueta de contraseña
            Spacer(Modifier.height(18.dp))

            // Texto indicativo para password alineado a la izquierda
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    "Ingresa tu contraseña",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = sen
                )
            }

            Spacer(Modifier.height(6.dp))

            // Password con fondo blanco y ojo
            OutlinedTextField(
                value = pass,
                onValueChange = { pass = it },
                label = { Text("Contraseña", color = Color.Gray) },
                singleLine = true,
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val icon = if (showPass) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(onClick = { showPass = !showPass }) {
                        Icon(imageVector = icon, contentDescription = null, tint = Color.Gray)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White,
                    backgroundColor = Color.White,
                    textColor = Color.Black,
                    cursorColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(Modifier.height(20.dp))

            // Error
            if (error != null) {
                Text(error ?: "", color = Color.Red)
                Spacer(Modifier.height(10.dp))
            }

            // Botón blanco con texto negro
            Button(
                onClick = {
                    if (!email.contains("@")) {
                        error = "Debes ingresar una dirección de correo válida"
                        return@Button
                    }
                    authRepo.loginWithEmail(email.trim(), pass) { ok: Boolean, msg: String? ->
                        if (ok) onLoginSuccess() else error = msg
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = Color.White,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Iniciar sesión", fontSize = 18.sp)
            }

            Spacer(Modifier.height(18.dp))

            // Link de registro centrado
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Text("¿No tienes una cuenta?", color = Color.White, fontSize = 18.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    "Regístrate aquí",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onGoRegister() }
                )
            }
        }
    }
}
