package com.example.hotelcatalog.data
import android.content.Context
class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("hotel_session", Context.MODE_PRIVATE)
    fun usuario(): String? = prefs.getString("usuario", null)?.takeIf { it == "huesped1" || it == "huesped2" }
    fun login(email: String, password: String): String? {
        val id = when {
            email.trim().equals("huesped1@benveniu.com", true) && password == "Hotel123" -> "huesped1"
            email.trim().equals("huesped2@benveniu.com", true) && password == "Hotel456" -> "huesped2"
            else -> return null
        }
        prefs.edit().putString("usuario", id).apply()
        return id
    }
    fun logout() { prefs.edit().remove("usuario").apply() }
}
