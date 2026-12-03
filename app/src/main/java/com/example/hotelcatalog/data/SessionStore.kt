package com.example.hotelcatalog.data
import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.security.MessageDigest
import java.util.UUID
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
class SessionStore(context: Context, private val dao: UsuarioDao) {
    private val prefs = context.getSharedPreferences("hotel_session", Context.MODE_PRIVATE)
    fun usuario(): String? = prefs.getString("usuario", null)
    private fun normal(email: String) = email.trim().lowercase(Locale.ROOT)
    private fun hash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 1300000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded } finally { spec.clearPassword() }
    }
    private fun encode(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(value: String) = Base64.decode(value, Base64.NO_WRAP)
    suspend fun nombre(id: String): String = when(id) {
        "huesped1" -> "Huésped 1"
        "huesped2" -> "Huésped 2"
        else -> dao.porId(id)?.let { "${it.nombre} ${it.apellido}" } ?: "Huésped"
    }
    suspend fun login(email: String, password: String): String? = withContext(Dispatchers.Default) {
        val e = normal(email)
        val id = when(e) {
            "huesped1@benveniu.com" -> if(password == "Hotel123") "huesped1" else null
            "huesped2@benveniu.com" -> if(password == "Hotel456") "huesped2" else null
            else -> dao.porEmail(e)?.let { if(MessageDigest.isEqual(hash(password, decode(it.sal)), decode(it.hash))) it.id else null }
        }
        if(id != null) prefs.edit().putString("usuario", id).apply()
        id
    }
    suspend fun registrar(nombre: String, apellido: String, email: String, password: String, confirmacion: String): String? = withContext(Dispatchers.Default) {
        val e = normal(email)
        if(nombre.isBlank() || apellido.isBlank()) return@withContext "Ingresa nombre y apellido"
        if(!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) return@withContext "Correo inválido"
        if(password.length !in 8..128) return@withContext "Usa entre 8 y 128 caracteres"
        if(password != confirmacion) return@withContext "Las contraseñas no coinciden"
        if(e in listOf("huesped1@benveniu.com", "huesped2@benveniu.com") || dao.porEmail(e) != null) return@withContext "El correo ya está registrado"
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val u = UsuarioEntity(UUID.randomUUID().toString(), nombre.trim(), apellido.trim(), e, encode(salt), encode(hash(password,salt)))
        if(dao.insertar(u) == -1L) "El correo ya está registrado" else null
    }
    fun logout() { prefs.edit().remove("usuario").apply() }
}
