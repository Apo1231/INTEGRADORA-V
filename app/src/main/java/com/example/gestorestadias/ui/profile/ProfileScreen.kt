package com.example.gestorestadias.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenMenu: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val profile by viewModel.profileData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val utezBlue = Color(0xFF146A9B)
    val redButton = Color(0xFFC62828)

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                navigationIcon = { IconButton(onClick = onOpenMenu) { Icon(Icons.Default.Menu, "Menú", tint = Color.White) } },
                actions = { IconButton(onClick = { }) { Icon(Icons.Default.Person, "Perfil", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = utezBlue)
            )
        },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(24.dp), contentAlignment = Alignment.Center) {
                Button(
                    onClick = onNavigateBack,
                    colors = ButtonDefaults.buttonColors(containerColor = redButton),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(48.dp).width(160.dp)
                ) { Text("Volver atrás", color = Color.White) }
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = utezBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                ProfileSection("Información Personal") {
                    ProfileRow("Nombre:", profile?.fullName ?: "No registrado", "Edad:", profile?.age?.toString() ?: "N/A")
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileRow("Teléfono:", profile?.phone ?: "Sin teléfono", "Email:", profile?.email ?: "")
                }

                ProfileSection("Contacto de emergencia") {
                    ProfileRow("Nombre:", profile?.emergencyContactName ?: "N/A", "Relación:", profile?.emergencyContactRelation ?: "N/A")
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileRow("Teléfono:", profile?.emergencyContactPhone ?: "N/A", "", "")
                }

                ProfileSection("Información Escolar") {
                    ProfileRow("Carrera:", profile?.major ?: "N/A", "División:", profile?.division ?: "N/A")
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileRow("Matrícula:", profile?.matricula ?: "N/A", "Cuatri:", profile?.term ?: "N/A")
                }

                ProfileSection("Información de estadías") {
                    ProfileRow("Empresa:", profile?.companyName ?: "Pendiente", "Asesor:", profile?.advisorName ?: "No asignado")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// --- FUNCIONES COMPOSABLE AUXILIARES (Deben estar aquí para que no marquen error) ---

@Composable
fun ProfileSection(title: String, content: @Composable () -> Unit) {
    val darkText = Color(0xFF4A3C31)
    val paleYellow = Color(0xFFFAF6DA)
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText)
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(paleYellow).padding(16.dp)) {
            Column { content() }
        }
    }
}

@Composable
fun ProfileRow(label1: String, val1: String, label2: String, val2: String) {
    val darkText = Color(0xFF4A3C31)
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1.2f)) {
            Text(label1, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = darkText)
            Text(val1, fontSize = 14.sp, color = darkText)
        }
        if (label2.isNotEmpty()) {
            Column(modifier = Modifier.weight(0.8f)) {
                Text(label2, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = darkText)
                Text(val2, fontSize = 14.sp, color = darkText)
            }
        }
    }
}