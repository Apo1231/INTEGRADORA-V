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
    onNavigateBack: () -> Unit,
    onNavigateToVerifyCode: () -> Unit // Simularemos el paso a la siguiente pantalla
) {
    var email by remember { mutableStateOf("") }

    // Colores extraídos de tu Figma
    val utezBlue = Color(0xFF146A9B)
    val paleYellow = Color(0xFFFAF6DA)
    val darkText = Color(0xFF4A3C31)
    val logoBg = Color(0xFFF4F6F9)
    val lightBlueBg = Color(0xFFA8C6D1) // El azul clarito de la mitad inferior

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // --- MITAD SUPERIOR (Blanca con el logo desenfocado/normal) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f) // Toma la mitad de la pantalla
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            // Tarjeta del Logo "Mis Estadías"
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(logoBg)
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
        }

        // --- MITAD INFERIOR (Azul claro con el formulario) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f) // Toma un poquito más de la mitad para que quepa todo
                .background(lightBlueBg)
                .padding(horizontal = 32.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Olvide mi contraseña",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Ingresa un correo electrónico donde enviaremos\nun código de recueperacion",
                fontSize = 14.sp,
                color = utezBlue,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Campo Correo electrónico
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Correo electrónico", color = darkText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("Escribe aqui tu correo", color = Color.Gray, fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = paleYellow,
                        unfocusedContainerColor = paleYellow,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Botón Enviar código
            Button(
                onClick = { onNavigateToVerifyCode() },
                colors = ButtonDefaults.buttonColors(containerColor = utezBlue),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(48.dp)
                    .width(200.dp)
            ) {
                Text("Enviar código", fontSize = 16.sp, color = Color.White)
            }
        }
    }
}