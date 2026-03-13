package com.example.gestorestadias.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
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
import com.example.gestorestadias.ui.profile.ProfileScreen // <- Import de perfil
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // Controladores del Menú Global
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val utezBlue = Color(0xFF146A9B)

    // Función que pasaremos a las pantallas para abrir el menú
    val openMenu = { scope.launch { drawerState.open() } }

    // Envolvemos TODO el NavHost en el Drawer
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen, // Evita que se abra por accidente al hacer swipe
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = utezBlue, drawerShape = RectangleShape, modifier = Modifier.width(280.dp)) {
                Spacer(modifier = Modifier.height(48.dp))

                // Opción 1: Actividades pendientes (Home)
                Row(modifier = Modifier.fillMaxWidth().clickable { scope.launch { drawerState.close() }; navController.navigate("home") { popUpTo("home") { inclusive = true } } }.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, "Pendientes", tint = Color.White, modifier = Modifier.size(28.dp)); Spacer(Modifier.width(16.dp))
                    Text("Actividades pendientes", color = Color.White, fontSize = 16.sp)
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // Opción 2: Entregadas
                Row(modifier = Modifier.fillMaxWidth().clickable { scope.launch { drawerState.close() }; navController.navigate("entregadas") }.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, "Entregadas", tint = Color.White, modifier = Modifier.size(28.dp)); Spacer(Modifier.width(16.dp))
                    Text("Actividades entregadas", color = Color.White, fontSize = 16.sp)
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // Opción 3: Sin entregar
                Row(modifier = Modifier.fillMaxWidth().clickable { scope.launch { drawerState.close() }; navController.navigate("sin_entregar") }.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, "Sin entregar", tint = Color.White, modifier = Modifier.size(28.dp)); Spacer(Modifier.width(16.dp))
                    Text("Actividades sin entregar", color = Color.White, fontSize = 16.sp)
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // Opción 4: Cerrar sesión
                Row(modifier = Modifier.fillMaxWidth().clickable { scope.launch { drawerState.close() }; navController.navigate("login") { popUpTo(0) { inclusive = true } } }.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, "Cerrar sesión", tint = Color.White, modifier = Modifier.size(28.dp)); Spacer(Modifier.width(16.dp))
                    Text("Cerrar sesión", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    ) {
        // --- AQUÍ ADENTRO VIVEN TUS PANTALLAS ---
        NavHost(navController = navController, startDestination = "login") {

            composable("login") {
                val loginViewModel: LoginViewModel = viewModel()
                LoginScreen(viewModel = loginViewModel, onNavigateToHome = { navController.navigate("home") { popUpTo("login") { inclusive = true } } }, onNavigateToRecovery = { navController.navigate("recovery") })
            }

            composable("home") {
                HomeScreen(
                    onOpenMenu = { openMenu() }, // Se conecta al Drawer global
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToDetails = { actividad -> navController.navigate("activity_detail/$actividad") }
                )
            }

            composable("profile") {
                ProfileScreen(
                    onOpenMenu = { openMenu() }, // Se conecta al Drawer global
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // NOTA: Para no generar error, a estas les dejamos su función habitual por ahora.
            composable("entregadas") { EntregadasScreen(onNavigateBack = { navController.popBackStack() }, onNavigateToDetails = { actividad -> navController.navigate("activity_detail/$actividad") }) }
            composable("sin_entregar") { SinEntregarScreen(onNavigateBack = { navController.popBackStack() }, onNavigateToDetails = { actividad -> navController.navigate("activity_detail/$actividad") }) }
            composable("activity_detail/{titulo}") { backStackEntry -> val titulo = backStackEntry.arguments?.getString("titulo") ?: "Actividad"; ActivityDetailScreen(actividadTitulo = titulo, onNavigateBack = { navController.popBackStack() }) }

            // Flujo de Auth (se queda igual)
            composable("recovery") { RecoveryScreen(onNavigateBack = { navController.popBackStack() }, onNavigateToVerifyCode = { navController.navigate("recovery_success") }) }
            composable("recovery_success") { RecoverySuccessScreen(onNavigateToVerify = { navController.navigate("verify_code") }) }
            composable("verify_code") { VerifyCodeScreen(onNavigateToResetPassword = { navController.navigate("reset_password") }) }
            composable("reset_password") { ResetPasswordScreen(onNavigateToSuccess = { navController.navigate("password_changed_success") }, onCancel = { navController.navigate("login") { popUpTo("login") { inclusive = true } } }) }
            composable("password_changed_success") { PasswordChangedSuccessScreen(onNavigateToLogin = { navController.navigate("login") { popUpTo("login") { inclusive = true } } }) }
        }
    }
}