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

// Modelo de datos para simular los comentarios
data class CommentUi(val id: Int, val autor: String, val texto: String, val isMine: Boolean)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ActivityDetailScreen(
    actividadTitulo: String,
    onNavigateBack: () -> Unit
) {
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val redButton = Color(0xFFC62828)
    val dialogBg = Color(0xFFA8C6D1)
    val userBubbleColor = Color(0xFFFDECB5)
    val advisorBubbleColor = Color.White

    // --- ESTADOS DE LA UI ---
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }

    // Estado para guardar los archivos seleccionados (simulado)
    var archivosAdjuntos by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // Lanzador para seleccionar Imágenes de la galería
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            archivosAdjuntos = archivosAdjuntos + uri
        }
        showAttachmentSheet = false // Cierra el menú inferior
    }

    // Lanzador para seleccionar Archivos (PDFs, Docs, etc.)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            archivosAdjuntos = archivosAdjuntos + uri
        }
        showAttachmentSheet = false // Cierra el menú inferior
    }

    // Estados de comentarios
    var showWriteCommentDialog by remember { mutableStateOf(false) }
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var commentToDelete by remember { mutableStateOf<CommentUi?>(null) }
    var newCommentText by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Lista simulada de comentarios
    var comentarios by remember { mutableStateOf(
        listOf(
            CommentUi(1, "Asesor", "Buen día, en seguida lo reviso.", false),
            CommentUi(2, "Tú", "Hola profesor, buenos días. Tuve problema con la actividad.", true)
        )
    )}

    // 1. Dialog: Confirmar "Cumplida"
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = dialogBg,
            title = { Text("¿Estas seguro que quieres completar esta actividad?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText, textAlign = TextAlign.Center) },
            confirmButton = {
                Button(onClick = { showConfirmDialog = false; onNavigateBack() }, colors = ButtonDefaults.buttonColors(containerColor = utezBlue)) { Text("Aceptar", color = Color.White) }
            },
            dismissButton = {
                Button(onClick = { showConfirmDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) { Text("Cancelar", color = Color.White) }
            }
        )
    }

    // 2. Dialog: Escribir Comentario
    if (showWriteCommentDialog) {
        AlertDialog(
            onDismissRequest = { showWriteCommentDialog = false },
            containerColor = dialogBg,
            title = { Text("Comentario", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText) },
            text = {
                OutlinedTextField(
                    value = newCommentText,
                    onValueChange = { newCommentText = it },
                    placeholder = { Text("Escribe aquí...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCommentText.isNotBlank()) {
                            val newId = (comentarios.maxOfOrNull { it.id } ?: 0) + 1
                            comentarios = comentarios + CommentUi(newId, "Tú", newCommentText, true)
                            newCommentText = ""
                            showWriteCommentDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = utezBlue)
                ) { Text("Enviar", color = Color.White) }
            },
            dismissButton = {
                Button(onClick = { showWriteCommentDialog = false; newCommentText = "" }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) { Text("Cancelar", color = Color.White) }
            }
        )
    }

    // 3. Dialog: Eliminar Comentario Específico
    if (showDeleteDialog && commentToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false; commentToDelete = null },
            containerColor = dialogBg,
            title = { Text("¿Estas seguro que quieres eliminar tu comentario?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkText, textAlign = TextAlign.Center) },
            confirmButton = {
                Button(
                    onClick = {
                        comentarios = comentarios.filterNot { it.id == commentToDelete?.id }
                        showDeleteDialog = false
                        commentToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = utezBlue)
                ) { Text("Aceptar", color = Color.White) }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog = false; commentToDelete = null }, colors = ButtonDefaults.buttonColors(containerColor = redButton)) { Text("Cancelar", color = Color.White) }
            }
        )
    }

    // 4. Bottom Sheet: Ver Comentarios
    if (showCommentsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCommentsSheet = false },
            sheetState = sheetState,
            containerColor = dialogBg
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text("Comentarios", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = darkText)
                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false).fillMaxHeight(0.6f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(comentarios) { comment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (comment.isMine) Arrangement.End else Arrangement.Start
                        ) {
                            var bubbleModifier = Modifier
                                .fillMaxWidth(0.8f)
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = if (comment.isMine) 16.dp else 0.dp, bottomEnd = if (comment.isMine) 0.dp else 16.dp))
                                .background(if (comment.isMine) userBubbleColor else advisorBubbleColor)

                            if (comment.isMine) {
                                bubbleModifier = bubbleModifier.then(
                                    Modifier.combinedClickable(
                                        onClick = { },
                                        onLongClick = {
                                            commentToDelete = comment
                                            showDeleteDialog = true
                                        }
                                    )
                                )
                            }

                            Box(modifier = bubbleModifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(if (comment.isMine) Color(0xFF4CAF50) else Color(0xFFE040FB)))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("${comment.autor}: ${comment.texto}", color = darkText, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { showCommentsSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = redButton),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) { Text("Volver atrás", color = Color.White) }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // 5. Bottom Sheet: Agregar Archivos (AHORA SÍ FUNCIONALES)
    if (showAttachmentSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachmentSheet = false }, containerColor = dialogBg) {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp, top = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                    imagePickerLauncher.launch("image/*") // Pide abrir la galería
                }) {
                    Icon(Icons.Default.Add, "Imágenes", tint = utezBlue, modifier = Modifier.size(32.dp))
                    Text("Agregar imágenes", color = utezBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.height(40.dp).width(1.dp).background(utezBlue))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                    filePickerLauncher.launch("*/*") // Pide abrir el explorador de archivos
                }) {
                    Icon(Icons.Default.Add, "Archivos", tint = utezBlue, modifier = Modifier.size(32.dp))
                    Text("Agregar archivos", color = utezBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // --- DISEÑO PRINCIPAL (SCAFFOLD) ---
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Estadías", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                navigationIcon = { IconButton(onClick = { /* Menú */ }) { Icon(Icons.Default.Menu, "Menú", tint = Color.White) } },
                actions = { IconButton(onClick = { /* Perfil */ }) { Icon(Icons.Default.Person, "Perfil", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = utezBlue)
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(paddingValues).padding(24.dp)) {
            Text("Detalles", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkText)
            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp)).background(paleYellow).padding(16.dp)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(actividadTitulo, fontSize = 18.sp, color = utezBlue, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Se entrega hoy a las 23:59.", fontSize = 12.sp, color = darkText)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Indicaciones:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = darkText)

                    Spacer(modifier = Modifier.weight(1f))

                    // --- SECCIÓN: COMENTARIOS ---
                    Divider(color = Color.LightGray, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Comentarios:", fontSize = 14.sp, color = darkText, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(Color(0xFF4CAF50)))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tú", fontSize = 14.sp, color = darkText)
                        }

                        Text(
                            text = "Ver comentarios",
                            fontSize = 12.sp,
                            color = darkText,
                            modifier = Modifier.clickable { showCommentsSheet = true },
                            textDecoration = TextDecoration.Underline
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- INDICADOR DE ARCHIVOS ADJUNTOS ---
            if (archivosAdjuntos.isNotEmpty()) {
                Text("Archivos listos para enviar:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = darkText)
                archivosAdjuntos.forEachIndexed { index, _ ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Icon(Icons.Default.AttachFile, "Archivo", tint = utezBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Documento adjunto ${index + 1}", fontSize = 12.sp, color = darkText)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(onClick = { showAttachmentSheet = true }, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = utezBlue), shape = RoundedCornerShape(24.dp)) { Icon(Icons.Default.Add, "Agregar", tint = Color.White) }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = { showWriteCommentDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp), border = BorderStroke(2.dp, utezBlue), shape = RoundedCornerShape(24.dp)) {
                Icon(Icons.Default.Edit, "Comentar", tint = Color.Black); Spacer(Modifier.width(8.dp)); Text("Escribe un comentario", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = { onNavigateBack() }, colors = ButtonDefaults.buttonColors(containerColor = redButton), shape = RoundedCornerShape(24.dp), modifier = Modifier.height(48.dp).weight(1f)) { Text("Volver atrás", color = Color.White) }
                Spacer(modifier = Modifier.width(16.dp))
                Button(onClick = { showConfirmDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = utezBlue), shape = RoundedCornerShape(24.dp), modifier = Modifier.height(48.dp).weight(1f)) { Text("Cumplida", color = Color.White) }
            }
        }
    }
}