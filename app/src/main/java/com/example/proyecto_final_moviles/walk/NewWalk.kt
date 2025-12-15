package com.example.proyecto_final_moviles.walk

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.proyecto_final_moviles.data.Pet
import com.example.proyecto_final_moviles.repository.ClientRepository
import com.example.proyecto_final_moviles.walker.WalkBody
import com.example.proyecto_final_moviles.walker.Walker
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewWalk(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onWalkCreated: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { ClientRepository() }

    // ----------------- Paseadores cercanos -----------------
    var isLoadingNearby by remember { mutableStateOf(false) }
    var nearbyWalkers by remember { mutableStateOf<List<Walker>>(emptyList()) }
    var selectedWalker by remember { mutableStateOf<Walker?>(null) }

    // ----------------- Mascotas -----------------
    var isLoadingPets by remember { mutableStateOf(false) }
    var pets by remember { mutableStateOf<List<Pet>>(emptyList()) }
    var selectedPet by remember { mutableStateOf<Pet?>(null) }
    var petDropdownExpanded by remember { mutableStateOf(false) }

    // ----------------- Formulario -----------------
    var dateText by remember { mutableStateOf("") }
    var timeText by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("") }
    var addressText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // ----------------- Permisos -----------------
    fun hasLocationPermission(ctx: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    var hasPermission by remember { mutableStateOf(hasLocationPermission(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (!granted) {
            errorMessage = "Debes permitir el acceso a la ubicación para buscar paseadores cercanos."
        } else {
            errorMessage = null
        }
    }

    // ----------------- Cargar mascotas -----------------
    fun loadPets() {
        isLoadingPets = true
        errorMessage = null
        scope.launch {
            try {
                pets = repo.getPets()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Error cargando mascotas"
            } finally {
                isLoadingPets = false
            }
        }
    }

    // ----------------- Cargar paseadores cercanos (FIX real) -----------------
    @SuppressLint("MissingPermission")
    fun loadNearbyWalkers() {
        if (!hasLocationPermission(context)) {
            // Pedimos permiso y salimos, el usuario vuelve a tocar el botón luego
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            return
        }

        errorMessage = null
        isLoadingNearby = true
        selectedWalker = null

        val fused = LocationServices.getFusedLocationProviderClient(context)

        scope.launch {
            try {
                // 1) lastLocation (puede venir null)
                var loc: Location? = getLastLocationSafe(fused)

                // 2) fallback: currentLocation si lastLocation es null
                if (loc == null) {
                    loc = getCurrentLocationSafe(fused)
                }

                if (loc == null) {
                    nearbyWalkers = emptyList()
                    errorMessage = "No se pudo obtener la ubicación. Activa GPS o fija ubicación en el emulador."
                    return@launch
                }

                nearbyWalkers = repo.getNearbyWalkers(
                    latitude = loc.latitude,
                    longitude = loc.longitude
                )

            } catch (e: Exception) {
                nearbyWalkers = emptyList()
                errorMessage = e.message ?: "Error buscando paseadores"
            } finally {
                isLoadingNearby = false
            }
        }
    }

    // Carga mascotas al entrar (1 vez)
    LaunchedEffect(Unit) { loadPets() }

    // ----------------- UI con SCROLL -----------------
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Nuevo paseo", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onBack) { Text("Volver") }
        }

        Spacer(Modifier.height(12.dp))

        // PASO 1: paseador
        Text("1) Selecciona un paseador cercano", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { loadNearbyWalkers() },
            enabled = !isLoadingNearby && !isSaving
        ) {
            Text("Buscar paseadores cercanos")
        }

        if (isLoadingNearby) {
            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator()
        }

        if (nearbyWalkers.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.heightIn(max = 220.dp)
            ) {
                items(nearbyWalkers) { walker ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { selectedWalker = walker },
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(walker.name, style = MaterialTheme.typography.titleMedium)
                            Text("Rating: ${walker.rating ?: "N/A"}")
                            Text("Disponible: ${if (walker.isAvailable) "Sí" else "No"}")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // PASO 2: seleccionado
        Text("2) Paseador seleccionado", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        if (selectedWalker == null) {
            Text("Selecciona un paseador para continuar.")
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(selectedWalker!!.name, style = MaterialTheme.typography.titleLarge)
                    Text("Rating: ${selectedWalker!!.rating ?: "N/A"}")
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // PASO 3: formulario
        Text("3) Solicitar paseo", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        // Mascota (dropdown)
        Text("Mascota", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))

        ExposedDropdownMenuBox(
            expanded = petDropdownExpanded,
            onExpandedChange = { petDropdownExpanded = !petDropdownExpanded }
        ) {
            OutlinedTextField(
                value = selectedPet?.name ?: "",
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("Selecciona una mascota") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = petDropdownExpanded) },
                enabled = !isSaving && !isLoadingPets
            )

            ExposedDropdownMenu(
                expanded = petDropdownExpanded,
                onDismissRequest = { petDropdownExpanded = false }
            ) {
                if (pets.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No tienes mascotas registradas") },
                        onClick = { petDropdownExpanded = false }
                    )
                } else {
                    pets.forEach { pet ->
                        DropdownMenuItem(
                            text = { Text(pet.name) },
                            onClick = {
                                selectedPet = pet
                                petDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        if (isLoadingPets) {
            Spacer(Modifier.height(8.dp))
            Text("Cargando mascotas...")
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = dateText,
            onValueChange = { dateText = it },
            label = { Text("Fecha (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = timeText,
            onValueChange = { timeText = it },
            label = { Text("Hora (HH:mm)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = durationText,
            onValueChange = { durationText = it },
            label = { Text("Duración (minutos)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = addressText,
            onValueChange = { addressText = it },
            label = { Text("Dirección (texto)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = notesText,
            onValueChange = { notesText = it },
            label = { Text("Notas (opcional)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        )

        if (errorMessage != null) {
            Spacer(Modifier.height(8.dp))
            Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))

        if (isSaving) {
            CircularProgressIndicator()
        } else {
            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedWalker != null && selectedPet != null && !isSaving,
                onClick = {
                    if (selectedWalker == null) {
                        errorMessage = "Selecciona un paseador."
                        return@Button
                    }
                    if (selectedPet == null) {
                        errorMessage = "Selecciona una mascota."
                        return@Button
                    }

                    val duration = durationText.toIntOrNull()
                    if (duration == null || duration <= 0 || dateText.isBlank() || timeText.isBlank()) {
                        errorMessage = "Completa fecha, hora y duración correctamente."
                        return@Button
                    }

                    if (addressText.isBlank()) {
                        errorMessage = "Ingresa una dirección."
                        return@Button
                    }

                    val scheduledAt = "${dateText.trim()} ${timeText.trim()}"
                    isSaving = true
                    errorMessage = null

                    scope.launch {
                        try {
                            repo.createWalk(
                                WalkBody(
                                    petId = selectedPet!!.id,
                                    walkerId = selectedWalker!!.id,
                                    scheduledAt = scheduledAt,
                                    durationMinutes = duration,
                                    notes = buildString {
                                        append("Dirección: ${addressText.trim()}")
                                        if (notesText.isNotBlank()) append(" | Notas: ${notesText.trim()}")
                                    }
                                )
                            )
                            onWalkCreated()
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Error creando paseo"
                        } finally {
                            isSaving = false
                        }
                    }
                }
            ) {
                Text("Solicitar paseo")
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@SuppressLint("MissingPermission")
private suspend fun getLastLocationSafe(
    fused: com.google.android.gms.location.FusedLocationProviderClient
): Location? = suspendCancellableCoroutine { cont ->
    fused.lastLocation
        .addOnSuccessListener { cont.resume(it) }
        .addOnFailureListener { cont.resume(null) }
}

@SuppressLint("MissingPermission")
private suspend fun getCurrentLocationSafe(
    fused: com.google.android.gms.location.FusedLocationProviderClient
): Location? = suspendCancellableCoroutine { cont ->
    fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { cont.resume(it) }
        .addOnFailureListener { cont.resume(null) }
}
