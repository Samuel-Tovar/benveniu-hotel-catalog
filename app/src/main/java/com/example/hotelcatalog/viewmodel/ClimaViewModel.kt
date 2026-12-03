package com.example.hotelcatalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hotelcatalog.data.remote.ClimaActual
import com.example.hotelcatalog.data.remote.ClimaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClimaEstado(val cargando: Boolean = true, val datos: ClimaActual? = null, val error: String? = null)
class ClimaViewModel : ViewModel() {
    private val repo = ClimaRepository()
    private val _estado = MutableStateFlow(ClimaEstado())
    val estado = _estado.asStateFlow()
    init { actualizar() }
    fun actualizar() {
        viewModelScope.launch {
            _estado.value = ClimaEstado()
            try {
                _estado.value = ClimaEstado(false, repo.consultar())
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _estado.value = ClimaEstado(false, error = "No se pudo consultar el clima. Comprueba Internet.") }
        }
    }
}
