package com.example.proyecto_final_moviles.data

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.example.proyecto_final_moviles.api.RetrofitClient
import com.example.proyecto_final_moviles.data.SessionManager
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavHostController
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }

    LaunchedEffect(Unit) {
        delay(1500)

        val token = sessionManager.getToken()
        val role = sessionManager.getRole()

        if (!token.isNullOrBlank()) {
            // cargar token en Retrofit
            RetrofitClient.authToken = token

            when (role) {
                "owner" -> {
                    navController.navigate("client_home") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
                "walker" -> {
                    navController.navigate("walker_home") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
                else -> {
                    navController.navigate("role_selection") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
        } else {
            navController.navigate("role_selection") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

