package com.example.gestorestadias.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class ActividadUi(val id: Int, val titulo: String, var isCumplida: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToProfile: () -> Unit,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToPendientes: () -> Unit, // Nueva ruta
    onNavigateToEntregadas: () -> Unit, // Nueva ruta
    onLogout: () -> Unit                // Nueva ruta
) {
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val progressDark = Color(0xFF0D253F)
    val dialogBg = Color(0xFFA8C6D1)
    val redButton = Color(0xFFC62828)

    var actividades by remember { mutableStateOf(
        listOf(
            ActividadUi(1, "Documento CDS", false),
            ActividadUi(2, "Practica 1", false),
            ActividadUi(3, "Avance Parte 2", false),
            ActividadUi(4, "Desarrollo del Proyecto", false)
        )
    )}

    var showDialog by remember { mutableStateOf(false) }
    var actividadSeleccionada by remember { mutableStateOf<ActividadUi?>(null) }

    // Controladores del Menú Lateral (Drawer)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = dialogBg,
            shape = RoundedCornerShape(16.dp),
            title = { Text("¿Estas seguro que quieres completar esta actividad?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                Button(onClick = {
                    actividades = actividades.map { if (it.id == actividadSeleccionada?.id) it.copy(isCumplida = true) else it }
                    showDialog = false
                }, colors = ButtonDefaults.buttonColors(containerColor = utezBlue)) { Text("Aceptar", color = Color.White) }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) { Text("Cancelar", color = Color.White) }
            }
        )
    }

    // --- MENÚ LATERAL (DRAWER) ---
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = utezBlue, // Color azul del Figma
                drawerShape = RectangleShape,
                modifier = Modifier.width(280.dp) // Ancho del menú
            ) {
                Spacer(modifier = Modifier.height(48.dp)) // Espacio superior

                // Opción 1: Actividades pendientes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch { drawerState.close() }
                            onNavigateToPendientes()
                        }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = "Pendientes", tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Actividades pendientes", color = Color.White, fontSize = 16.sp)
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // Opción 2: Actividades entregadas (Cambio solicitado)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch { drawerState.close() }
                            onNavigateToEntregadas()
                        }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Entregadas", tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Actividades entregadas", color = Color.White, fontSize = 16.sp)
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // Opción 3: Cerrar sesión
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch { drawerState.close() }
                            onLogout()
                        }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión", tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Cerrar sesión", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    ) {
        // --- PANTALLA PRINCIPAL ---
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mis Estadías", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) { // Abrir menú
                            Icon(Icons.Default.Menu, "Menú", tint = Color.White)
                        }
                    },
                    actions = { IconButton(onClick = { onNavigateToProfile() }) { Icon(Icons.Default.Person, "Perfil", tint = Color.White) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = utezBlue)
                )
            }
        ) { paddingValues ->
            LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White).padding(paddingValues).padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Hola, Marlen.", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkText)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(paleYellow).padding(20.dp)) {
                        Column {
                            val cumplidas = actividades.count { it.isCumplida }
                            Text("$cumplidas de 20 actividades cumplidas", fontSize = 16.sp, color = darkText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(progress = { cumplidas / 20f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = progressDark, trackColor = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Se entregan hoy:", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = darkText)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(actividades) { actividad ->
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(paleYellow).padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(actividad.titulo, fontSize = 18.sp, color = darkText, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Fecha de entrega: Hoy 23:59", fontSize = 12.sp, color = darkText)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(if (actividad.isCumplida) utezBlue else Color.Gray)
                                        .clickable { if (!actividad.isCumplida) { actividadSeleccionada = actividad; showDialog = true } }
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text(if (actividad.isCumplida) "Cumplida" else "Pendiente", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Ver detalles", fontSize = 10.sp, color = darkText, modifier = Modifier.clickable { onNavigateToDetails(actividad.titulo) })
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}