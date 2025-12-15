package com.example.proyecto_final_moviles.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyecto_final_moviles.api.RetrofitClient
import com.example.proyecto_final_moviles.data.RoleSelectionScreen
import com.example.proyecto_final_moviles.data.ClientLoginScreen
import com.example.proyecto_final_moviles.data.ClientRegisterScreen
import com.example.proyecto_final_moviles.data.SplashScreen
import com.example.proyecto_final_moviles.walker.WalkerLoginScreen
import com.example.proyecto_final_moviles.data.WalkerRegisterScreen
import com.example.proyecto_final_moviles.walk.ClientHomeScreen
import com.example.proyecto_final_moviles.data.UserDueno
import com.example.proyecto_final_moviles.pet.PetEditForm
import com.example.proyecto_final_moviles.pet.PetFormScreen
import com.example.proyecto_final_moviles.pet.PetsList
import com.example.proyecto_final_moviles.walk.ClientWalk
import com.example.proyecto_final_moviles.walk.NewWalk
import com.example.proyecto_final_moviles.walk.WalkDetail
import com.example.proyecto_final_moviles.walker.WalkerHomeScreen
import com.example.proyecto_final_moviles.walker.WalkerProfile
import com.example.proyecto_final_moviles.walker.WalkDetailWalker
import com.example.proyecto_final_moviles.walker.WalkerWalks
import com.example.proyecto_final_moviles.data.SessionManager
import com.example.proyecto_final_moviles.viewmodel.ClientPetsViewModel
import com.example.proyecto_final_moviles.viewmodel.WalkerWalksViewModel

@Composable
fun Root() {
    val navController = rememberNavController()

    val petsViewModel: ClientPetsViewModel = viewModel<ClientPetsViewModel>()
    val walkerWalksViewModel: WalkerWalksViewModel = viewModel<WalkerWalksViewModel>()

    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }

    RetrofitClient.authToken = sessionManager.getToken()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        composable("splash") {
            SplashScreen(navController = navController)
        }

        composable("role_selection") {
            RoleSelectionScreen(
                onClientSelected = { navController.navigate("client_login") },
                onWalkerSelected = { navController.navigate("walker_login") }
            )
        }

        composable("walker_register") {
            WalkerRegisterScreen(
                onRegisterSuccess = {
                    navController.navigate("walker_login") {
                        popUpTo("walker_register") { inclusive = true }
                    }
                },
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }

        composable("walker_login") {
            WalkerLoginScreen(
                onLoginSuccess = {
                    navController.navigate("walker_home") {
                        popUpTo("walker_login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("walker_register") }
            )
        }

        composable("walker_home") {
            WalkerHomeScreen(
                onNavigateToWalks = { navController.navigate("walker_walks") },
                onNavigateToProfile = { navController.navigate("perfilPaseador") },
                onLogout = {
                    sessionManager.clearSession()
                    RetrofitClient.authToken = null
                    navController.navigate("role_selection") {
                        popUpTo("walker_home") { inclusive = true }
                    }
                }
            )
        }

        composable("walker_walks") {
            WalkerWalks(
                viewModel = walkerWalksViewModel,
                onBack = { navController.popBackStack() },
                onWalkClick = { id -> navController.navigate("walker_walk_detail/$id") },
                onOpenProfile = { navController.navigate("perfilPaseador") }
            )
        }

        composable(
            route = "walker_walk_detail/{walkId}",
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkDetailWalker(
                viewModel = walkerWalksViewModel,
                walkId = walkId,
                onBack = { navController.popBackStack() }
            )
        }

        composable("perfilPaseador") {
            WalkerProfile(onBack = { navController.popBackStack() })
        }


        composable("client_login") {
            ClientLoginScreen(
                onLoginSuccess = {
                    navController.navigate("client_home") {
                        popUpTo("client_login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("client_register") }
            )
        }

        composable("client_register") {
            ClientRegisterScreen(
                onRegisterSuccess = {
                    navController.navigate("client_login") {
                        popUpTo("client_register") { inclusive = true }
                    }
                },
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }

        composable("client_home") {
            ClientHomeScreen(
                onNavigateToPets = { navController.navigate("pet_list") },
                onNavigateToWalks = { navController.navigate("client_walks") },
                onLogout = {
                    sessionManager.clearSession()
                    RetrofitClient.authToken = null
                    navController.navigate("role_selection") {
                        popUpTo("client_home") { inclusive = true }
                    }
                }
            )
        }


        composable("pet_form") {
            PetFormScreen(
                viewModel = petsViewModel,
                onSaveSuccess = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable("pet_list") {
            PetsList(
                viewModel = petsViewModel,
                onBack = { navController.popBackStack() },
                onAddPet = { navController.navigate("pet_form") },
                onOpenUserProfile = { navController.navigate("perfilUsuario") },
                onEditPet = { pet -> navController.navigate("pet_edit/${pet.id}") }
            )
        }

        composable(
            route = "pet_edit/{petId}",
            arguments = listOf(navArgument("petId") { type = NavType.IntType })
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getInt("petId") ?: 0
            PetEditForm(
                viewModel = petsViewModel,
                petId = petId,
                onSaveSuccess = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable("perfilUsuario") {
            UserDueno(onBack = { navController.popBackStack() })
        }

        composable("client_walks") {
            ClientWalk(
                onBack = { navController.popBackStack() },
                onNewWalk = { navController.navigate("new_walk") },
                onWalkClick = { id -> navController.navigate("walk_detail/$id") }
            )
        }

        composable("new_walk") {
            NewWalk(
                onBack = { navController.popBackStack() },
                onWalkCreated = { navController.popBackStack() }
            )
        }

        composable(
            route = "walk_detail/{walkId}",
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkDetail(
                walkId = walkId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
