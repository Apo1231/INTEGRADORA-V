package com.example.gestorestadias.ui.auth

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RecoveryScreen(
    viewModel: RecoveryViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToVerifyCode: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()

    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val lightBlueBg = Color(0xFFA8C6D1)
    val logoBg = Color(0xFFF4F6F9)

    LaunchedEffect(uiState) {
        if (uiState is RecoveryState.Success) {
            viewModel.resetState()
            onNavigateToVerifyCode(email)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // --- LOGO (Arriba, centrado en su espacio) ---
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(logoBg).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Home, null, tint = utezBlue, modifier = Modifier.size(64.dp))
                    Text("Mis Estadías", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D253F))
                }
            }
        }

        // --- FORMULARIO (Abajo, centrado verticalmente en el área azul) ---
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1.4f),
            color = lightBlueBg,
            shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center // CENTRADO VERTICAL
            ) {
                Text("¿Olvidaste tu contraseña?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Ingresa tu correo institucional para recibir\nun código de verificación",
                    fontSize = 14.sp, color = utezBlue, textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = paleYellow,
                        unfocusedContainerColor = paleYellow,
                        focusedBorderColor = utezBlue,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                if (uiState is RecoveryState.Error) {
                    Text(
                        (uiState as RecoveryState.Error).message,
                        color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { viewModel.sendEmail(email) },
                    enabled = uiState !is RecoveryState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = utezBlue),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(50.dp).width(200.dp)
                ) {
                    if (uiState is RecoveryState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Enviar código", fontSize = 16.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onNavigateBack) {
                    Text("Volver al inicio", color = utezBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}