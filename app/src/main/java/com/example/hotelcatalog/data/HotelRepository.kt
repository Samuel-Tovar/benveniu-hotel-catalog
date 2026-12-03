
package com.example.hotelcatalog.data
import com.example.hotelcatalog.data.remote.*

class HotelRepository(
    private val habitacionDao: HabitacionDao,
    private val reservaDao: ReservaDao,
    private val usuarioId: String
) {
    // HABITACIONES

    val habitaciones = habitacionDao.obtenerHabitaciones()

    suspend fun obtenerHabitacion(id: Int): HabitacionEntity? {
        return habitacionDao.obtenerPorId(id)
    }

    suspend fun insertarHabitacion(habitacion: HabitacionEntity) {
        habitacionDao.insertar(habitacion)
    }

    suspend fun actualizarHabitacion(habitacion: HabitacionEntity) {
        habitacionDao.actualizar(habitacion)
    }

    private val api = ApiHotel.reservas
    val reservas = reservaDao.obtenerReservas(usuarioId)
    suspend fun obtenerReserva(id: Int) = reservaDao.obtenerPorId(id, usuarioId)
    private fun ReservaEntity.dto() = ReservaRemota(null, usuarioId, habitacionId, nombreHuesped, fechaEntrada, fechaSalida, estado)
    private fun ReservaRemota.local(idLocal: Int = 0) = ReservaEntity(idLocal, habitacionId, nombreHuesped, fechaEntrada, fechaSalida, estado, usuarioId, requireNotNull(id))
    suspend fun sincronizar() {
        val remotas = api.listar(usuarioId).filter { it.usuarioId == usuarioId }
        val locales = reservaDao.lista(usuarioId)
        for (r in remotas) {
            val existente = locales.find { it.remotoId == r.id }
            if (existente == null) reservaDao.insertar(r.local()) else reservaDao.guardar(r.local(existente.id))
        }
        for (l in locales) {
            if (l.remotoId != null && remotas.none { it.id == l.remotoId }) reservaDao.eliminar(l.id, usuarioId)
        }
    }
    suspend fun insertarReserva(reserva: ReservaEntity) {
        val r = api.crear(reserva.copy(usuarioId = usuarioId).dto())
        reservaDao.insertar(r.local())
    }
    suspend fun actualizarReserva(reserva: ReservaEntity) {
        val anterior = obtenerReserva(reserva.id) ?: return
        val dto = reserva.copy(usuarioId = usuarioId).dto()
        val r = anterior.remotoId?.let { api.editar(it, dto) } ?: api.crear(dto)
        reservaDao.guardar(r.local(anterior.id))
    }
    suspend fun eliminarReserva(reserva: ReservaEntity) {
        val anterior = obtenerReserva(reserva.id) ?: return
        anterior.remotoId?.let { val respuesta = api.eliminar(it); if (!respuesta.isSuccessful) throw retrofit2.HttpException(respuesta) }
        reservaDao.eliminar(anterior.id, usuarioId)
    }
    suspend fun cambiarEstadoReserva(id: Int, estado: String) {
        obtenerReserva(id)?.let { actualizarReserva(it.copy(estado = estado)) }
    }
}
