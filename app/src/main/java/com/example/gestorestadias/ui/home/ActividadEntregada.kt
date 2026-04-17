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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gestorestadias.core.utils.debounceClickable
import com.example.gestorestadias.core.utils.formatOracleDate
import com.example.gestorestadias.ui.home.viewmodels.ActivitiesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActividadEntregadaScreen(
    viewModel: ActivitiesViewModel,
    onOpenMenu: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (Long) -> Unit,
    onNavigateToProfile: () -> Unit // <- Agregado
) {
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val redButton = Color(0xFFC62828)

    val entregadas by viewModel.completedActivities.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val isRefreshing by viewModel.isRefreshing.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MAMHF", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                navigationIcon = { IconButton(onClick = onOpenMenu) { Icon(Icons.Default.Menu, "Menú", tint = Color.White) } },
                actions = { IconButton(onClick = onNavigateToProfile) { Icon(Icons.Default.Person, "Perfil", tint = Color.White) } }, // <- Agregada la acción
                colors = TopAppBarDefaults.topAppBarColors(containerColor = utezBlue)
            )
        },
        bottomBar = {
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
        if (isLoading && !isRefreshing) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = utezBlue)
            }
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refreshData() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(horizontal = 24.dp)) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Actividades entregadas", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkText)
                    Spacer(modifier = Modifier.height(24.dp))

                    if (entregadas.isEmpty()) {
                        Text("Aún no tienes actividades entregadas.", color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(entregadas) { actividad ->
                                Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(paleYellow).padding(16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(actividad.title, fontSize = 18.sp, color = darkText, fontWeight = FontWeight.Medium)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Entregado: ${formatOracleDate(actividad.dueDate)}", fontSize = 12.sp, color = darkText)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(utezBlue).padding(horizontal = 12.dp, vertical = 4.dp), contentAlignment = Alignment.Center) {
                                                Text("Cumplida", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))

                                            // Modificado: Se agregó el ícono y se mantuvo el debounceClickable
                                            Row(
                                                modifier = Modifier.debounceClickable { onNavigateToDetails(actividad.id) },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Visibility, contentDescription = "Ver detalles", tint = utezBlue, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Ver detalles",
                                                    fontSize = 11.sp,
                                                    color = utezBlue,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        }
    }
}