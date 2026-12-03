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
fun HabitacionesScreen(
    habitaciones: List<Habitacion>,
    noches: Int,
    habitacionesReservadas: Set<String>,
    onAumentarNoches: () -> Unit,
    onDisminuirNoches: () -> Unit,
    onCambiarReserva: (Habitacion) -> Unit
) {


    // =================================================
    // ESTADOS DE ESTA PANTALLA
    // =================================================

    var categoriaSeleccionada by remember {
        mutableStateOf("Todas")
    }


    var ordenSeleccionado by remember {
        mutableStateOf("Normal")
    }


    // =================================================
    // CATEGORÍAS
    // =================================================

    val categorias = listOf(
        "Todas",
        "Individual",
        "Doble",
        "Matrimonial",
        "Familiar",
        "Suites"
    )


    // =================================================
    // FILTRAR
    // =================================================

    var habitacionesMostradas =

        if (
            categoriaSeleccionada ==
            "Todas"
        ) {

            habitaciones

        } else {

            habitaciones.filter {

                it.categoria ==
                        categoriaSeleccionada
            }
        }


    // =================================================
    // ORDENAR
    // =================================================

    habitacionesMostradas =

        when (
            ordenSeleccionado
        ) {

            "Precio ↑" ->

                habitacionesMostradas.sortedBy {

                    it.precio
                }


            "Precio ↓" ->

                habitacionesMostradas.sortedByDescending {

                    it.precio
                }


            "Nombre" ->

                habitacionesMostradas.sortedBy {

                    it.nombre
                }


            else ->

                habitacionesMostradas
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
        // TÍTULO
        // =================================================

        item {

            Text(
                text =
                    "Nuestras habitaciones",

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
                    "Selecciona la habitación perfecta para tu estadía.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }


        // =================================================
        // NOCHES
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
                        Modifier.padding(16.dp)
                ) {

                    Text(
                        text =
                            "Duración de la estadía",

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.onSurface
                    )


                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )


                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {


                        Button(
                            onClick =
                                onDisminuirNoches,

                            enabled =
                                noches > 1,

                            colors =
                                ButtonDefaults.buttonColors(

                                    containerColor =
                                        MaterialTheme.colorScheme.primary,

                                    contentColor =
                                        MaterialTheme.colorScheme.onPrimary
                                )
                        ) {

                            Text("-")
                        }


                        Text(
                            text =
                                if (
                                    noches == 1
                                ) {

                                    "1 noche"

                                } else {

                                    "$noches noches"
                                },

                            style =
                                MaterialTheme.typography.titleLarge,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )


                        Button(
                            onClick =
                                onAumentarNoches,

                            enabled =
                                noches < 30,

                            colors =
                                ButtonDefaults.buttonColors(

                                    containerColor =
                                        MaterialTheme.colorScheme.primary,

                                    contentColor =
                                        MaterialTheme.colorScheme.onPrimary
                                )
                        ) {

                            Text("+")
                        }
                    }


                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )


                    Text(
                        text =
                            "Habitaciones reservadas: ${habitacionesReservadas.size}",

                        style =
                            MaterialTheme.typography.bodyMedium,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.primary
                    )
                }
            }
        }


        // =================================================
        // CATEGORÍAS
        // =================================================

        item {

            Text(
                text =
                    "Categorías",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight =
                    FontWeight.Bold,

                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }


        item {

            LazyRow(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                items(
                    categorias
                ) { categoria ->

                    val seleccionada =
                        categoria ==
                                categoriaSeleccionada


                    Button(
                        onClick = {

                            categoriaSeleccionada =
                                categoria
                        },

                        colors =
                            ButtonDefaults.buttonColors(

                                containerColor =
                                    if (
                                        seleccionada
                                    ) {

                                        MaterialTheme.colorScheme.primary

                                    } else {

                                        MaterialTheme.colorScheme.surface
                                    },

                                contentColor =
                                    if (
                                        seleccionada
                                    ) {

                                        MaterialTheme.colorScheme.onPrimary

                                    } else {

                                        MaterialTheme.colorScheme.onSurface
                                    }
                            )
                    ) {

                        Text(
                            text =
                                categoria
                        )
                    }
                }
            }
        }


        // =================================================
        // ORDENAMIENTO
        // =================================================

        item {

            Text(
                text =
                    "Ordenar por",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight =
                    FontWeight.Bold,

                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }


        item {

            val opcionesOrden = listOf(
                "Normal",
                "Precio ↑",
                "Precio ↓",
                "Nombre"
            )


            LazyRow(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                items(
                    opcionesOrden
                ) { opcion ->

                    val seleccionada =
                        ordenSeleccionado ==
                                opcion


                    Button(
                        onClick = {

                            ordenSeleccionado =
                                opcion
                        },

                        colors =
                            ButtonDefaults.buttonColors(

                                containerColor =
                                    if (
                                        seleccionada
                                    ) {

                                        MaterialTheme.colorScheme.primary

                                    } else {

                                        MaterialTheme.colorScheme.surface
                                    },

                                contentColor =
                                    if (
                                        seleccionada
                                    ) {

                                        MaterialTheme.colorScheme.onPrimary

                                    } else {

                                        MaterialTheme.colorScheme.onSurface
                                    }
                            )
                    ) {

                        Text(
                            text =
                                opcion
                        )
                    }
                }
            }
        }


        // =================================================
        // HABITACIONES
        // =================================================

        items(
            habitacionesMostradas
        ) { habitacion ->

            val reservada =
                habitacion.nombre in habitacionesReservadas


            HabitacionCard(
                habitacion =
                    habitacion,

                noches =
                    noches,

                reservada =
                    reservada,

                onCambiarReserva = {

                    onCambiarReserva(
                        habitacion
                    )
                }
            )
        }
    }
}


// =====================================================
// PANTALLA 3 - RESERVAS
// =====================================================


