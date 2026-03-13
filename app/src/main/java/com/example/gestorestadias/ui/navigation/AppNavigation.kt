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
import com.example.gestorestadias.ui.activities.ActivityDetailScreen
import com.example.gestorestadias.ui.auth.*
import com.example.gestorestadias.ui.home.*
import com.example.gestorestadias.ui.profile.ProfileScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val utezBlue = Color(0xFF146A9B)

    // Función global para abrir el menú
    val openMenu: () -> Unit = {
        scope.launch { drawerState.open() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = utezBlue, drawerShape = RectangleShape, modifier = Modifier.width(280.dp)) {
                Spacer(modifier = Modifier.height(48.dp))

                // 1. Opción: Actividades pendientes (Nos lleva al Home)
                NavigationDrawerItem(
                    label = { Text("Actividades pendientes", color = Color.White) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; navController.navigate("home") { popUpTo("home") { inclusive = true } } },
                    icon = { Icon(Icons.Default.Schedule, null, tint = Color.White) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // 2. Opción: Actividades entregadas
                NavigationDrawerItem(
                    label = { Text("Actividades entregadas", color = Color.White) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; navController.navigate("entregadas") },
                    icon = { Icon(Icons.Default.CheckCircle, null, tint = Color.White) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // 3. Opción: Cerrar Sesión
                Spacer(modifier = Modifier.weight(1f)) // Empuja el botón hasta abajo
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión", color = Color.White) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; navController.navigate("login") { popUpTo(0) { inclusive = true } } },
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color.White) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                )
            }
        }
    ) {
        NavHost(navController = navController, startDestination = "login") {
            // -- AUTH --
            composable("login") {
                val vm: LoginViewModel = viewModel()
                LoginScreen(vm, { navController.navigate("home") { popUpTo("login") { inclusive = true } } }, { navController.navigate("recovery") })
            }
            composable("recovery") { RecoveryScreen({ navController.popBackStack() }, { navController.navigate("recovery_success") }) }
            composable("recovery_success") { RecoverySuccessScreen { navController.navigate("verify_code") } }
            composable("verify_code") { VerifyCodeScreen { navController.navigate("reset_password") } }
            composable("reset_password") { ResetPasswordScreen({ navController.navigate("password_changed_success") }, { navController.popBackStack() }) }
            composable("password_changed_success") { PasswordChangedSuccessScreen { navController.navigate("login") { popUpTo("login") { inclusive = true } } } }

            // -- MAIN APP --
            composable("home") {
                HomeScreen(
                    onOpenMenu = openMenu,
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToDetails = { navController.navigate("activity_detail/$it") }
                )
            }

            composable("profile") {
                ProfileScreen(onOpenMenu = openMenu, onNavigateBack = { navController.popBackStack() })
            }

            composable("entregadas") {
                ActividadEntregada(
                    onOpenMenu = openMenu,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetails = { navController.navigate("activity_detail/$it") }
                )
            }

            composable("activity_detail/{titulo}") { backStackEntry ->
                val titulo = backStackEntry.arguments?.getString("titulo") ?: "Actividad"
                ActivityDetailScreen(
                    actividadTitulo = titulo,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}