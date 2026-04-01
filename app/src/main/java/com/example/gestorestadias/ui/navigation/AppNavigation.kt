package com.example.gestorestadias.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gestorestadias.core.network.RetrofitClient // <-- IMPORTANTE
import com.example.gestorestadias.data.repository.AuthRepository // <-- IMPORTANTE
import com.example.gestorestadias.ui.activities.ActivityDetailScreen
import com.example.gestorestadias.ui.auth.*
import com.example.gestorestadias.ui.home.*
import com.example.gestorestadias.ui.home.viewmodels.ActivitiesViewModel
import com.example.gestorestadias.ui.profile.ProfileScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val utezBlue = Color(0xFF146A9B)

    // CREAMOS EL VIEWMODEL COMPARTIDO AQUÍ
    val activitiesViewModel: ActivitiesViewModel = viewModel()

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
            composable("login") {
                // --- INYECCIÓN MANUAL PARA EL LOGIN ---
                val authRepository = AuthRepository(RetrofitClient.apiService)
                val factory = LoginViewModelFactory(authRepository)
                val vm: LoginViewModel = viewModel(factory = factory)

                LoginScreen(vm, { navController.navigate("home") { popUpTo("login") { inclusive = true } } }, { navController.navigate("recovery") })
            }
            composable("recovery") { RecoveryScreen({ navController.popBackStack() }, { navController.navigate("recovery_success") }) }
            composable("recovery_success") { RecoverySuccessScreen { navController.navigate("verify_code") } }
            composable("verify_code") { VerifyCodeScreen { navController.navigate("reset_password") } }
            composable("reset_password") { ResetPasswordScreen({ navController.navigate("password_changed_success") }, { navController.popBackStack() }) }
            composable("password_changed_success") { PasswordChangedSuccessScreen { navController.navigate("login") { popUpTo("login") { inclusive = true } } } }

            composable("home") {
                HomeScreen(
                    viewModel = activitiesViewModel,
                    onOpenMenu = openMenu,
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToDetails = { navController.navigate("activity_detail/$it") }
                )
            }

            composable("profile") { ProfileScreen(onOpenMenu = openMenu, onNavigateBack = { navController.popBackStack() }) }

            composable("entregadas") {
                ActividadEntregadaScreen(
                    viewModel = activitiesViewModel,
                    onOpenMenu = openMenu,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetails = { navController.navigate("activity_detail/$it") }
                )
            }

            composable("activity_detail/{titulo}") { backStackEntry ->
                val titulo = backStackEntry.arguments?.getString("titulo") ?: "Actividad"
                ActivityDetailScreen(actividadTitulo = titulo, onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}