package com.example.hotelcatalog.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hotelcatalog.viewmodel.ClimaViewModel

@Composable
fun ClimaCard(vm: ClimaViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    val datos = estado.datos
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Clima en Pereira", style = MaterialTheme.typography.titleLarge)
            when {
                estado.cargando -> LinearProgressIndicator(Modifier.fillMaxWidth())
                estado.error != null -> Text(estado.error.orEmpty())
                datos?.temperatura == null -> Text("No hay datos meteorológicos disponibles.")
                else -> {
                    val condicion = when (datos.codigo ?: -1) {
                        0 -> "Despejado"
                        1, 2, 3 -> "Parcialmente nublado o nublado"
                        45, 48 -> "Niebla"
                        in 51..67, in 80..82 -> "Lluvia o llovizna"
                        in 71..77, 85, 86 -> "Nieve"
                        95, 96, 99 -> "Tormenta"
                        else -> "Condición no disponible"
                    }
                    Text("${datos.temperatura} °C · $condicion", style = MaterialTheme.typography.titleMedium)
                    Text("Consulta el clima antes de salir del hotel.")
                }
            }
            Text("Fuente: Open-Meteo", style = MaterialTheme.typography.labelSmall)
            TextButton(onClick = vm::actualizar, enabled = !estado.cargando) { Text("Actualizar clima") }
        }
    }
}
