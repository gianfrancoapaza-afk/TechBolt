package com.example.techbolt_tecsup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.techbolt_tecsup.data.AuthRepository

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    authRepo: AuthRepository
) {
    val bgColor = Color(0xFFF8BC69)
    val sen = FontFamily.SansSerif

    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var departamento by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var passConfirm by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var passwordConfirmVisible by remember { mutableStateOf(false) }

    var loading by remember { mutableStateOf(false) }
    var generalError by remember { mutableStateOf<String?>(null) }
    var passMismatch by remember { mutableStateOf(false) }
    var passTooShort by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹ Volver",
                    fontFamily = sen,
                    fontSize = 18.5.sp,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Registro Docente",
                fontFamily = sen,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Completa tus datos institucionales de Tecsup",
                fontFamily = sen,
                fontSize = 14.sp,
                color = Color.White
            )

            Spacer(Modifier.height(18.dp))

            // Nombres
            OutlinedTextField(
                value = nombres,
                onValueChange = { nombres = it },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                label = { Text("Nombres Completos") },
                singleLine = true,
                colors = textFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )

            // Apellidos
            OutlinedTextField(
                value = apellidos,
                onValueChange = { apellidos = it },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                label = { Text("Apellidos Completos") },
                singleLine = true,
                colors = textFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )

            // Código
            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                label = { Text("Código del Docente") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = textFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )

            // Teléfono
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                label = { Text("Teléfono") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = textFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )

            // EMAIL
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = if (!it.contains("@")) "Ingresa un email válido" else null
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = textFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )
            if (emailError != null) {
                Text(emailError!!, color = Color.Red)
            }

            // DEPARTAMENTO (AHORA TEXTO NORMAL)
            OutlinedTextField(
                value = departamento,
                onValueChange = { departamento = it },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                label = { Text("Departamento") },
                singleLine = true,
                colors = textFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )

            // CONTRASEÑA
            OutlinedTextField(
                value = pass,
                onValueChange = {
                    pass = it
                    passTooShort = pass.length < 4
                    passMismatch = passConfirm.isNotEmpty() && passConfirm != pass
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                label = { Text("Contraseña (mínimo 4 caracteres)") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton({ passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }
                },
                colors = textFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )

            // CONFIRMAR CONTRASEÑA
            OutlinedTextField(
                value = passConfirm,
                onValueChange = {
                    passConfirm = it
                    passMismatch = passConfirm != pass
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                label = { Text("Confirmar Contraseña") },
                singleLine = true,
                visualTransformation = if (passwordConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton({ passwordConfirmVisible = !passwordConfirmVisible }) {
                        Icon(
                            if (passwordConfirmVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }
                },
                colors = textFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )

            if (passTooShort) Text("La contraseña debe tener al menos 4 caracteres", color = Color.Red)
            if (passMismatch) Text("Las contraseñas no coinciden", color = Color.Red)

            Spacer(Modifier.height(12.dp))

            // BOTÓN BLANCO CON TEXTO NEGRO (TU SEGUNDO CAMBIO)
            Button(
                onClick = {
                    passTooShort = pass.length < 4
                    passMismatch = pass != passConfirm
                    emailError = if (!email.contains("@")) "Ingresa un email válido" else null
                    generalError = null

                    if (nombres.isBlank() || apellidos.isBlank() || codigo.isBlank() ||
                        departamento.isBlank() || emailError != null
                    ) {
                        generalError = "Completa todos los campos obligatorios"
                        return@Button
                    }

                    if (passTooShort || passMismatch) return@Button

                    loading = true
                    authRepo.registerWithEmail(nombres.trim(), email.trim(), pass) { ok, msg ->
                        loading = false
                        if (ok) onRegistered()
                        else generalError = msg ?: "Error al registrarse"
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f).height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = Color.White,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (loading)
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.Black, strokeWidth = 2.dp)
                else
                    Text("Registrarme como Docente", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(14.dp))

            generalError?.let { Text(it, color = Color.Red) }

            Spacer(Modifier.height(14.dp))

            Row {
                Text("¿Ya tienes una cuenta?", color = Color.White)
                Spacer(Modifier.width(6.dp))
                Text(
                    "Iniciar sesión",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onBack() }
                )
            }
        }
    }
}

@Composable
private fun textFieldColors() = TextFieldDefaults.outlinedTextFieldColors(
    backgroundColor = Color.White,
    focusedBorderColor = Color(0xFFDDDDDD),
    unfocusedBorderColor = Color(0xFFDDDDDD),
    textColor = Color.Black,
    cursorColor = Color.Black
)
