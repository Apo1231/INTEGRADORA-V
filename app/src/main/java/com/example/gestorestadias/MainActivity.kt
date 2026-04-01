package com.example.gestorestadias

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.gestorestadias.core.utils.TokenManager // <-- IMPORTANTE
import com.example.gestorestadias.ui.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializamos el gestor del Token con el contexto de la app
        TokenManager.init(this)

        setContent {
            // Contenedor principal de Material Design 3
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                // Llamamos a nuestro sistema de navegación
                AppNavigation()
            }
        }
    }
}