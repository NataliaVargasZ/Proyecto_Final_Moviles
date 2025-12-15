package com.example.proyecto_final_moviles.walker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import com.example.proyecto_final_moviles.data.normalizeWalkStatus
import com.example.proyecto_final_moviles.data.walkStatusLabel
import com.example.proyecto_final_moviles.viewmodel.WalkerWalksViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkerWalks(
    modifier: Modifier = Modifier,
    viewModel: WalkerWalksViewModel,
    onBack: () -> Unit,
    onWalkClick: (Int) -> Unit,
    onOpenProfile: () -> Unit
) {
    val state = viewModel.uiState
    var tabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { viewModel.loadWalks() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Mis paseos") }, // Título de la vista
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Perfil de Paseador"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(12.dp))

            TabRow(selectedTabIndex = tabIndex) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    text = { Text("Pendientes") }
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    text = { Text("En curso") }
                )
                Tab(
                    selected = tabIndex == 2,
                    onClick = { tabIndex = 2 },
                    text = { Text("Historial") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                state.errorMessage != null -> Text(
                    text = state.errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error
                )

                else -> {
                    val list = when (tabIndex) {
                        0 -> state.pending
                        1 -> state.accepted
                        else -> state.history
                    }

                    if (list.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No hay paseos en esta sección.")
                        }
                    } else {
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(list) { walk ->
                                WalkerWalkItem(
                                    walk = walk,
                                    onOpen = { onWalkClick(walk.id) },
                                    onAccept = { viewModel.acceptWalk(walk.id) },
                                    onReject = { viewModel.rejectWalk(walk.id) },
                                    onStart = { viewModel.startWalk(walk.id) },
                                    onEnd = { viewModel.endWalk(walk.id) }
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
private fun WalkerWalkItem(
    walk: Walk,
    onOpen: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onStart: () -> Unit,
    onEnd: () -> Unit
) {
    val petName = walk.pet?.name ?: "Mascota"
    val dateText = walk.date ?: "-"
    val hourText = walk.hour ?: "-"
    val duration = walk.durationMinutes ?: 0

    val statusNorm = walk.status.normalizeWalkStatus()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onOpen() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(12.dp)) {

            Text(text = petName, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))

            Text("Fecha: $dateText  Hora: $hourText")
            Text("Duración: $duration min")

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Estado: ${statusNorm.walkStatusLabel()}",
                style = MaterialTheme.typography.labelMedium
            )

            Spacer(modifier = Modifier.height(10.dp))

            when (statusNorm) {
                "PENDING" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onAccept) { Text("Aceptar") }
                        OutlinedButton(onClick = onReject) { Text("Rechazar") }
                    }
                }

                "ACCEPTED" -> Button(onClick = onStart) { Text("Iniciar paseo") }

                "ONGOING" -> Button(onClick = onEnd) { Text("Finalizar paseo") }

                else -> Text("Sin acciones disponibles.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
