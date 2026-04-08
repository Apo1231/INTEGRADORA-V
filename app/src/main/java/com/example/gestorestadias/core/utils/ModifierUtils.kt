package com.example.gestorestadias.core.utils

import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

/**
 * Un modificador 'clickable' que previene los dobles o triples clicks rápidos.
 * Perfecto para evitar errores de navegación (ej. abrir la misma pantalla 2 veces).
 */
fun Modifier.debounceClickable(
    debounceInterval: Long = 1000L, // Bloquea clicks durante 1 segundo
    onClick: () -> Unit
): Modifier = composed {
    var lastClickTime by remember { mutableLongStateOf(0L) }

    clickable {
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastClickTime > debounceInterval) {
            lastClickTime = currentTime
            onClick()
        }
    }
}