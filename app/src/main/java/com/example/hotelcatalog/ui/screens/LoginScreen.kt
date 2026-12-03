package com.example.hotelcatalog.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
@Composable
fun LoginScreen(onLogin: suspend (String, String) -> Boolean, onRegister: suspend (String,String,String,String,String) -> String?) {
    var registro by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var exito by remember { mutableStateOf(false) }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Benveniu Hotel", style = MaterialTheme.typography.headlineLarge)
            Text("Luxury Room Collection")
            Spacer(Modifier.height(24.dp))
            Text(if(registro) "Crear cuenta" else "Iniciar sesión", style = MaterialTheme.typography.headlineSmall)
            if(registro) {
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, enabled = !ocupado, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(apellido, { apellido = it }, label = { Text("Apellido") }, enabled = !ocupado, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(email, { email = it }, label = { Text("Correo electrónico") }, enabled = !ocupado, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(password, { password = it }, label = { Text("Contraseña") }, enabled = !ocupado, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth())
            if(registro) OutlinedTextField(confirmacion, { confirmacion = it }, label = { Text("Confirmar contraseña") }, enabled = !ocupado, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            if(mensaje.isNotEmpty()) Text(mensaje, color = if(exito) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(16.dp))
            Button(enabled = !ocupado, modifier = Modifier.fillMaxWidth(), onClick = {
                ocupado = true; mensaje = ""; exito = false
                scope.launch {
                    try {
                        if(registro) {
                            val error = onRegister(nombre, apellido, email, password, confirmacion)
                            if(error == null) { registro = false; password = ""; confirmacion = ""; exito = true; mensaje = "Cuenta creada. Inicia sesión." } else mensaje = error
                        } else if(!onLogin(email,password)) mensaje = "Correo o contraseña incorrectos"
                    } catch(e: CancellationException) { throw e } catch(e: Exception) { mensaje = "No se pudo completar la operación. Intenta nuevamente." } finally { ocupado = false }
                }
            }) { Text(if(ocupado) "Procesando…" else if(registro) "Registrarse" else "Ingresar") }
            TextButton(enabled = !ocupado, onClick = { registro = !registro; mensaje = ""; password = ""; confirmacion = "" }) { Text(if(registro) "Ya tengo cuenta" else "¿No tienes cuenta? Regístrate") }
        }
    }
}
