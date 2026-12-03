package com.example.hotelcatalog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.hotelcatalog.data.HotelDatabase
import com.example.hotelcatalog.ui.SessionRoot
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = HotelDatabase.obtenerDatabase(applicationContext)
        setContent { SessionRoot(database) }
    }
}
