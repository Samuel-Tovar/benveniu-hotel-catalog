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
fun InicioScreen(
    habitaciones: List<Habitacion>,
    cantidadReservas: Int,
    onVerHabitaciones: () -> Unit
) {

    LazyColumn(
        modifier =
            Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(18.dp)
    ) {
        item { ClimaCard() }

        // =================================================
        // PRESENTACIÓN
        // =================================================

        item {

            Text(
                text =
                    "Bienvenido a Benveniu",

                style =
                    MaterialTheme.typography.headlineMedium,

                fontWeight =
                    FontWeight.Bold,

                color =
                    MaterialTheme.colorScheme.onBackground
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            Text(
                text =
                    "Descubre una experiencia diseñada para el descanso, " +
                            "la comodidad y la elegancia.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }


        // =================================================
        // ACCESO AL CATÁLOGO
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
                    RoundedCornerShape(18.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(18.dp)
                ) {

                    Text(
                        text =
                            "Tu estadía comienza aquí",

                        style =
                            MaterialTheme.typography.titleLarge,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.onSurface
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    Text(
                        text =
                            "Habitaciones seleccionadas: $cantidadReservas",

                        style =
                            MaterialTheme.typography.bodyMedium,

                        color =
                            MaterialTheme.colorScheme.onSurface
                    )


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    Button(
                        onClick =
                            onVerHabitaciones,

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


        // =================================================
        // DESTACADA
        // =================================================

        item {

            Text(
                text =
                    "Habitación destacada",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight =
                    FontWeight.Bold,

                color =
                    MaterialTheme.colorScheme.onBackground
            )
        }


        items(
            habitaciones.filter {
                it.destacada
            }
        ) { habitacion ->

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                colors =
                    CardDefaults.cardColors(

                        containerColor =
                            MaterialTheme.colorScheme.surfaceVariant
                    ),

                shape =
                    RoundedCornerShape(20.dp),

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 8.dp
                    )
            ) {

                Column(
                    modifier =
                        Modifier.padding(12.dp)
                ) {

                    Image(
                        painter =
                            painterResource(
                                id =
                                    habitacion.imagen
                            ),

                        contentDescription =
                            habitacion.nombre,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(
                                RoundedCornerShape(
                                    16.dp
                                )
                            ),

                        contentScale =
                            ContentScale.Crop
                    )


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    Text(
                        text =
                            habitacion.nombre,

                        style =
                            MaterialTheme.typography.titleLarge,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )


                    Text(
                        text =
                            "${formatearPrecio(habitacion.precio)} COP / noche",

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
    }
}


// =====================================================
// PANTALLA 2 - HABITACIONES
// =====================================================


