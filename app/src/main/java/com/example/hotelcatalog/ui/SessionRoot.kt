package com.example.hotelcatalog.ui
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hotelcatalog.data.*
import com.example.hotelcatalog.ui.screens.LoginScreen
import com.example.hotelcatalog.ui.theme.HotelCatalogTheme
import com.example.hotelcatalog.viewmodel.*
@Composable
fun SessionRoot(database: HotelDatabase) {
    val context = LocalContext.current
    val session = remember { SessionStore(context.applicationContext, database.usuarioDao()) }
    var usuario by remember { mutableStateOf(session.usuario()) }
    val id = usuario
    if (id == null) {
        HotelCatalogTheme { LoginScreen(onLogin = { email, password ->
            val result = session.login(email, password)
            usuario = result
            result != null
        }, onRegister = session::registrar) }
    } else {
        key(id) {
            val owner = remember { object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() } }
            DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
            val factory = remember(id) { HotelViewModelFactory(HotelRepository(database.habitacionDao(), database.reservaDao(), id)) }
            val vm: HotelViewModel = viewModel(viewModelStoreOwner = owner, factory = factory)
            var nombre by remember(id) { mutableStateOf("Huésped") }
            LaunchedEffect(id) { nombre = session.nombre(id) }
            HotelCatalogApp(vm, id, { session.logout(); usuario = null }, nombre)
        }
    }
}
