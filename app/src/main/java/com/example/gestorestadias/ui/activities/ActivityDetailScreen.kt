package com.example.gestorestadias.ui.activities

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler // <- IMPORTANTE PARA ABRIR ENLACES
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gestorestadias.core.utils.formatOracleDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ActivityDetailScreen(
    viewModel: ActivityDetailViewModel,
    activityId: Long,
    onNavigateBack: () -> Unit
) {
    val activity by viewModel.activityDetail.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val attachments by viewModel.attachments.collectAsState() // <- ESCUCHAMOS ARCHIVOS
    val isLoading by viewModel.isLoading.collectAsState()

    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current // <- HERRAMIENTA PARA ABRIR LINKS EN EL NAVEGADOR

    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val redButton = Color(0xFFC62828)
    val dialogBg = Color(0xFFA8C6D1)

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showWriteCommentDialog by remember { mutableStateOf(false) }
    var newCommentText by remember { mutableStateOf("") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.uploadEvidence(activityId, it, context)
            // Ocultamos el diálogo automático para que solo se suba el archivo y se refresque la lista
        }
    }

    LaunchedEffect(activityId) {
        viewModel.loadActivityData(activityId)
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = dialogBg,
            title = { Text("¿Deseas marcar como entregada?", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) },
            confirmButton = {
                Button(onClick = {
                    viewModel.markAsDelivered(activityId)
                    showConfirmDialog = false
                }, colors = ButtonDefaults.buttonColors(containerColor = utezBlue)) {
                    Text("Aceptar", color = Color.White)
                }
            },
            dismissButton = {
                Button(onClick = { showConfirmDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) {
                    Text("Cancelar", color = Color.White)
                }
            }
        )
    }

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
                        viewModel.sendComment(activityId, newCommentText)
                        newCommentText = ""
                        showWriteCommentDialog = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = utezBlue)) {
                    Text("Enviar", color = Color.White)
                }
            },
            dismissButton = {
                Button(onClick = { showWriteCommentDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) {
                    Text("Cancelar", color = Color.White)
                }
            }
        )
    }

    if (showCommentsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCommentsSheet = false },
            containerColor = Color.White
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text("Comentarios", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = utezBlue)
                Spacer(modifier = Modifier.height(16.dp))
                if (comments.isEmpty()) {
                    Text("Aún no hay comentarios.", color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(32.dp))
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(comments) { comment ->
                            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(paleYellow).padding(12.dp)) {
                                Column {
                                    Text(text = comment.content, color = darkText, fontSize = 14.sp)
                                    Text(text = formatOracleDate(comment.createdAt), color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(32.dp)) }
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalles", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = utezBlue)
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = utezBlue) }
        } else {
            Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(paddingValues).padding(24.dp)) {
                Text("Detalles de Actividad", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkText)
                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp)).background(paleYellow).padding(16.dp)) {
                    // Agregamos scroll por si la descripción o la lista de archivos es muy larga
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Text(activity?.title ?: "Cargando...", fontSize = 18.sp, color = utezBlue, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("Entrega: ${formatOracleDate(activity?.dueDate)}", fontSize = 13.sp, color = darkText)

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Indicaciones:", fontWeight = FontWeight.Bold)
                        Text(activity?.description ?: "Sin descripción proporcionada.")

                        // --- NUEVO: LISTA DE ARCHIVOS ADJUNTOS ---
                        if (attachments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text("Evidencias Adjuntas:", fontWeight = FontWeight.Bold, color = utezBlue)
                            Spacer(modifier = Modifier.height(8.dp))

                            attachments.forEach { file ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        // Al dar clic, el teléfono intentará abrir el PDF en el navegador
                                        .clickable { uriHandler.openUri(file.fileUrl) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = utezBlue)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(file.fileName ?: "Archivo adjunto", fontSize = 13.sp, color = darkText, maxLines = 1)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f, fill = false))
                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            color = if (activity?.status == "PENDING") Color(0xFFFFE082) else Color(0xFFC8E6C9),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (activity?.status == "PENDING") "PENDIENTE" else "ENTREGADA",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = darkText
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Ver comentarios (${comments.size})",
                            modifier = Modifier.clickable { showCommentsSheet = true }.padding(vertical = 4.dp),
                            textDecoration = TextDecoration.Underline,
                            color = utezBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (activity?.status == "PENDING") {
                    OutlinedButton(
                        onClick = { filePickerLauncher.launch("application/pdf,image/*") },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.AttachFile, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Adjuntar Evidencia", color = utezBlue)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedButton(onClick = { showWriteCommentDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Edit, null); Spacer(Modifier.width(8.dp)); Text("Añadir comentario")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onNavigateBack, Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = redButton)) {
                        Text("Cerrar", color = Color.White)
                    }

                    if (activity?.status == "PENDING") {
                        Spacer(Modifier.width(16.dp))
                        Button(
                            onClick = { showConfirmDialog = true },
                            Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = utezBlue)
                        ) {
                            Text("Entregar", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}