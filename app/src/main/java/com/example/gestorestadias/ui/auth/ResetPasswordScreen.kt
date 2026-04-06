package com.example.gestorestadias.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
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

    LaunchedEffect(uiState) {
        if (uiState is VerifyState.Success) {
            viewModel.resetState()
            onNavigateToSuccess()
        }
    }

    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)

    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ... (Tu diseño de Logo y Título se mantiene igual)

        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it; localError = null },
            label = { Text("Contraseña nueva") }, // Cambiado placeholder por label para mejor UX
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = paleYellow, unfocusedContainerColor = paleYellow)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; localError = null },
            label = { Text("Repetir contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = paleYellow, unfocusedContainerColor = paleYellow)
        )

        val errorToShow = localError ?: (uiState as? VerifyState.Error)?.message
        errorToShow?.let {
            Text(it, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (newPassword.length < 3) {
                    localError = "La contraseña debe tener al menos 3 caracteres"
                } else if (newPassword != confirmPassword) {
                    localError = "Las contraseñas no coinciden"
                } else {
                    viewModel.resetPassword(email, code, newPassword)
                }
            },
            enabled = uiState !is VerifyState.Loading,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = utezBlue)
        ) {
            if (uiState is VerifyState.Loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                // TEXTO CORREGIDO AQUÍ
                Text("Actualizar contraseña", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Text("Cancelar", color = Color.Red, textDecoration = TextDecoration.Underline, modifier = Modifier.clickable { onCancel() })
    }
}