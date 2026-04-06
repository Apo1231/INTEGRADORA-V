package com.example.gestorestadias.core.utils

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatOracleDate(dateString: String?): String {
    if (dateString.isNullOrBlank()) return "Sin fecha"

    val cleanDate = dateString.trim()

    return try {
        // Intento 1: Parseo oficial de ISO (con la T y microsegundos)
        val dateTime = LocalDateTime.parse(cleanDate, DateTimeFormatter.ISO_DATE_TIME)
        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale("es", "MX"))
        dateTime.format(formatter)
    } catch (e: Exception) {
        // Intento 2: Si falla el parseo, limpiamos la T y los microsegundos manualmente
        // Esto quita la T, pone un espacio y corta todo lo que esté después del punto (.)
        cleanDate.replace("T", " ").substringBefore(".")
    }
}