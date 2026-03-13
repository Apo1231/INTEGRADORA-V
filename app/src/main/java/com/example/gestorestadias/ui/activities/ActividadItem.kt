package com.example.gestorestadias.ui.activities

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

// Modelo temporal para las listas
data class ActividadItem(val titulo: String, val subtitulo: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntregadasScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (String) -> Unit
) {
    val actividades = listOf(
        ActividadItem("Documento CDS", "Fecha de entrega: Hoy 23:59"),
        ActividadItem("Practica 1", "Fecha de entrega: Lunes 26 23:59"),
        ActividadItem("Avance Parte 2", "Fecha de entrega: Jueves 30 23:59"),
        ActividadItem("Desarrollo del Proyecto", "Fecha de entrega: Lunes 26 23:59"),
        ActividadItem("Reporte Mensual", "Fecha de entrega: Lunes 26 23:59")
    )
    
    ActivitiesListTemplate(
        tituloPantalla = "Actividades entregadas",
        actividades = actividades,
        isSinEntregar = false,
        onNavigateBack = onNavigateBack,
        onNavigateToDetails = onNavigateToDetails
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SinEntregarScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (String) -> Unit
) {
    val actividades = listOf(
        ActividadItem("Documento CDS", "Sin entregar"),
        ActividadItem("Practica 1", "Sin entregar"),
        ActividadItem("Avance Parte 2", "Sin entregar"),
        ActividadItem("Desarrollo del Proyecto", "Sin entregar"),
        ActividadItem("Reporte Mensual", "Sin entregar")
    )

    ActivitiesListTemplate(
        tituloPantalla = "Actividades sin entregar",
        actividades = actividades,
        isSinEntregar = true, // Esto pintará el texto de rojo
        onNavigateBack = onNavigateBack,
        onNavigateToDetails = onNavigateToDetails
    )
}

// --- PLANTILLA REUTILIZABLE PARA AMBAS PANTALLAS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivitiesListTemplate(
    tituloPantalla: String,
    actividades: List<ActividadItem>,
    isSinEntregar: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (String) -> Unit
) {
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val redText = Color(0xFFC62828)
    val redButton = Color(0xFFC62828)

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
            // Botones inferiores fijos
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = onNavigateBack,
                    colors = ButtonDefaults.buttonColors(containerColor = redButton),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(48.dp).weight(1f)
                ) { Text("Volver atrás", color = Color.White) }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = { /* Acción masiva si aplica */ },
                    colors = ButtonDefaults.buttonColors(containerColor = utezBlue),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(48.dp).weight(1f)
                ) { Text("Cumplida", color = Color.White) }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().background(Color.White).padding(paddingValues).padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(tituloPantalla, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkText)
            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(actividades) { actividad ->
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(paleYellow).padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(actividad.titulo, fontSize = 18.sp, color = darkText, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                // Si es Sin Entregar, el texto es rojo; si no, es oscuro normal
                                Text(actividad.subtitulo, fontSize = 12.sp, color = if (isSinEntregar) redText else darkText, fontWeight = if (isSinEntregar) FontWeight.Bold else FontWeight.Normal)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(utezBlue).padding(horizontal = 12.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("Cumplida", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Ver detalles", fontSize = 10.sp, color = darkText, modifier = Modifier.clickable { onNavigateToDetails(actividad.titulo) })
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) } // Espacio al final de la lista
            }
        }
    }
}