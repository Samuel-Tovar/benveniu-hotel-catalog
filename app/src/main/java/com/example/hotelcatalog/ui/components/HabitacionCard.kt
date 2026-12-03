package com.example.hotelcatalog.ui.components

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
fun HabitacionCard(
    habitacion: Habitacion,
    noches: Int,
    reservada: Boolean,
    onCambiarReserva: () -> Unit,
    reserva: ReservaEntity? = null,
    onEditarReserva: (() -> Unit)? = null,
    onEliminarReserva: (() -> Unit)? = null,
    mostrarBotonReserva: Boolean = true
) {


    val total =
        habitacion.precio *
                noches


    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    MaterialTheme.colorScheme.surfaceVariant
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
    ) {

        Column {


            // =================================================
            // IMAGEN
            // =================================================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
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


                // =================================================
                // DESTACADA
                // =================================================

                if (
                    habitacion.destacada
                ) {

                    Surface(
                        modifier = Modifier
                            .align(
                                Alignment.TopEnd
                            )
                            .padding(10.dp),

                        shape =
                            RoundedCornerShape(
                                20.dp
                            ),

                        color =
                            HotelGold,

                        shadowElevation =
                            4.dp
                    ) {

                        Text(
                            text =
                                "DESTACADA",

                            modifier =
                                Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                ),

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme.onTertiary
                        )
                    }
                }


                // =================================================
                // RESERVADA
                // =================================================

                if (
                    reservada
                ) {

                    Surface(
                        modifier = Modifier
                            .align(
                                Alignment.BottomStart
                            )
                            .padding(10.dp),

                        shape =
                            RoundedCornerShape(
                                20.dp
                            ),

                        color =
                            HotelReserved,

                        shadowElevation =
                            4.dp
                    ) {

                        Text(
                            text =
                                "EN RESERVA",

                            modifier =
                                Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                ),

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                HotelWhite
                        )
                    }
                }
            }


            // =================================================
            // INFORMACIÓN
            // =================================================

            Column(
                modifier =
                    Modifier.padding(
                        start = 18.dp,
                        end = 18.dp,
                        bottom = 18.dp
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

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


                if (reserva != null) {

                    Text(
                        text = "Huésped: ${reserva.nombreHuesped}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Entrada: ${reserva.fechaEntrada}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Salida: ${reserva.fechaSalida}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Duración: $noches noche(s)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }



                Text(
                    text =
                        habitacion.descripcion,

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )


                Text(
                    text =
                        "Capacidad: ${habitacion.capacidad}",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )


                // =================================================
                // PRECIO
                // =================================================

                Text(
                    text =
                        "${formatearPrecio(habitacion.precio)} COP / noche",

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontWeight =
                        FontWeight.SemiBold,

                    color =
                        MaterialTheme.colorScheme.primary
                )


                // =================================================
                // TOTAL
                // =================================================

                Text(
                    text =
                        "Total por $noches noche(s): " +
                                "${formatearPrecio(total)} COP",

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )


                // =================================================
                // ESTADO
                // =================================================

                Text(
                    text = when {
                        reserva?.estado == "Cancelada" ->
                            "Cancelada"

                        reservada ->
                            "En reserva"

                        habitacion.disponible ->
                            "Disponible"

                        else ->
                            "No disponible"
                    },

                    fontWeight =
                        FontWeight.Bold,

                    color = when {
                        reserva?.estado == "Cancelada" ->
                            MaterialTheme.colorScheme.error

                        reservada ->
                            HotelReserved

                        habitacion.disponible ->
                            HotelAvailable

                        else ->
                            HotelUnavailable
                    }
                )


                // =================================================
                // BOTÓN RESERVAR
                // =================================================


                if (reserva != null && onEditarReserva != null) {
                    Button(
                        onClick = onEditarReserva,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Text("✏ Editar reserva")
                    }
                }

                if (reserva != null && onEliminarReserva != null) {
                    Button(
                        onClick = onEliminarReserva,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Eliminar reserva")
                    }
                }

                if (mostrarBotonReserva) {

                Button(
                    onClick =
                        onCambiarReserva,

                    enabled =
                        habitacion.disponible ||
                                reservada,

                    shape =
                        RoundedCornerShape(
                            12.dp
                        ),

                    colors =
                        ButtonDefaults.buttonColors(

                            containerColor =
                                if (
                                    reservada
                                ) {

                                    HotelReserved

                                } else {

                                    MaterialTheme.colorScheme.primary
                                },

                            contentColor =
                                HotelWhite
                        )
                ) {

                    Text(
                        text =
                            when {

                                reservada ->

                                    "Cancelar reserva"

                                habitacion.disponible ->

                                    if (
                                        noches == 1
                                    ) {

                                        "Reservar 1 noche"

                                    } else {

                                        "Reservar $noches noches"
                                    }

                                else ->

                                    "No disponible"
                            }
                    )
                  }
                }
            }
        }
    }
}


// =====================================================
// BARRA DE NAVEGACIÓN
// =====================================================


