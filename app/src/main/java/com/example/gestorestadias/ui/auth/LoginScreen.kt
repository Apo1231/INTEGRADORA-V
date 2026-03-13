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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToRecovery: () -> Unit
) {
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()
    val loginSuccess by viewModel.loginSuccess.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState() // <-- Nuevo estado

    // Colores extraídos de tu Figma
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val logoBg = Color(0xFFF4F6F9)

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) onNavigateToHome()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Tarjeta del Logo "Mis Estadías"
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(logoBg)
                .padding(horizontal = 32.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // TODO: Reemplazar este Icon por tu imagen png (painterResource)
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Logo",
                    tint = utezBlue,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mis Estadías",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D253F)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // 2. Título de Bienvenida
        Text(
            text = "Bienvenido!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = utezBlue
        )

        Spacer(modifier = Modifier.height(48.dp))

        // 3. Campo Correo
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Correo Institucional", color = darkText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { viewModel.email.value = it },
                placeholder = { Text("Escribe aqui tu correo institucional", color = Color.Gray, fontSize = 14.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                isError = errorMessage != null,
                enabled = !isLoading, // Se bloquea mientras carga
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = paleYellow,
                    unfocusedContainerColor = paleYellow,
                    errorContainerColor = paleYellow,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    errorBorderColor = Color.Red
                ),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Campo Contraseña
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Contraseña", color = darkText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { viewModel.password.value = it },
                placeholder = { Text("Escribe tu contraseña", color = Color.Gray, fontSize = 14.sp) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                isError = errorMessage != null,
                enabled = !isLoading, // Se bloquea mientras carga
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = paleYellow,
                    unfocusedContainerColor = paleYellow,
                    errorContainerColor = paleYellow,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    errorBorderColor = Color.Red
                ),
                singleLine = true
            )
        }

        // Mensaje de error
        errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it, // Usamos el texto que manda el ViewModel
                color = Color.Red,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 5. Botón Iniciar Sesión (Con estado de carga)
        Button(
            onClick = { viewModel.onLoginClick() },
            colors = ButtonDefaults.buttonColors(containerColor = utezBlue),
            shape = RoundedCornerShape(24.dp),
            enabled = !isLoading, // El botón se deshabilita mientras carga
            modifier = Modifier
                .fillMaxWidth(0.6f) // Hace el botón un poco más ancho
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Iniciar Sesión", fontSize = 16.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 6. Enlace de recuperar contraseña
        Text(
            text = "¿Olvidaste tu contraseña?",
            color = utezBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.clickable { if (!isLoading) onNavigateToRecovery() }
        )
    }
}