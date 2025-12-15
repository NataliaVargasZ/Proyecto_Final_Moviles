package com.example.proyecto_final_moviles.walk

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ClientHomeScreen(
    onNavigateToPets: () -> Unit,
    onNavigateToWalks: () -> Unit,
    onLogout: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {

            Button(
                onClick = onNavigateToPets,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mis Mascotas")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateToWalks,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Paseos")
            }

            Spacer(modifier = Modifier.height(250.dp))

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}
