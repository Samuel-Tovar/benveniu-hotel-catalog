
package com.example.hotelcatalog.camera

import android.content.Context
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import android.os.Environment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.material3.CircularProgressIndicator

@Composable
fun CameraPanel(directory: File, onSaved: () -> Unit) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(
                ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
            )
            .build()
    }

    var isReady by remember {
        mutableStateOf(false)
    }

    var isInit by remember {
        mutableStateOf(true)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf("Iniciando cámara...")
    }

    DisposableEffect(context, lifecycleOwner, previewView, imageCapture) {

        var disposed = false
        var cameraProvider: ProcessCameraProvider? = null

        val providerFuture =
            ProcessCameraProvider.getInstance(context)

        val executor =
            ContextCompat.getMainExecutor(context)

        providerFuture.addListener({

            if (!disposed) {
                try {
                    val provider = providerFuture.get()

                    if (!disposed) {

                        cameraProvider = provider

                        val preview = Preview.Builder().build()

                        preview.setSurfaceProvider(
                            previewView.surfaceProvider
                        )

                        val cameraSelector =
                            CameraSelector.DEFAULT_BACK_CAMERA

                        if (provider.hasCamera(cameraSelector)) {

                            provider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageCapture
                            )

                            message = "Cámara funcionando"
                            isReady = true

                        } else {

                            message = "No hay cámara trasera disponible"
                            isReady = false
                        }
                    }

                } catch (exception: Exception) {

                    message = "Error al iniciar cámara: " +
                            (exception.message ?: "Error desconocido")
                    isReady = false
                }

                isInit = false
            }

        }, executor)

        onDispose {
            disposed = true
            cameraProvider?.unbindAll()
        }
    }



    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        if(!isReady && isInit){
            CircularProgressIndicator()
        }

        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(20.dp))
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium
        )


        Button(
            onClick = {
                isSaving = true
                message = "Capturando fotografía..."

                capturePhoto(
                    context = context,
                    directory = directory,
                    imageCapture = imageCapture
                ) { result ->
                    isSaving = false
                    message = result
                    if (result.startsWith("Fotografía guardada:")) onSaved()
                }
            },
            enabled = isReady && !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                if(isSaving){
                    "Guardando..."
                } else {
                    "Capturar fotografía"
                }
            )
        }

    }
}


private fun createPhotoFile(directory: File): File {
    check(directory.isDirectory || directory.mkdirs()) { "No se pudo crear el directorio" }
    return File(directory, "${java.util.UUID.randomUUID()}.jpg")
}

private fun capturePhoto(
    context: Context,
    directory: File,
    imageCapture: ImageCapture,
    onResult: (String) -> Unit
) {

    val photoFile = try {
        createPhotoFile(directory)
    } catch (exception: Exception) {
        onResult(
            "No se pudo preparar el archivo: " +
                    (exception.message ?: "Error desconocido")
        )
        return
    }

    val outputOptions =
        ImageCapture.OutputFileOptions.Builder(
            photoFile
        ).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {

            override fun onImageSaved(
                outputFileResults:
                ImageCapture.OutputFileResults
            ) {

                onResult(
                    "Fotografía guardada: ${photoFile.name}"
                )
            }

            override fun onError(
                exception: ImageCaptureException
            ) {

                photoFile.delete()
                onResult(
                    "Error al capturar: " +
                            (exception.message ?: "Error desconocido")
                )
            }
        }
    )
}
