package com.example.techbolt_tecsup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.techbolt_tecsup.data.AuthRepository
import com.example.techbolt_tecsup.data.UserProfile

@Composable
fun HomeScreen(onLogout: () -> Unit, authRepo: AuthRepository) {
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var loading by remember { mutableStateOf(true) }

    // Ejecutar la carga del perfil una sola vez
    LaunchedEffect(Unit) {
        authRepo.fetchProfile { p ->
            profile = p
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Card(modifier = Modifier.fillMaxWidth(), elevation = 6.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Bienvenido", style = MaterialTheme.typography.h6)
                Spacer(Modifier.height(8.dp))

                if (loading) {
                    // Centrar el indicador de carga horizontalmente
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    Text(profile?.name ?: "Profesor")
                    Text(profile?.email ?: "")
                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = { /* AQUI: enviar petición a Realtime DB para enroll (cuando quieras) */ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Registrar Huella")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                        Text("Cerrar sesión")
                    }
                }
            }
        }
    }
}
