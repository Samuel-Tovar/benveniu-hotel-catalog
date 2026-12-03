package com.example.hotelcatalog.camera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.hotelcatalog.data.ReservaEntity
import java.io.File

@Composable
fun EvidenciaDialog(reserva: ReservaEntity, onClose: () -> Unit) {
    val context = LocalContext.current
    val directory = remember(reserva.usuarioId, reserva.id) {
        File(context.filesDir, "evidencias/${reserva.usuarioId}/${reserva.id}")
    }
    var fotos by remember(directory) { mutableStateOf(directory.listFiles()?.filter { it.extension == "jpg" }?.sortedByDescending { it.lastModified() }.orEmpty()) }
    var permiso by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var capturar by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permiso = granted
        capturar = granted
        mensaje = if (granted) "" else "Permiso denegado. Puedes habilitarlo en Ajustes del teléfono."
    }
    AlertDialog(onDismissRequest = onClose, title = { Text("Evidencias de la reserva") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Huésped: ${reserva.nombreHuesped}")
            Text("Fotos guardadas: ${fotos.size}")
            if (fotos.isEmpty()) Text("Todavía no hay fotografías.")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(fotos, key = { it.name }) { archivo ->
                    val bitmap = remember(archivo) { runCatching { BitmapFactory.decodeFile(archivo.path, BitmapFactory.Options().apply { inSampleSize = 4 })?.asImageBitmap() }.getOrNull() }
                    if (bitmap != null) Image(bitmap, "Evidencia fotográfica", Modifier.size(120.dp), contentScale = ContentScale.Crop)
                }
            }
            if (capturar && permiso) {
                CameraPanel(directory) { fotos = directory.listFiles()?.filter { it.extension == "jpg" }?.sortedByDescending { it.lastModified() }.orEmpty() }
            } else {
                Button(onClick = {
                    permiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                    if (permiso) capturar = true else launcher.launch(Manifest.permission.CAMERA)
                }) { Text("Abrir cámara") }
            }
            if (mensaje.isNotEmpty()) Text(mensaje, color = MaterialTheme.colorScheme.error)
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Cerrar") } })
}
