package com.example.gestorestadias.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

data class ActividadSinEntregar(val titulo: String, val subtitulo: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SinEntregarScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (String) -> Unit
) {
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val redText = Color(0xFFC62828)
    val redButton = Color(0xFFC62828)

    val actividades = listOf(
        ActividadSinEntregar("Documento CDS", "Sin entregar"),
        ActividadSinEntregar("Practica 1", "Sin entregar"),
        ActividadSinEntregar("Avance Parte 2", "Sin entregar"),
        ActividadSinEntregar("Desarrollo del Proyecto", "Sin entregar")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Estadías", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                navigationIcon = { IconButton(onClick = { /* Menú global */ }) { Icon(Icons.Default.Menu, "Menú", tint = Color.White) } },
                actions = { IconButton(onClick = { /* Perfil */ }) { Icon(Icons.Default.Person, "Perfil", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = utezBlue)
            )
        },
        bottomBar = {
            // Solo dejamos el botón de volver atrás, expandido
            Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(24.dp)) {
                Button(
                    onClick = onNavigateBack,
                    colors = ButtonDefaults.buttonColors(containerColor = redButton),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Volver atrás", color = Color.White) }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(paddingValues).padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Actividades sin entregar", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkText)
            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(actividades) { actividad ->
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(paleYellow).padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(actividad.titulo, fontSize = 18.sp, color = darkText, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(actividad.subtitulo, fontSize = 12.sp, color = redText, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                // Aquí cambiamos a Gris y "Pendiente"
                                Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.Gray).padding(horizontal = 12.dp, vertical = 4.dp), contentAlignment = Alignment.Center) {
                                    Text("Pendiente", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Ver detalles", fontSize = 10.sp, color = darkText, modifier = Modifier.clickable { onNavigateToDetails(actividad.titulo) })
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}