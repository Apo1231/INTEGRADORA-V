package com.example.gestorestadias.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// ... (mismos imports)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResetPasswordScreen(
    viewModel: ResetPasswordViewModel,
    email: String,
    code: String,
    onNavigateToSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    val uiState by viewModel.uiState.collectAsState()

    // Colores oficiales UTEZ
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val utezGreen = Color(0xFF00AB84)

    LaunchedEffect(uiState) {
        if (uiState is VerifyState.Success) {
            viewModel.resetState()
            onNavigateToSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        contentAlignment = Alignment.Center // Esto centra el contenido del Box
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icono o Logo superior
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = utezBlue
            )

            Text(
                text = "Nueva Contraseña",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = utezBlue,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Campo: Nueva Contraseña
            OutlinedTextField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    localError = null
                },
                label = { Text("Contraseña nueva") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = paleYellow,
                    unfocusedContainerColor = paleYellow,
                    focusedBorderColor = utezBlue,
                    unfocusedBorderColor = Color.LightGray
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo: Confirmar Contraseña
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    localError = null
                },
                label = { Text("Confirmar contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = paleYellow,
                    unfocusedContainerColor = paleYellow,
                    focusedBorderColor = utezBlue,
                    unfocusedBorderColor = Color.LightGray
                )
            )

            // Manejo de errores dinámico
            val errorToShow = localError ?: (uiState as? VerifyState.Error)?.message
            if (errorToShow != null) {
                Text(
                    text = errorToShow,
                    color = Color.Red,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 12.dp),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Botón de Acción
            Button(
                onClick = {
                    when {
                        newPassword.length < 6 -> localError = "Mínimo 6 caracteres (Regla del servidor)"
                        newPassword != confirmPassword -> localError = "Las contraseñas no coinciden"
                        else -> viewModel.resetPassword(email, code, newPassword)
                    }
                },
                enabled = uiState !is VerifyState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = utezBlue)
            ) {
                if (uiState is VerifyState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("ACTUALIZAR CONTRASEÑA", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
        }

        // Botón cancelar al fondo
        Text(
            text = "Cancelar operación",
            color = Color.Gray,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .clickable { onCancel() }
        )
    }
}