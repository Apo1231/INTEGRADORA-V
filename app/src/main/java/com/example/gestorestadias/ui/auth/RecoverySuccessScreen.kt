package com.example.gestorestadias.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RecoverySuccessScreen(
    onNavigateToVerify: () -> Unit
) {
    val utezBlue = Color(0xFF146A9B)
    val lightBlueBg = Color(0xFFA8C6D1)
    val logoBg = Color(0xFFF4F6F9)
    val successGreen = Color(0xFF4CAF50) // Verde para la palomita

    Column(modifier = Modifier.fillMaxSize()) {
        // --- MITAD SUPERIOR (Idéntica) ---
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

        // --- MITAD INFERIOR ---
        Column(
            modifier = Modifier.fillMaxWidth().weight(1.2f).background(lightBlueBg)
                .padding(horizontal = 32.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Círculo Verde con Palomita
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .border(8.dp, successGreen, CircleShape)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Éxito",
                    tint = successGreen,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "¡Se envió el código exitosamente!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D253F)
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { onNavigateToVerify() },
                colors = ButtonDefaults.buttonColors(containerColor = utezBlue),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.height(48.dp).width(200.dp)
            ) {
                Text("Aceptar", fontSize = 16.sp, color = Color.White)
            }
        }
    }
}