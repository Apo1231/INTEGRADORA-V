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
import androidx.compose.runtime.Composable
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
    onOpenMenu: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val utezBlue = Color(0xFF146A9B)
    val darkText = Color(0xFF4A3C31)
    val redButton = Color(0xFFC62828)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Estadías", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                navigationIcon = { IconButton(onClick = onOpenMenu) { Icon(Icons.Default.Menu, "Menú", tint = Color.White) } },
                actions = { IconButton(onClick = { /* Ya estamos en el perfil */ }) { Icon(Icons.Default.Person, "Perfil", tint = Color.White) } },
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
        Column(
            modifier = Modifier.fillMaxSize().background(Color.White).padding(paddingValues).padding(horizontal = 24.dp).verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Sección 1
            ProfileSection("Información Personal") {
                ProfileRow("Nombre:", "García Tovar Marlen", "Edad:", "19")
                Spacer(modifier = Modifier.height(12.dp))
                ProfileRow("Teléfono:", "777 939-69-84", "", "")
            }

            // Sección 2
            ProfileSection("Contacto de emergencia") {
                ProfileRow("Parentesco:", "Mamá", "Edad:", "40")
                Spacer(modifier = Modifier.height(12.dp))
                ProfileRow("Teléfono:", "777 939-69-84", "", "")
            }

            // Sección 3
            ProfileSection("Información Escolar") {
                ProfileRow("Carrera:", "Desarrollo de Software\nMultiplataforma", "Division:", "DATID")
                Spacer(modifier = Modifier.height(12.dp))
                ProfileRow("Matrícula:", "20243DS195", "Cuatrimestre:", "5°")
            }

            // Sección 4
            ProfileSection("Información de estadías") {
                ProfileRow("Empresa:", "Softtek", "Asesor:", "Erick Pérez")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// --- Componentes Reutilizables para el Perfil ---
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