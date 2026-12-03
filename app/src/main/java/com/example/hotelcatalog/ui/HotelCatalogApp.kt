package com.example.hotelcatalog.ui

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
fun HotelCatalogApp(
    hotelViewModel: HotelViewModel,
    usuarioId: String,
    onCerrarSesion: () -> Unit,
    nombreUsuario: String = "Huésped"
) {

    val temaSistemaOscuro = isSystemInDarkTheme()

    var temaOscuro by remember {
        mutableStateOf(temaSistemaOscuro)
    }


    var automatico by remember { mutableStateOf(false) }
    val luz = com.example.hotelcatalog.sensors.rememberSensorReading(android.hardware.Sensor.TYPE_LIGHT)
    val lux = luz.values.firstOrNull()
    LaunchedEffect(automatico, lux) {
        if (automatico && lux != null) {
            if (lux < 50f) temaOscuro = true
            else if (lux > 150f) temaOscuro = false
        }
    }
    HotelCatalogTheme(
        darkTheme = temaOscuro
    ) {

        BenveniuHotelApp(
            temaOscuro = temaOscuro,
            hotelViewModel = hotelViewModel,
            usuarioId = usuarioId,
            onCerrarSesion = onCerrarSesion,
            nombreUsuario = nombreUsuario,

            modoAutomatico = automatico,
            sensorDisponible = luz.available,
            onModoAutomatico = { automatico = !automatico },
            onCambiarTema = {
                automatico = false
                temaOscuro = !temaOscuro
            }
        )
    }
}


// =====================================================
// APLICACIÓN PRINCIPAL
// =====================================================

@Composable
fun BenveniuHotelApp(
    temaOscuro: Boolean,
    hotelViewModel: HotelViewModel,
    onCambiarTema: () -> Unit,
    modoAutomatico: Boolean,
    sensorDisponible: Boolean,
    onModoAutomatico: () -> Unit,
    usuarioId: String,
    onCerrarSesion: () -> Unit,
    nombreUsuario: String = "Huésped"
) {

    val navController = rememberNavController()
    LaunchedEffect(hotelViewModel) {
        hotelViewModel.cargarHabitacionesIniciales()
    }

    var habitacionParaReservar by remember {
        mutableStateOf<Habitacion?>(null)
    }

    var reservaParaEditar by remember {
        mutableStateOf<ReservaEntity?>(null)
    }

    var reservaParaEliminar by remember {
        mutableStateOf<ReservaEntity?>(null)
    }


    // =================================================
    // ESTADO COMPARTIDO
    // =================================================

    var noches by remember {
        mutableStateOf(1)
    }



    val reservasGuardadas by hotelViewModel.reservas.collectAsState()

    val habitacionesReservadas = reservasGuardadas
        .filter { it.estado == "Activa" }
        .mapNotNull { reserva ->
            when (reserva.habitacionId) {
                1 -> "Habitación Individual"
                2 -> "Habitación Doble"
                3 -> "Habitación Matrimonial"
                4 -> "Habitación Familiar"
                5 -> "Suite Junior"
                6 -> "Suite Presidencial"
                else -> null
            }
        }
        .toSet()



    // =================================================
    // COLECCIÓN DE HABITACIONES
    // =================================================

    val habitaciones = listOf(

        Habitacion(
            nombre = "Habitación Individual",
            categoria = "Individual",
            descripcion = "1 cama individual • WiFi • TV • Baño privado",
            precio = 120000,
            capacidad = "1 persona",
            disponible = true,
            destacada = false,
            imagen = R.drawable.habitacion_individual
        ),

        Habitacion(
            nombre = "Habitación Doble",
            categoria = "Doble",
            descripcion = "2 camas • WiFi • TV • Aire acondicionado",
            precio = 180000,
            capacidad = "2 personas",
            disponible = true,
            destacada = false,
            imagen = R.drawable.habitacion_doble
        ),

        Habitacion(
            nombre = "Habitación Matrimonial",
            categoria = "Matrimonial",
            descripcion = "Cama doble • WiFi • TV • Minibar",
            precio = 210000,
            capacidad = "2 personas",
            disponible = false,
            destacada = false,
            imagen = R.drawable.habitacion_matrimonial
        ),

        Habitacion(
            nombre = "Habitación Familiar",
            categoria = "Familiar",
            descripcion = "3 camas • WiFi • TV • Desayuno incluido",
            precio = 280000,
            capacidad = "4 personas",
            disponible = true,
            destacada = false,
            imagen = R.drawable.habitacion_familiar
        ),

        Habitacion(
            nombre = "Suite Junior",
            categoria = "Suites",
            descripcion = "Cama Queen • WiFi • Minibar • Zona de descanso",
            precio = 350000,
            capacidad = "2 personas",
            disponible = true,
            destacada = false,

            // Imagen temporal
            imagen = R.drawable.suite_junior_con_vista_panoramica
        ),

        Habitacion(
            nombre = "Suite Presidencial",
            categoria = "Suites",
            descripcion = "Cama King • Jacuzzi • Balcón • Sala privada",
            precio = 450000,
            capacidad = "2 personas",
            disponible = true,
            destacada = true,
            imagen = R.drawable.suite_presidencial
        )
    )

    reservaParaEditar?.let { reserva ->
        FormularioEditarReservaDialog(
            reserva = reserva,
            onGuardar = { reservaActualizada ->

                hotelViewModel.actualizarReserva(reservaActualizada)

                reservaParaEditar = null
            },
            onCerrar = {
                reservaParaEditar = null
            }
        )
    }

    reservaParaEliminar?.let { reserva ->

        AlertDialog(
            onDismissRequest = {
                reservaParaEliminar = null
            },

            title = {
                Text("Eliminar reserva")
            },

            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar " +
                            "la reserva de ${reserva.nombreHuesped}? " +
                            "Esta acción no se puede deshacer."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        hotelViewModel.eliminarReserva(reserva)
                        reservaParaEliminar = null
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        reservaParaEliminar = null
                    }
                ) {
                    Text("Volver")
                }
            }
        )
    }


    habitacionParaReservar?.let { habitacion ->

        FormularioReservaDialog(
            nombreHabitacion = habitacion.nombre,
            noches = noches,

            onConfirmar = { nombre, entrada, salida ->

                val habitacionId = when (habitacion.nombre) {
                    "Habitación Individual" -> 1
                    "Habitación Doble" -> 2
                    "Habitación Matrimonial" -> 3
                    "Habitación Familiar" -> 4
                    "Suite Junior" -> 5
                    "Suite Presidencial" -> 6
                    else -> 0
                }

                if (habitacionId != 0) {

                    hotelViewModel.insertarReserva(
                        ReservaEntity(
                            habitacionId = habitacionId,
                            nombreHuesped = nombre,
                            fechaEntrada = entrada,
                            fechaSalida = salida,
                            estado = "Activa"
                        )
                    )
                }

                habitacionParaReservar = null
            },

            onCerrar = {
                habitacionParaReservar = null
            }
        )
    }


    // =================================================
    // SCAFFOLD PRINCIPAL
    // =================================================

    val ocupado by hotelViewModel.ocupado.collectAsState()
    val errorRed by hotelViewModel.error.collectAsState()
    if (errorRed != null) {
        AlertDialog(onDismissRequest = { hotelViewModel.limpiarError() }, title = { Text("Error de conexión") }, text = { Text(errorRed.orEmpty()) }, confirmButton = { TextButton(onClick = { hotelViewModel.sincronizar() }) { Text("Actualizar") } }, dismissButton = { TextButton(onClick = { hotelViewModel.limpiarError() }) { Text("Cerrar") } })
    }
    if (ocupado) {
        AlertDialog(onDismissRequest = {}, title = { Text("Conectando con el servidor") }, text = { androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }, confirmButton = {})
    }
    Scaffold(

        containerColor =
            MaterialTheme.colorScheme.background,


        // =================================================
        // BARRA SUPERIOR
        // =================================================

        topBar = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { hotelViewModel.sincronizar() }, enabled = !ocupado) { Text("Actualizar reservas") }
                    TextButton(onClick = onModoAutomatico, enabled = sensorDisponible) {
                        Text(if (!sensorDisponible) "Sin sensor de luz" else if (modoAutomatico) "Auto: sí" else "Auto: no")
                    }
                }

            Surface(
                color =
                    MaterialTheme.colorScheme.primary,

                shadowElevation = 6.dp
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 12.dp
                        ),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {


                    // =================================================
                    // NOMBRE DEL HOTEL
                    // =================================================

                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text =
                                "Benveniu Hotel",

                            style =
                                MaterialTheme.typography.headlineMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme.onPrimary
                        )


                        Text(
                            text =
                                nombreUsuario,

                            style =
                                MaterialTheme.typography.bodyMedium,

                            color =
                                MaterialTheme.colorScheme.onPrimary
                        )
                    }


                    // =================================================
                    // BOTÓN CAMBIAR TEMA
                    // =================================================

                    TextButton(onClick = onCerrarSesion) {
                        Text("Salir", color = MaterialTheme.colorScheme.onPrimary)
                    }
                    Button(
                        onClick =
                            onCambiarTema,

                        shape =
                            RoundedCornerShape(20.dp),

                        colors =
                            ButtonDefaults.buttonColors(

                                containerColor =
                                    MaterialTheme.colorScheme.secondary,

                                contentColor =
                                    MaterialTheme.colorScheme.onSecondary
                            )
                    ) {

                        Text(
                            text =
                                if (temaOscuro) {

                                    "☀ Claro"

                                } else {

                                    "🌙 Oscuro"
                                },

                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }
            }
        }
            },


        // =================================================
        // BARRA INFERIOR
        // =================================================

        bottomBar = {

            Surface(
                color =
                    MaterialTheme.colorScheme.surface,

                shadowElevation = 10.dp
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),

                    horizontalArrangement =
                        Arrangement.SpaceEvenly
                ) {


                    OpcionNavegacion(
                        simbolo = "⌂",
                        texto = "Inicio",

                        onClick = {

                            navController.navigate("inicio") {

                                launchSingleTop = true
                            }
                        }
                    )


                    OpcionNavegacion(
                        simbolo = "▦",
                        texto = "Habitaciones",

                        onClick = {

                            navController.navigate("habitaciones") {

                                launchSingleTop = true
                            }
                        }
                    )


                    OpcionNavegacion(
                        simbolo = "▣",
                        texto = "Reservas",

                        onClick = {

                            navController.navigate("reservas") {

                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }

    ) { innerPadding ->


        // =================================================
        // NAVEGACIÓN
        // =================================================

        NavHost(
            navController =
                navController,

            startDestination =
                "inicio",

            modifier =
                Modifier.padding(innerPadding)
        ) {


            // =================================================
            // INICIO
            // =================================================

            composable("inicio") {

                InicioScreen(
                    habitaciones =
                        habitaciones,

                    cantidadReservas =
                        habitacionesReservadas.size,

                    onVerHabitaciones = {

                        navController.navigate(
                            "habitaciones"
                        )
                    }
                )
            }


            // =================================================
            // HABITACIONES
            // =================================================

            composable("habitaciones") {

                HabitacionesScreen(
                    habitaciones =
                        habitaciones,

                    noches =
                        noches,

                    habitacionesReservadas =
                        habitacionesReservadas,

                    onAumentarNoches = {

                        if (noches < 30) {

                            noches++
                        }
                    },

                    onDisminuirNoches = {

                        if (noches > 1) {

                            noches--
                        }
                    },



                    onCambiarReserva = { habitacion ->

                        val habitacionId = when (habitacion.nombre) {
                            "Habitación Individual" -> 1
                            "Habitación Doble" -> 2
                            "Habitación Matrimonial" -> 3
                            "Habitación Familiar" -> 4
                            "Suite Junior" -> 5
                            "Suite Presidencial" -> 6
                            else -> 0
                        }

                        val reservaExistente = reservasGuardadas.find {
                            it.habitacionId == habitacionId &&
                                    it.estado == "Activa"
                        }

                        if (reservaExistente != null) {

                            // Cancelar una reserva existente
                            hotelViewModel.cambiarEstadoReserva(
                                reservaExistente.id,
                                "Cancelada"
                            )

                        } else if (habitacion.disponible && habitacionId != 0) {

                            // Abrir formulario para una reserva nueva
                            habitacionParaReservar = habitacion
                        }
                    }

                )
            }


            // =================================================
            // RESERVAS
            // =================================================

            composable("reservas") {

                ReservasScreen(
                    habitaciones = habitaciones,
                    habitacionesReservadas = habitacionesReservadas,
                    reservasGuardadas = reservasGuardadas,
                    noches = noches,

                    onEditarReserva = { reserva ->
                        reservaParaEditar = reserva
                    },

                    onEliminarReserva = { reserva ->
                        reservaParaEliminar = reserva
                    },

                    onCancelarReserva = { habitacion ->

                        val habitacionId = when (habitacion.nombre) {
                            "Habitación Individual" -> 1
                            "Habitación Doble" -> 2
                            "Habitación Matrimonial" -> 3
                            "Habitación Familiar" -> 4
                            "Suite Junior" -> 5
                            "Suite Presidencial" -> 6
                            else -> 0
                        }

                        val reserva = reservasGuardadas.find {
                            it.habitacionId == habitacionId &&
                                    it.estado == "Activa"
                        }

                        if (reserva != null) {
                            hotelViewModel.cambiarEstadoReserva(
                                reserva.id,
                                "Cancelada"
                            )
                        }
                    },

                    onIrHabitaciones = {

                        navController.navigate(
                            "habitaciones"
                        )
                    }
                )
            }
        }
    }
}


// =====================================================
// PANTALLA 1 - INICIO
// =====================================================


