package com.example.gestorestadias.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun VerifyCodeScreen(
    viewModel: VerifyCodeViewModel,
    email: String,
    onNavigateToResetPassword: (String) -> Unit
) {
    var otpCode by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val otpLength = 4

    val utezBlue = Color(0xFF146A9B)
    val lightBlueBg = Color(0xFFA8C6D1)
    val logoBg = Color(0xFFF4F6F9)

    // Cuando el backend confirma que el código es válido, navegamos pasando el código
    LaunchedEffect(uiState) {
        if (uiState is VerifyState.Success) {
            viewModel.resetState()
            onNavigateToResetPassword(otpCode)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f).background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(logoBg)
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Home, contentDescription = "Logo", tint = utezBlue, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Mis Estadías", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D253F))
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1.2f).background(lightBlueBg)
                .padding(horizontal = 32.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            BasicTextField(
                value = otpCode,
                onValueChange = {
                    if (it.length <= otpLength) {
                        otpCode = it
                        if (uiState is VerifyState.Error) viewModel.resetState()
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                decorationBox = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        repeat(otpLength) { index ->
                            val char = when {
                                index >= otpCode.length -> ""
                                else -> otpCode[index].toString()
                            }
                            val borderColor = if (uiState is VerifyState.Error) Color.Red else Color.Black

                            Box(
                                modifier = Modifier.size(50.dp, 60.dp).border(2.dp, borderColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(char, fontSize = 24.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            )

            if (uiState is VerifyState.Error) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = (uiState as VerifyState.Error).message, color = Color.Red, fontSize = 14.sp, textAlign = TextAlign.Center)
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = "Escribe el código que hemos\nenviado a tu correo electrónico\n$email",
                fontSize = 14.sp, color = utezBlue, textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { viewModel.verifyCode(email, otpCode) },
                enabled = uiState !is VerifyState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = utezBlue),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.height(48.dp).width(200.dp)
            ) {
                if (uiState is VerifyState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Verificar código", fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }
}