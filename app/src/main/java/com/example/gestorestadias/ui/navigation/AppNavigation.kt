package com.example.gestorestadias.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gestorestadias.core.network.RetrofitClient
import com.example.gestorestadias.data.repository.AuthRepository
import com.example.gestorestadias.data.repository.ActivityRepository
import com.example.gestorestadias.data.repository.ProfileRepository
import com.example.gestorestadias.ui.activities.ActivityDetailScreen
import com.example.gestorestadias.ui.activities.ActivityDetailViewModel
import com.example.gestorestadias.ui.activities.ActivityDetailViewModelFactory
import com.example.gestorestadias.ui.auth.*
import com.example.gestorestadias.ui.home.*
import com.example.gestorestadias.ui.home.viewmodels.ActivitiesViewModel
import com.example.gestorestadias.ui.home.viewmodels.ActivitiesViewModelFactory
import com.example.gestorestadias.ui.profile.ProfileScreen
import com.example.gestorestadias.ui.profile.ProfileViewModel
import com.example.gestorestadias.ui.profile.ProfileViewModelFactory
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val utezBlue = Color(0xFF146A9B)

    val activityRepository = ActivityRepository(RetrofitClient.apiService)
    val activitiesFactory = ActivitiesViewModelFactory(activityRepository)
    val activitiesViewModel: ActivitiesViewModel = viewModel(factory = activitiesFactory)

    val openMenu: () -> Unit = {
        scope.launch { drawerState.open() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = utezBlue, drawerShape = RectangleShape, modifier = Modifier.width(280.dp)) {
                Spacer(modifier = Modifier.height(48.dp))
                NavigationDrawerItem(label = { Text("Actividades pendientes", color = Color.White) }, selected = false, onClick = { scope.launch { drawerState.close() }; navController.navigate("home") { popUpTo("home") { inclusive = true } } }, icon = { Icon(Icons.Default.Schedule, null, tint = Color.White) }, colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent))
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
                NavigationDrawerItem(label = { Text("Actividades entregadas", color = Color.White) }, selected = false, onClick = { scope.launch { drawerState.close() }; navController.navigate("entregadas") }, icon = { Icon(Icons.Default.CheckCircle, null, tint = Color.White) }, colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent))
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.weight(1f))
                NavigationDrawerItem(label = { Text("Cerrar sesión", color = Color.White) }, selected = false, onClick = { scope.launch { drawerState.close() }; navController.navigate("login") { popUpTo(0) { inclusive = true } } }, icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color.White) }, colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent))
            }
        }
    ) {
        NavHost(navController = navController, startDestination = "login") {
            // LOGIN
            composable("login") {
                val authRepository = AuthRepository(RetrofitClient.apiService)
                val loginVm: LoginViewModel = viewModel(factory = LoginViewModelFactory(authRepository))
                LoginScreen(loginVm, { navController.navigate("home") { popUpTo("login") { inclusive = true } } }, { navController.navigate("recovery") })
            }

            // RECUPERACIÓN - PASO 1: Ingresar Correo
            composable("recovery") {
                val authRepository = AuthRepository(RetrofitClient.apiService)
                val recoveryVm: RecoveryViewModel = viewModel(factory = RecoveryViewModelFactory(authRepository))
                RecoveryScreen(
                    viewModel = recoveryVm,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToVerifyCode = { email -> navController.navigate("recovery_success/$email") }
                )
            }

            // RECUPERACIÓN - ÉXITO ENVÍO
            composable("recovery_success/{email}") { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email") ?: ""
                RecoverySuccessScreen { navController.navigate("verify_code/$email") }
            }

            // RECUPERACIÓN - PASO 2: Verificar Código OTP
            composable("verify_code/{email}") { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email") ?: ""
                val authRepository = AuthRepository(RetrofitClient.apiService)
                val verifyVm: VerifyCodeViewModel = viewModel(factory = VerifyCodeViewModelFactory(authRepository))

                VerifyCodeScreen(
                    viewModel = verifyVm,
                    email = email,
                    onNavigateToResetPassword = { code ->
                        // Corregido: Pasamos AMBOS parámetros a la siguiente ruta
                        navController.navigate("reset_password/$email/$code")
                    }
                )
            }

            // RECUPERACIÓN - PASO 3: Nueva Contraseña
            composable(
                route = "reset_password/{email}/{code}",
                arguments = listOf(
                    navArgument("email") { type = NavType.StringType },
                    navArgument("code") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email") ?: ""
                val code = backStackEntry.arguments?.getString("code") ?: ""

                val authRepository = AuthRepository(RetrofitClient.apiService)
                val resetVm: ResetPasswordViewModel = viewModel(
                    factory = ResetPasswordViewModelFactory(authRepository)
                )

                ResetPasswordScreen(
                    viewModel = resetVm,
                    email = email,
                    code = code,
                    onNavigateToSuccess = {
                        navController.navigate("password_changed_success")
                    },
                    onCancel = {
                        navController.navigate("login") { popUpTo(0) }
                    }
                )
            }

            // RECUPERACIÓN - FINAL
            composable("password_changed_success") {
                PasswordChangedSuccessScreen { navController.navigate("login") { popUpTo("login") { inclusive = true } } }
            }

            // HOME
            composable("home") {
                HomeScreen(activitiesViewModel, openMenu, { navController.navigate("profile") }, { id -> navController.navigate("activity_detail/$id") })
            }

            // PERFIL
            composable("profile") {
                val profileRepository = ProfileRepository(RetrofitClient.apiService)
                val profileVm: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(profileRepository))
                ProfileScreen(profileVm, openMenu, { navController.popBackStack() })
            }

            // ENTREGADAS
            composable("entregadas") {
                ActividadEntregadaScreen(
                    viewModel = activitiesViewModel,
                    onOpenMenu = openMenu,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetails = { id -> navController.navigate("activity_detail/$id") },
                    onNavigateToProfile = { navController.navigate("profile") } // <- Corregido
                )
            }

            // DETALLE
            composable("activity_detail/{activityId}") { backStackEntry ->
                val activityId = backStackEntry.arguments?.getString("activityId")?.toLongOrNull() ?: 0L
                val detailVm: ActivityDetailViewModel = viewModel(factory = ActivityDetailViewModelFactory(activityRepository))
                ActivityDetailScreen(detailVm, activityId, { navController.popBackStack() })
            }
        }
    }
}