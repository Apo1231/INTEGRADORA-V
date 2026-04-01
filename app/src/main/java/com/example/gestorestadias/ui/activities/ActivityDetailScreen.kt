package com.example.gestorestadias.ui.activities

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ActivityDetailScreen(
    viewModel: ActivityDetailViewModel,
    activityId: Long,
    onNavigateBack: () -> Unit
) {
    val activity by viewModel.activityDetail.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val redButton = Color(0xFFC62828)
    val dialogBg = Color(0xFFA8C6D1)

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showWriteCommentDialog by remember { mutableStateOf(false) }
    var newCommentText by remember { mutableStateOf("") }

    LaunchedEffect(activityId) {
        viewModel.loadActivityData(activityId)
    }

    // 1. Dialog: Confirmar "Cumplida"
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = dialogBg,
            title = { Text("¿Deseas marcar como entregada?", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) },
            confirmButton = {
                Button(onClick = {
                    viewModel.markAsDelivered(activityId) // Acción Real
                    showConfirmDialog = false
                }, colors = ButtonDefaults.buttonColors(containerColor = utezBlue)) { Text("Aceptar") }
            },
            dismissButton = {
                Button(onClick = { showConfirmDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) { Text("Cancelar") }
            }
        )
    }

    // 2. Dialog: Escribir Comentario
    if (showWriteCommentDialog) {
        AlertDialog(
            onDismissRequest = { showWriteCommentDialog = false },
            containerColor = dialogBg,
            title = { Text("Nuevo Comentario", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newCommentText,
                    onValueChange = { newCommentText = it },
                    placeholder = { Text("Escribe aquí...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newCommentText.isNotBlank()) {
                        viewModel.sendComment(activityId, newCommentText) // Acción Real
                        newCommentText = ""
                        showWriteCommentDialog = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = utezBlue)) { Text("Enviar") }
            },
            dismissButton = {
                Button(onClick = { showWriteCommentDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) { Text("Cancelar") }
            }
        )
    }

    // (Estructura de Scaffold y BottomSheet adaptada para usar la lista 'comments' del ViewModel)
    Scaffold(
        topBar = { /* ... igual al anterior ... */ }
    ) { paddingValues ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = utezBlue) }
        } else {
            Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(paddingValues).padding(24.dp)) {
                Text("Detalles de Actividad", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkText)

                Box(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp)).background(paleYellow).padding(16.dp)) {
                    Column {
                        Text(activity?.title ?: "Cargando...", fontSize = 18.sp, color = utezBlue, fontWeight = FontWeight.Bold)
                        Text("Entrega: ${activity?.dueDate ?: ""}", fontSize = 12.sp, color = darkText)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Indicaciones:", fontWeight = FontWeight.Bold)
                        Text(activity?.description ?: "Sin descripción proporcionada.")

                        Spacer(modifier = Modifier.weight(1f))
                        Text("Estado actual: ${activity?.status ?: ""}", fontWeight = FontWeight.Bold, color = utezBlue)
                        Text("Ver comentarios", Modifier.clickable { showCommentsSheet = true }, textDecoration = TextDecoration.Underline)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botones de acción
                OutlinedButton(onClick = { showWriteCommentDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Edit, null); Spacer(Modifier.width(8.dp)); Text("Comentar")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onNavigateBack, Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = redButton)) { Text("Volver") }
                    Spacer(Modifier.width(16.dp))
                    Button(onClick = { showConfirmDialog = true }, Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = utezBlue)) { Text("Cumplida") }
                }
            }
        }
    }
}