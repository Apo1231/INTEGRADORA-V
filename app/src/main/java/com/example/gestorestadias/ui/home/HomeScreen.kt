package com.example.gestorestadias.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.gestorestadias.domain.model.ActivityResponse
import com.example.gestorestadias.ui.home.viewmodels.ActivitiesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ActivitiesViewModel,
    onOpenMenu: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToDetails: (Long) -> Unit
) {
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val progressDark = Color(0xFF0D253F)
    val dialogBg = Color(0xFFA8C6D1)
    val redButton = Color(0xFFC62828)

    val actividadesPendientes by viewModel.pendingActivities.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val isRefreshing by viewModel.isRefreshing.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
    }

    var showDialog by remember { mutableStateOf(false) }
    var actividadSeleccionada by remember { mutableStateOf<ActivityResponse?>(null) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = dialogBg,
            shape = RoundedCornerShape(16.dp),
            title = { Text("¿Deseas marcar como entregada?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText, textAlign = TextAlign.Center) },
            confirmButton = {
                Button(
                    onClick = {
                        actividadSeleccionada?.id?.let { id ->
                            viewModel.markAsDelivered(id)
                        }
                        showDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = utezBlue)
                ) { Text("Aceptar", color = Color.White) }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) { Text("Cancelar", color = Color.White) }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MAMHF", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                navigationIcon = { IconButton(onClick = onOpenMenu) { Icon(Icons.Default.Menu, "Menú", tint = Color.White) } },
                actions = { IconButton(onClick = onNavigateToProfile) { Icon(Icons.Default.Person, "Perfil", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = utezBlue)
            )
        }
    ) { paddingValues ->
        if (isLoading && !isRefreshing) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = utezBlue) }
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refreshData() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("¡Hola de nuevo!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkText)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item {
                        val cumplidas = summary?.completed ?: 0
                        val total = summary?.total ?: 0
                        val progresoCalculado = if (total > 0) cumplidas.toFloat() / total.toFloat() else 0f

                        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(paleYellow).padding(20.dp)) {
                            Column {
                                Text("$cumplidas de $total actividades cumplidas", fontSize = 16.sp, color = darkText, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = { progresoCalculado },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = progressDark,
                                    trackColor = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Pendientes de entrega:", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = darkText)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (actividadesPendientes.isEmpty()) {
                        item {
                            Text("¡No tienes actividades pendientes! 🎉", color = Color.Gray, modifier = Modifier.fillMaxWidth().padding(top = 32.dp), textAlign = TextAlign.Center)
                        }
                    } else {
                        items(actividadesPendientes) { actividad ->
                            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(paleYellow).padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(actividad.title, fontSize = 18.sp, color = darkText, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Entrega: ${formatOracleDate(actividad.dueDate)}", fontSize = 12.sp, color = darkText)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.Gray)
                                                .clickable { actividadSeleccionada = actividad; showDialog = true }
                                                .padding(horizontal = 12.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) { Text("Pendiente", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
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
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}