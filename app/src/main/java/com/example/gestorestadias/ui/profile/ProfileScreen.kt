package com.example.gestorestadias.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gestorestadias.domain.model.UpdateProfileRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenMenu: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val profile by viewModel.profileData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val updateSuccess by viewModel.updateSuccess.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val utezBlue = Color(0xFF146A9B)

    // ESTADO PARA CONTROLAR EL MODO EDICIÓN
    var isEditing by remember { mutableStateOf(false) }

    // --- ESTADOS LOCALES PARA LOS CAMPOS ---
    // Usamos remember(profile) para que se actualicen cuando el perfil cargue de la red
    var fullName by remember(profile) { mutableStateOf(profile?.fullName ?: "") }
    var age by remember(profile) { mutableStateOf(profile?.age?.toString() ?: "") }
    var phone by remember(profile) { mutableStateOf(profile?.phone ?: "") }
    var emergencyName by remember(profile) { mutableStateOf(profile?.emergencyContactName ?: "") }
    var emergencyPhone by remember(profile) { mutableStateOf(profile?.emergencyContactPhone ?: "") }
    var emergencyRelation by remember(profile) { mutableStateOf(profile?.emergencyContactRelation ?: "") }
    var major by remember(profile) { mutableStateOf(profile?.major ?: "") }
    var division by remember(profile) { mutableStateOf(profile?.division ?: "") }
    var matricula by remember(profile) { mutableStateOf(profile?.matricula ?: "") }
    var term by remember(profile) { mutableStateOf(profile?.term ?: "") }

    // Cargar perfil al iniciar
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    // Escuchar éxito de guardado
    LaunchedEffect(updateSuccess) {
        if (updateSuccess) {
            snackbarHostState.showSnackbar("Perfil actualizado con éxito")
            isEditing = false
            viewModel.clearStatus()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onOpenMenu) {
                        Icon(Icons.Default.Menu, "Menú", tint = Color.White)
                    }
                },
                actions = {
                    // BOTÓN DE ACCIÓN: EDITAR O GUARDAR
                    IconButton(onClick = {
                        if (isEditing) {
                            // Dentro del IconButton de la palomita (Check)
                            val request = UpdateProfileRequest(
                                fullName = fullName,
                                age = age.toIntOrNull(),
                                phone = phone,
                                emergencyContactName = emergencyName,
                                emergencyContactPhone = emergencyPhone,
                                emergencyContactRelation = emergencyRelation,
                                major = major,
                                division = division,
                                matricula = matricula,
                                term = term,
                                companyName = profile?.companyName, // Usamos el valor que ya tenía
                                advisorName = profile?.advisorName   // Usamos el valor que ya tenía
                            )
                            viewModel.saveProfile(request)
                        } else {
                            isEditing = true
                        }
                    }) {
                        Icon(
                            imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                            contentDescription = if (isEditing) "Guardar" else "Editar",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = utezBlue)
            )
        },
        bottomBar = {
            if (!isEditing) {
                Surface(shadowElevation = 8.dp) {
                    Box(Modifier.fillMaxWidth().background(Color.White).padding(16.dp), contentAlignment = Alignment.Center) {
                        Button(
                            onClick = onNavigateBack,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Volver al Inicio", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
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
                    .background(Color(0xFFF8F9FA))
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (isEditing) {
                    Text(
                        "Modo Edición Activado",
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        color = utezBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                errorMessage?.let {
                    Text(it, color = Color.Red, modifier = Modifier.padding(bottom = 8.dp))
                }

                // --- SECCIÓN 1: PERSONAL ---
                ProfileSection("Información Personal", Icons.Default.Person) {
                    EditableRow("Nombre completo", fullName, isEditing) { fullName = it }
                    ProfileRow("Email (No editable)", profile?.email ?: "No disponible")
                    Row(Modifier.fillMaxWidth()) {
                        Box(Modifier.weight(1f)) { EditableRow("Edad", age, isEditing) { age = it } }
                        Box(Modifier.weight(1f)) { EditableRow("Teléfono", phone, isEditing) { phone = it } }
                    }
                }

                // --- SECCIÓN 2: EMERGENCIA ---
                ProfileSection("Contacto de emergencia", Icons.Default.Warning) {
                    EditableRow("Nombre contacto", emergencyName, isEditing) { emergencyName = it }
                    Row(Modifier.fillMaxWidth()) {
                        Box(Modifier.weight(1f)) { EditableRow("Relación", emergencyRelation, isEditing) { emergencyRelation = it } }
                        Box(Modifier.weight(1f)) { EditableRow("Teléfono", emergencyPhone, isEditing) { emergencyPhone = it } }
                    }
                }

                // --- SECCIÓN 3: ESCOLAR ---
                ProfileSection("Información Escolar", Icons.Default.School) {
                    EditableRow("Carrera", major, isEditing) { major = it }
                    EditableRow("División", division, isEditing) { division = it }
                    Row(Modifier.fillMaxWidth()) {
                        Box(Modifier.weight(1f)) { EditableRow("Matrícula", matricula, isEditing) { matricula = it } }
                        Box(Modifier.weight(1f)) { EditableRow("Cuatrimestre", term, isEditing) { term = it } }
                    }
                }

                // --- SECCIÓN 4: ESTADÍAS (Solo Lectura) ---
                ProfileSection("Estadías Prof.", Icons.Default.Business) {
                    ProfileRow("Empresa asignada", profile?.companyName ?: "Pendiente")
                    ProfileRow("Asesor académico", profile?.advisorName ?: "No asignado")
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun ProfileSection(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    val utezBlue = Color(0xFF146A9B)
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = utezBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(title.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Black, color = utezBlue)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray)
            content()
        }
    }
}

@Composable
fun EditableRow(label: String, value: String, isEditing: Boolean, onValueChange: (String) -> Unit = {}) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        if (isEditing) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
        } else {
            Text(if (value.isEmpty()) "N/A" else value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3436))
        }
    }
}

@Composable
fun ProfileRow(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3436))
    }
}