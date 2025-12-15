package com.example.proyecto_final_moviles.walk

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_final_moviles.data.Pet
import com.example.proyecto_final_moviles.viewmodel.ClientWalksViewModel
import com.example.proyecto_final_moviles.walker.Walk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientWalk(
    modifier: Modifier = Modifier,
    viewModel: ClientWalksViewModel = viewModel(),
    onBack: () -> Unit,
    onNewWalk: () -> Unit,
    onWalkClick: (Int) -> Unit
) {
    val state = viewModel.uiState
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { viewModel.loadWalks() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Mis Paseos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewWalk) {
                Icon(Icons.Default.Add, contentDescription = "Crear nuevo paseo")
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            Spacer(modifier = Modifier.height(16.dp))

            TabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Paseos Actuales") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Historial de Paseos") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                else -> {
                    val list = if (selectedTabIndex == 0) state.currentWalks else state.historyWalks

                    if (list.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No hay paseos en esta sección.")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp) // Añade padding a la lista
                        ) {
                            items(list) { walk ->
                                WalkItem(
                                    walk = walk,
                                    onClick = { onWalkClick(walk.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkItem(
    walk: Walk,
    onClick: () -> Unit
) {
    val petName = walk.pet?.name ?: "Mascota"
    val dateText = walk.date ?: "-"
    val hourText = walk.hour ?: "-"
    val duration = walk.durationMinutes ?: 0

    val walkerText = walk.walkerId?.let { "ID: $it" } ?: "Sin asignar"

    val status = walk.status.normalizeStatus()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = petName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Fecha: $dateText  Hora: $hourText",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Duración: $duration min",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Paseador: $walkerText",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Estado: ${status.toReadableText()}",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

private fun String?.normalizeStatus(): String {
    return this?.trim()?.uppercase() ?: "UNKNOWN"
}

private fun String.toReadableText(): String = when (this) {
    "PENDING" -> "Pendiente"
    "ACCEPTED" -> "Aceptado"
    "REJECTED" -> "Rechazado"
    "ONGOING" -> "En curso"
    "FINISHED" -> "Finalizado"
    else -> "Desconocido"
}