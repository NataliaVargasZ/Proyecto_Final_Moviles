package com.example.proyecto_final_moviles.walker

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.proyecto_final_moviles.data.SessionManager
import com.example.proyecto_final_moviles.repository.WalkerRepository
import kotlinx.coroutines.launch


@Composable
fun WalkerHomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToWalks: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { WalkerRepository() }
    val sessionManager = remember { SessionManager(context) }

    var isActive by remember { mutableStateOf(sessionManager.isWalkerActive()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    WalkerTrackingController(
        isActive = isActive && hasLocationPermission,
        repo = repo,
        intervalMs = 15_000L,
        onError = { msg -> errorMessage = msg }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted

        if (granted) {
            errorMessage = null
            scope.launch {
                try {
                    repo.activateWalker()
                    isActive = true
                    sessionManager.setWalkerActive(true)
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Error al activar"
                }
            }
        } else {
            isActive = false
            sessionManager.setWalkerActive(false)
            errorMessage = "Permiso de ubicación no concedido."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Paseador",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                val statusText = when {
                    isActive && hasLocationPermission -> "ACTIVO (ubicación habilitada)"
                    isActive && !hasLocationPermission -> "ACTIVO (sin permiso)"
                    else -> "INACTIVO"
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            errorMessage = null

                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED

                            hasLocationPermission = granted

                            if (granted) {
                                scope.launch {
                                    try {
                                        repo.activateWalker()
                                        isActive = true
                                        sessionManager.setWalkerActive(true)
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Error al activar"
                                    }
                                }
                            } else {
                                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                        enabled = !isActive
                    ) {
                        Text("Activar")
                    }

                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            errorMessage = null
                            scope.launch {
                                try {
                                    repo.deactivateWalker()
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "Error al desactivar"
                                } finally {
                                    isActive = false
                                    sessionManager.setWalkerActive(false)
                                }
                            }
                        },
                        enabled = isActive
                    ) {
                        Text("Desactivar")
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToWalks
        ) {
            Text("Mis paseos")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToProfile
        ) {
            Text("Mi perfil")
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                scope.launch {
                    try {
                        if (isActive) repo.deactivateWalker()
                    } catch (_: Exception) {
                    } finally {
                        isActive = false
                        sessionManager.setWalkerActive(false)
                        onLogout()
                    }
                }
            }
        ) {
            Text("Cerrar sesión")
        }
    }
}
