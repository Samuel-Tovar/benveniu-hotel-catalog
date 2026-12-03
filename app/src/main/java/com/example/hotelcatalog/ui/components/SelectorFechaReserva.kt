package com.example.hotelcatalog.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorFechaReserva(fecha: String, onFechaSeleccionada: (String) -> Unit) {
    var mostrarCalendario by remember { mutableStateOf(false) }
    val hoy = LocalDate.now()
    val actual = runCatching { LocalDate.parse(fecha) }.getOrDefault(hoy)
    val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    Column {
        Text("Fecha de entrada")
        OutlinedButton(
            onClick = { mostrarCalendario = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("${actual.format(formato)} · Cambiar fecha")
        }
    }
    if (mostrarCalendario) {
        val minimo = hoy.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val inicial = if (actual.isBefore(hoy)) hoy else actual
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = inicial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= minimo
                override fun isSelectableYear(year: Int): Boolean = year >= hoy.year
            }
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(
                    enabled = estado.selectedDateMillis?.let { it >= minimo } == true,
                    onClick = {
                        estado.selectedDateMillis?.let {
                            onFechaSeleccionada(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                        }
                        mostrarCalendario = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estado, showModeToggle = false)
        }
    }
}
