package com.example.hotelcatalog.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import android.os.Bundle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import com.example.hotelcatalog.ui.theme.HotelAvailable
import com.example.hotelcatalog.ui.theme.HotelCatalogTheme
import com.example.hotelcatalog.ui.theme.HotelGold
import com.example.hotelcatalog.ui.theme.HotelReserved
import com.example.hotelcatalog.ui.theme.HotelUnavailable
import com.example.hotelcatalog.ui.theme.HotelWhite
import com.example.hotelcatalog.data.HotelDatabase
import com.example.hotelcatalog.data.HotelRepository
import com.example.hotelcatalog.viewmodel.HotelViewModel
import com.example.hotelcatalog.viewmodel.HotelViewModelFactory
import com.example.hotelcatalog.data.ReservaEntity
import java.util.Locale
import java.time.LocalDate
import java.time.format.DateTimeParseException
import com.example.hotelcatalog.R
import com.example.hotelcatalog.model.Habitacion
import com.example.hotelcatalog.ui.*
import com.example.hotelcatalog.ui.screens.*
import com.example.hotelcatalog.ui.components.*
import com.example.hotelcatalog.util.*

@Composable
fun FormularioEditarReservaDialog(
    reserva: ReservaEntity,
    onGuardar: (ReservaEntity) -> Unit,
    onCerrar: () -> Unit
) {
    var nombreHuesped by remember(reserva.id) {
        mutableStateOf(reserva.nombreHuesped)
    }

    var fechaEntrada by remember(reserva.id) {
        mutableStateOf(reserva.fechaEntrada)
    }

    var noches by remember(reserva.id) {
        mutableStateOf(calcularNochesReserva(reserva.fechaEntrada, reserva.fechaSalida).coerceAtLeast(1L).toString())
    }

    val fechaSalida = remember(fechaEntrada, noches) {
        val cantidad = noches.toIntOrNull()
        if (cantidad == null || cantidad <= 0) ""
        else runCatching { LocalDate.parse(fechaEntrada.trim()).plusDays(cantidad.toLong()).toString() }.getOrDefault("")
    }

    var errorFechas by remember(reserva.id) {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onCerrar,

        title = {
            Text("Editar reserva")
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombreHuesped,
                    onValueChange = {
                        nombreHuesped = it
                    },
                    label = {
                        Text("Nombre del huésped")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                SelectorFechaReserva(
                    fecha = fechaEntrada,
                    onFechaSeleccionada = {
                        fechaEntrada = it
                        errorFechas = null
                    }
                )

                OutlinedTextField(
                    value = noches,
                    onValueChange = {
                        noches = it
                        errorFechas = null
                    },
                    label = { Text("Cantidad de noches") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = noches.isNotEmpty() && (noches.toIntOrNull() ?: 0) <= 0,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = fechaSalida,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Fecha de salida automática") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorFechas?.let { mensaje ->
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    val error = validarFechasReserva(
                        fechaEntrada.trim(),
                        fechaSalida.trim()
                    )

                    if (error == null) {
                        onGuardar(
                            reserva.copy(
                                nombreHuesped = nombreHuesped.trim(),
                                fechaEntrada = fechaEntrada.trim(),
                                fechaSalida = fechaSalida.trim()
                            )
                        )
                    } else {
                        errorFechas = error
                    }
                },
                enabled =
                    nombreHuesped.isNotBlank() &&
                            fechaEntrada.isNotBlank() &&
                            fechaSalida.isNotBlank()
            ) {
                Text("Guardar cambios")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onCerrar
            ) {
                Text("Cancelar")
            }
        }
    )
}

