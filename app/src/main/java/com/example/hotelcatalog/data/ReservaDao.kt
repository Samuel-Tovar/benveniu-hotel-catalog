package com.example.hotelcatalog.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface ReservaDao {
    @Query("SELECT * FROM reservas WHERE usuarioId = :usuarioId ORDER BY id DESC")
    fun obtenerReservas(usuarioId: String): Flow<List<ReservaEntity>>
    @Query("SELECT * FROM reservas WHERE id = :id AND usuarioId = :usuarioId LIMIT 1")
    suspend fun obtenerPorId(id: Int, usuarioId: String): ReservaEntity?
    @Insert suspend fun insertar(reserva: ReservaEntity)
    @Update suspend fun guardar(reserva: ReservaEntity)
    @Query("SELECT * FROM reservas WHERE usuarioId = :usuarioId")
    suspend fun lista(usuarioId: String): List<ReservaEntity>
    @Query("UPDATE reservas SET habitacionId = :habitacionId, nombreHuesped = :nombre, fechaEntrada = :entrada, fechaSalida = :salida, estado = :estado WHERE id = :id AND usuarioId = :usuarioId")
    suspend fun actualizar(id: Int, usuarioId: String, habitacionId: Int, nombre: String, entrada: String, salida: String, estado: String)
    @Query("DELETE FROM reservas WHERE id = :id AND usuarioId = :usuarioId")
    suspend fun eliminar(id: Int, usuarioId: String)
    @Query("UPDATE reservas SET estado = :estado WHERE id = :id AND usuarioId = :usuarioId")
    suspend fun cambiarEstado(id: Int, estado: String, usuarioId: String)
}
