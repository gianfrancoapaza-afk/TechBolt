package com.example.techbolt_tecsup.ui.screens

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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

/**
 * Dialogo para ingresar PIN (versión SIN KeyboardOptions, compatible con proyectos
 * donde ese import da unresolved reference).
 *
 * onPinEntered recibe el PIN en texto plano; el invocador debe verificarlo.
 */
@Composable
fun PinEntryDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onPinEntered: (pin: String) -> Unit,
    title: String = "Ingresar PIN"
) {
    if (!visible) return

    val focusManager = LocalFocusManager.current

    var pin by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = {
        if (!loading) {
            pin = ""
            error = null
            onDismiss()
        }
    }) {
        Card(shape = RoundedCornerShape(12.dp), elevation = 8.dp) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(min = 280.dp, max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, fontSize = 18.sp, color = Color.Black)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        // Filtramos aquí: solo dígitos, max 6 dígitos (ajustable)
                        val filtered = it.filter { ch -> ch.isDigit() }
                        if (filtered.length <= 6) {
                            pin = filtered
                            error = null
                        }
                    },
                    label = { Text("PIN (4-6 dígitos)") },
                    singleLine = true,
                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPin = !showPin }) {
                            Icon(
                                imageVector = if (showPin) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPin) "Ocultar" else "Mostrar"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color.Red)
                }

                Spacer(Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        if (!loading) {
                            pin = ""
                            error = null
                            onDismiss()
                        }
                    }) {
                        Text("Cancelar")
                    }

                    Spacer(Modifier.width(8.dp))

                    Button(onClick = {
                        // validaciones locales
                        if (pin.length < 4) {
                            error = "El PIN debe tener al menos 4 dígitos"
                            return@Button
                        }
                        // bloquear UI mientras se procesa la verificación externa
                        loading = true
                        focusManager.clearFocus()
                        onPinEntered(pin)
                        // El invocador debe cerrar el diálogo y manejar estados cuando termine.
                    }) {
                        if (loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Aceptar")
                        }
                    }
                }
            }
        }
    }
}
