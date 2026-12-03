
package com.example.hotelcatalog.data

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

    // RESERVAS

    val reservas = reservaDao.obtenerReservas(usuarioId)

    suspend fun obtenerReserva(id: Int): ReservaEntity? {
        return reservaDao.obtenerPorId(id, usuarioId)
    }

    suspend fun insertarReserva(reserva: ReservaEntity) {
        reservaDao.insertar(reserva.copy(usuarioId = usuarioId))
    }

    suspend fun actualizarReserva(reserva: ReservaEntity) {
        reservaDao.actualizar(reserva.id, usuarioId, reserva.habitacionId, reserva.nombreHuesped, reserva.fechaEntrada, reserva.fechaSalida, reserva.estado)
    }

    suspend fun eliminarReserva(reserva: ReservaEntity) {
        reservaDao.eliminar(reserva.id, usuarioId)
    }

    suspend fun cambiarEstadoReserva(id: Int, estado: String) {
        reservaDao.cambiarEstado(id, estado, usuarioId)
    }
}
