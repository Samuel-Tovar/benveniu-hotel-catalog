package com.example.hotelcatalog.ui.screens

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
fun ReservasScreen(
    habitaciones: List<Habitacion>,
    habitacionesReservadas: Set<String>,
    reservasGuardadas: List<ReservaEntity>,
    noches: Int,
    onCancelarReserva: (Habitacion) -> Unit,
    onEditarReserva: (ReservaEntity) -> Unit,
    onEliminarReserva: (ReservaEntity) -> Unit,
    onIrHabitaciones: () -> Unit
) {


    var evidencia by remember { mutableStateOf<ReservaEntity?>(null) }
    evidencia?.let { reserva ->
        com.example.hotelcatalog.camera.EvidenciaDialog(reserva) { evidencia = null }
    }

    // =================================================
    // HABITACIONES RESERVADAS
    // =================================================

    val reservas =
        habitaciones.filter {

            it.nombre in habitacionesReservadas
        }


    // =================================================
    // TOTAL GENERAL
    // =================================================


    val reservasActivas = reservasGuardadas.filter {
        it.estado == "Activa"
    }

    val reservasCanceladas = reservasGuardadas.filter {
        it.estado == "Cancelada"
    }

    var mostrarHistorial by remember {
        mutableStateOf(false)
    }

    val reservasMostradas = if (mostrarHistorial) {
        reservasCanceladas
    } else {
        reservasActivas
    }

    val cantidadMostrada = reservasMostradas.size

    val nochesMostradas = reservasMostradas.sumOf { reserva ->
        calcularNochesReserva(
            reserva.fechaEntrada,
            reserva.fechaSalida
        ).toInt()
    }

    val totalMostrado = reservasMostradas.sumOf { reserva ->
        val precioHabitacion = habitaciones.find { habitacion ->
            val id = when (habitacion.nombre) {
                "Habitación Individual" -> 1
                "Habitación Doble" -> 2
                "Habitación Matrimonial" -> 3
                "Habitación Familiar" -> 4
                "Suite Junior" -> 5
                "Suite Presidencial" -> 6
                else -> 0
            }
            id == reserva.habitacionId
        }?.precio ?: 0

        precioHabitacion * calcularNochesReserva(
            reserva.fechaEntrada,
            reserva.fechaSalida
        ).toInt()
    }

    val totalNoches: Int = reservasActivas.sumOf { reserva ->
        calcularNochesReserva(
            reserva.fechaEntrada,
            reserva.fechaSalida
        ).toInt()
    }

    val totalGeneral: Int = reservasActivas.sumOf { reserva ->

        val habitacion = habitaciones.find { habitacion ->
            val habitacionId = when (habitacion.nombre) {
                "Habitación Individual" -> 1
                "Habitación Doble" -> 2
                "Habitación Matrimonial" -> 3
                "Habitación Familiar" -> 4
                "Suite Junior" -> 5
                "Suite Presidencial" -> 6
                else -> 0
            }

            habitacionId == reserva.habitacionId
        }

        val nochesReserva = calcularNochesReserva(
            reserva.fechaEntrada,
            reserva.fechaSalida
        ).toInt()

        (habitacion?.precio ?: 0) * nochesReserva
    }

    // =================================================
    // INTERFAZ
    // =================================================

    LazyColumn(
        modifier =
            Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(18.dp)
    ) {


        // =================================================
        // ENCABEZADO
        // =================================================

        item {

            Text(
                text =
                    "Mis reservas",

                style =
                    MaterialTheme.typography.headlineSmall,

                fontWeight =
                    FontWeight.Bold,

                color =
                    MaterialTheme.colorScheme.onBackground
            )


            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )


            Text(
                text =
                    "Consulta las habitaciones seleccionadas.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }


        // =================================================
        // SIN RESERVAS
        // =================================================

        if (
            reservasGuardadas.isEmpty()
        ) {

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(

                            containerColor =
                                MaterialTheme.colorScheme.surface
                        ),

                    shape =
                        RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        Text(
                            text =
                                "Aún no tienes habitaciones reservadas.",

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        Button(
                            onClick =
                                onIrHabitaciones,

                            colors =
                                ButtonDefaults.buttonColors(

                                    containerColor =
                                        MaterialTheme.colorScheme.primary,

                                    contentColor =
                                        MaterialTheme.colorScheme.onPrimary
                                )
                        ) {

                            Text(
                                text =
                                    "Explorar habitaciones"
                            )
                        }
                    }
                }
            }

        } else {


            // =================================================
            // RESUMEN
            // =================================================

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(

                            containerColor =
                                MaterialTheme.colorScheme.surface
                        ),

                    shape =
                        RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text =
                                if (mostrarHistorial) "Resumen del historial"
                                else "Resumen de reservas activas",

                            style =
                                MaterialTheme.typography.titleLarge,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )


                        Text(
                            text =
                                "Reservas: $cantidadMostrada",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )



                        Text(
                            text = "Noches registradas: $nochesMostradas",
                            color = MaterialTheme.colorScheme.onSurface
                        )



                        Text(
                            text =
                                "Valor total: ${formatearPrecio(totalMostrado)} COP",

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            mostrarHistorial = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!mostrarHistorial)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (!mostrarHistorial)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Activas")
                    }

                    Button(
                        onClick = {
                            mostrarHistorial = true
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (mostrarHistorial)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (mostrarHistorial)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Historial")
                    }
                }
            }


            // =================================================
            // CARDS DE RESERVAS
            // =================================================

            if (reservasMostradas.isEmpty()) {
                item {
                    Text(
                        text = if (mostrarHistorial)
                            "No tienes reservas canceladas."
                        else
                            "No tienes reservas activas.",

                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            items(reservasMostradas) { reserva ->

                val habitacion = habitaciones.find { habitacion ->
                    val habitacionId = when (habitacion.nombre) {
                        "Habitación Individual" -> 1
                        "Habitación Doble" -> 2
                        "Habitación Matrimonial" -> 3
                        "Habitación Familiar" -> 4
                        "Suite Junior" -> 5
                        "Suite Presidencial" -> 6
                        else -> 0
                    }

                    habitacionId == reserva.habitacionId
                }

                if (habitacion != null) {

                    val nochesReserva = calcularNochesReserva(
                        reserva.fechaEntrada,
                        reserva.fechaSalida
                    )

                    HabitacionCard(
                        habitacion = habitacion,
                        noches = nochesReserva.toInt(),
                        reservada = !mostrarHistorial,
                        onCambiarReserva = {
                            if (!mostrarHistorial) {
                                onCancelarReserva(habitacion)
                            }
                        },
                        reserva = reserva,
                        onEditarReserva = if (!mostrarHistorial) {
                            { onEditarReserva(reserva) }
                        } else {
                            null
                        },
                        onEliminarReserva = {
                            onEliminarReserva(reserva)
                        },
                        mostrarBotonReserva = !mostrarHistorial
                    )
                    TextButton(onClick = { evidencia = reserva }, modifier = Modifier.fillMaxWidth()) {
                        Text("Evidencias fotográficas")
                    }
                }
            }
        }
    }
}


// =====================================================
// CARD REUTILIZABLE
// =====================================================


