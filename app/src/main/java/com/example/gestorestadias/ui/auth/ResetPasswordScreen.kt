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

@Composable
fun ResetPasswordScreen(
    onNavigateToSuccess: () -> Unit,
    onCancel: () -> Unit // Para regresar al Login
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val logoBg = Color(0xFFF4F6F9)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(logoBg)
                .padding(horizontal = 32.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Home, contentDescription = "Logo", tint = utezBlue, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mis Estadías", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D253F))
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text("Restablecer contraseña", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = utezBlue)

        Spacer(modifier = Modifier.height(48.dp))

        // Campo: Contraseña nueva
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Contraseña nueva", color = darkText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                placeholder = { Text("Escribe aqui tu nueva contraseña", color = Color.Gray, fontSize = 14.sp) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = paleYellow, unfocusedContainerColor = paleYellow,
                    focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Campo: Repetir contraseña
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Repetir contraseña", color = darkText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = { Text("Escribe tu contraseña de nuevo", color = Color.Gray, fontSize = 14.sp) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = paleYellow, unfocusedContainerColor = paleYellow,
                    focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true
            )
        }

        errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it, color = Color.Red, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (newPassword == confirmPassword && newPassword.isNotBlank()) {
                    errorMessage = null
                    onNavigateToSuccess()
                } else {
                    errorMessage = "Las contraseñas no coinciden o están vacías"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = utezBlue),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.height(48.dp).width(200.dp)
        ) {
            Text("Cambiar contraseña", fontSize = 16.sp, color = Color.White)
        }

        Spacer(modifier = Modifier.weight(1f))

        // Botón Cancelar (Alineado a la derecha, en rojo y subrayado)
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = "Cancelar",
                color = Color(0xFFD32F2F), // Rojo
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onCancel() }
            )
        }
    }
}